package com.tankarena.ai;

import com.tankarena.config.Direction;
import com.tankarena.config.GameConfig;
import com.tankarena.controller.ControlCommand;
import com.tankarena.engine.GameWorld;
import com.tankarena.map.ArenaMap;
import com.tankarena.math.Vector2D;
import com.tankarena.model.Tank;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * 困难难度人机 AI 策略。
 * 行为特征：
 * 1. 使用 24×15 网格 BFS 寻路稳定绕障追击，杜绝柱体两侧振荡；
 * 2. 有清晰直线视野且炮塔对准后快速精准射击；
 * 3. 直线视野被掩体遮挡时，按节流间隔缓存并执行 1 次反弹射线预判，找到精确跳弹角后打出拐角跳弹；
 * 4. 巡逻附近推荐补给点时带访问冷却与邻近点群联动冷却（离开刷新净距区），防止在相邻 {@code P} 点间永久往返并堵死道具刷新。
 *    待成员 A 在 {@code GameWorld} 接入真实 {@code PowerUp} 实体后，可将补给巡逻直接切换为追踪场上现存道具。
 */
public final class HardAiStrategy implements AiStrategy {

    /** 困难 AI 的快速开火冷却（秒，与坦克基础射击冷却对齐）。 */
    private static final double FIRE_DECISION_COOLDOWN_SECONDS = GameConfig.TANK_FIRE_COOLDOWN_SECONDS;

    /** 开火前要求炮塔已基本转至目标方向的最大允许夹角（弧度，约 10 度）。 */
    private static final double TURRET_FIRE_TOLERANCE_RADIANS = Math.toRadians(10.0);

    /** 前向障碍探测距离（像素）。 */
    private static final double WALL_PROBE_DISTANCE = GameConfig.TILE_SIZE * 0.55;

    /** 主动巡查附近道具刷新点的感知半径（像素）。 */
    private static final double POWER_UP_CONTEST_RADIUS = 180.0;

    /** 判定已到达某补给刷新点的距离阈值（像素）。 */
    private static final double SUPPLY_ARRIVAL_RADIUS = GameConfig.TANK_RADIUS * 1.6;

    /** 到达一个补给点后，一并进入冷却的邻近补给点联动半径（覆盖相邻 P 格，防止来回切点）。 */
    private static final double SUPPLY_CLUSTER_COOLDOWN_RADIUS = GameConfig.TILE_SIZE * 1.6;

    /** 补给点访问后的冷却时长（秒），确保 AI 离开刷新净距区后才会再次巡查。 */
    private static final double SUPPLY_VISIT_COOLDOWN_SECONDS = 12.0;

    /** 跳弹射线重扫描节流间隔（秒），冷却期间复用缓存角度（含无解结果）避免 60FPS 全量扫描开销。 */
    private static final double RICOCHET_SCAN_INTERVAL_SECONDS = 0.15;

    /** 锁定补给点连续无明显接近时的最长超时时间（秒），防止异常障碍下永久锁死。 */
    private static final double SUPPLY_STALL_TIMEOUT_SECONDS = 2.5;

    /** 当前对局使用的战术地图。 */
    private final ArenaMap map;

    /** 已巡查过的补给刷新点冷却映射表（坐标 -> 剩余冷却秒数）。 */
    private final Map<Vector2D, Double> visitedSupplyCooldowns;

    /** 当前锁定的补给巡查目标（引入目标滞回，到达前不频繁切点）。 */
    private Vector2D lockedSupplyTarget;

    /** 锁定当前补给点后记录到的最近距离（用于检测无进展超时解锁）。 */
    private double lockedSupplyBestDistance;

    /** 锁定当前补给点且无进展的累计时长（秒）。 */
    private double lockedSupplyStallSeconds;

    /** 距离下一次允许开火的剩余冷却时间（秒）。 */
    private double fireCooldownSeconds;

    /** 距离下一次允许重新扫描跳弹角的剩余节流时间（秒）。 */
    private double ricochetScanCooldownSeconds;

    /** 是否已对当前目标完成至少一次跳弹扫描（保证无解结果同样遵守节流间隔）。 */
    private boolean ricochetCacheInitialized;

    /** 最近一次跳弹缓存对应的敌方坦克编号（目标切换时自动失效缓存）。 */
    private String cachedTargetId;

    /** 最近一次扫描缓存的跳弹瞄准角（未命中时为 {@code NaN}）。 */
    private double cachedRicochetAngle;

    /**
     * 创建困难难度 AI 策略。
     *
     * @param map 当前战术地图，不能为空
     * @throws NullPointerException 如果地图为 {@code null}
     */
    public HardAiStrategy(ArenaMap map) {
        this.map = Objects.requireNonNull(map, "战术地图不能为空");
        this.visitedSupplyCooldowns = new HashMap<>();
        this.lockedSupplyTarget = null;
        this.lockedSupplyBestDistance = Double.POSITIVE_INFINITY;
        this.lockedSupplyStallSeconds = 0.0;
        this.fireCooldownSeconds = 0.0;
        this.ricochetScanCooldownSeconds = 0.0;
        this.ricochetCacheInitialized = false;
        this.cachedTargetId = null;
        this.cachedRicochetAngle = Double.NaN;
    }

    /**
     * 计算困难 AI 在本帧的网格寻路机动、直线精准射击或节流缓存的 1 次反弹跳弹指令。
     *
     * @param self 当前由 AI 控制的坦克，不能为空
     * @param world 当前战场世界容器，不能为空
     * @param deltaSeconds 本帧固定时间步长（秒），必须为非负有限数值
     * @return 生成的控制指令
     * @throws NullPointerException 如果自身坦克或战场世界为 {@code null}
     * @throws IllegalArgumentException 如果时间步长为负数、{@code NaN} 或无穷大
     */
    @Override
    public ControlCommand computeCommand(Tank self, GameWorld world, double deltaSeconds) {
        Objects.requireNonNull(self, "自身坦克不能为空");
        Objects.requireNonNull(world, "战场世界不能为空");
        if (!Double.isFinite(deltaSeconds) || deltaSeconds < 0.0) {
            throw new IllegalArgumentException("时间步长必须为非负有限数值");
        }

        fireCooldownSeconds = Math.max(0.0, fireCooldownSeconds - deltaSeconds);
        ricochetScanCooldownSeconds = Math.max(0.0, ricochetScanCooldownSeconds - deltaSeconds);
        decaySupplyCooldowns(deltaSeconds);

        Optional<Tank> enemyOpt = AiTactics.findNearestEnemy(self, world);
        if (enemyOpt.isEmpty()) {
            return ControlCommand.IDLE;
        }

        Tank enemy = enemyOpt.get();
        Vector2D selfPos = self.getPosition();
        Vector2D enemyPos = enemy.getPosition();
        if (!enemy.getId().equals(cachedTargetId)) {
            cachedTargetId = enemy.getId();
            cachedRicochetAngle = Double.NaN;
            ricochetCacheInitialized = false;
            ricochetScanCooldownSeconds = 0.0;
        }

        Vector2D moveTarget = selectTacticalMoveTarget(selfPos, enemyPos, deltaSeconds);
        Direction moveDirection = AiTactics.choosePathDirection(map, selfPos, moveTarget, WALL_PROBE_DISTANCE);

        // 优先尝试满足炮弹半径净空的直线精准射击。
        if (AiTactics.hasClearLineOfSight(map, selfPos, enemyPos)) {
            cachedRicochetAngle = Double.NaN;
            ricochetCacheInitialized = false;
            double directAngle = enemyPos.subtract(selfPos).angle();
            if (fireCooldownSeconds <= 0.0
                    && AiTactics.isTurretAligned(self, directAngle, TURRET_FIRE_TOLERANCE_RADIANS)) {
                fireCooldownSeconds = FIRE_DECISION_COOLDOWN_SECONDS;
                return ControlCommand.withAim(moveDirection, true, directAngle);
            }
            return ControlCommand.withAim(moveDirection, false, directAngle);
        }

        // 直线视野被遮挡时，按节流间隔扫描一次 1 次反弹路径；无解结果同样遵守节流冷却，避免每帧全量扫描。
        if (!ricochetCacheInitialized || ricochetScanCooldownSeconds <= 0.0) {
            OptionalDouble scanned = AiTactics.findOneBounceAimAngle(map, selfPos, enemyPos);
            cachedRicochetAngle = scanned.isPresent() ? scanned.getAsDouble() : Double.NaN;
            ricochetCacheInitialized = true;
            ricochetScanCooldownSeconds = RICOCHET_SCAN_INTERVAL_SECONDS;
        }

        if (Double.isFinite(cachedRicochetAngle)) {
            if (fireCooldownSeconds <= 0.0
                    && AiTactics.isTurretAligned(self, cachedRicochetAngle, TURRET_FIRE_TOLERANCE_RADIANS)) {
                // 开火前用当前真实坐标复核缓存跳弹角，避免自身或敌方位移后射出已偏离 20px 命中圆的陈旧角度。
                if (AiTactics.isOneBounceAngleHittingTarget(map, selfPos, enemyPos, cachedRicochetAngle)) {
                    fireCooldownSeconds = FIRE_DECISION_COOLDOWN_SECONDS;
                    double firingAngle = cachedRicochetAngle;
                    // 开火后立即失效缓存并在下一周期重扫，防止沿用已发弹道。
                    cachedRicochetAngle = Double.NaN;
                    ricochetCacheInitialized = false;
                    ricochetScanCooldownSeconds = 0.0;
                    return ControlCommand.withAim(moveDirection, true, firingAngle);
                }
                // 缓存角已失效：立即失效并等待重扫，不发射无效炮弹。
                cachedRicochetAngle = Double.NaN;
                ricochetCacheInitialized = false;
                ricochetScanCooldownSeconds = 0.0;
            } else {
                return ControlCommand.withAim(moveDirection, false, cachedRicochetAngle);
            }
        }

        double fallbackAim = enemyPos.subtract(selfPos).angle();
        return ControlCommand.withAim(moveDirection, false, fallbackAim);
    }

    /**
     * 递减全部补给刷新点的访问冷却，到期后移出冷却表。
     *
     * @param deltaSeconds 本帧时间步长（秒）
     */
    private void decaySupplyCooldowns(double deltaSeconds) {
        if (visitedSupplyCooldowns.isEmpty() || deltaSeconds <= 0.0) {
            return;
        }
        Iterator<Map.Entry<Vector2D, Double>> iterator = visitedSupplyCooldowns.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Vector2D, Double> entry = iterator.next();
            double remaining = entry.getValue() - deltaSeconds;
            if (remaining <= 0.0) {
                iterator.remove();
            } else {
                entry.setValue(remaining);
            }
        }
    }

    /**
     * 在追击敌方与巡查未冷却且 BFS 可达的附近补给点之间选择本帧移动目标。
     * 一旦到达锁定补给点，即对整个邻近补给点群施加访问冷却并切回追击敌方；
     * 若锁定点不可达或长时间无进展，则自动解锁并记入冷却，杜绝永久锁死。
     *
     * @param selfPos 自身坐标
     * @param enemyPos 敌方坐标
     * @param deltaSeconds 本帧时间步长（秒）
     * @return 选定的战术移动目标坐标
     */
    private Vector2D selectTacticalMoveTarget(Vector2D selfPos, Vector2D enemyPos, double deltaSeconds) {
        List<Vector2D> powerUpSpawns = map.getPowerUpSpawns();
        if (powerUpSpawns.isEmpty()) {
            return enemyPos;
        }

        // 若已经到达当前锁定补给点，或长时间无法接近，则施加冷却并切回追击敌方。
        if (lockedSupplyTarget != null) {
            double currentDist = selfPos.distanceTo(lockedSupplyTarget);
            if (currentDist <= SUPPLY_ARRIVAL_RADIUS) {
                markNearbySupplyClusterVisited(lockedSupplyTarget, powerUpSpawns);
                clearLockedSupplyTarget();
            } else if (!AiTactics.isReachable(map, selfPos, lockedSupplyTarget)) {
                visitedSupplyCooldowns.put(lockedSupplyTarget, SUPPLY_VISIT_COOLDOWN_SECONDS);
                clearLockedSupplyTarget();
            } else {
                if (currentDist < lockedSupplyBestDistance - 1.0) {
                    lockedSupplyBestDistance = currentDist;
                    lockedSupplyStallSeconds = 0.0;
                } else {
                    lockedSupplyStallSeconds += deltaSeconds;
                }
                if (lockedSupplyStallSeconds >= SUPPLY_STALL_TIMEOUT_SECONDS) {
                    visitedSupplyCooldowns.put(lockedSupplyTarget, SUPPLY_VISIT_COOLDOWN_SECONDS);
                    clearLockedSupplyTarget();
                } else {
                    return lockedSupplyTarget;
                }
            }
        }

        // 若自身当前正处于某个未冷却 P 点附近（如开局就在旁边），直接标记该点群已巡查并离开。
        for (Vector2D spawn : powerUpSpawns) {
            if (!visitedSupplyCooldowns.containsKey(spawn)
                    && selfPos.distanceTo(spawn) <= SUPPLY_ARRIVAL_RADIUS) {
                markNearbySupplyClusterVisited(spawn, powerUpSpawns);
            }
        }

        double enemyDistance = selfPos.distanceTo(enemyPos);
        Vector2D nearestAvailable = null;
        double bestSupplyDist = POWER_UP_CONTEST_RADIUS;
        for (Vector2D spawn : powerUpSpawns) {
            if (visitedSupplyCooldowns.containsKey(spawn)) {
                continue;
            }
            double dist = selfPos.distanceTo(spawn);
            if (dist < bestSupplyDist && dist < enemyDistance && AiTactics.isReachable(map, selfPos, spawn)) {
                bestSupplyDist = dist;
                nearestAvailable = spawn;
            }
        }

        if (nearestAvailable != null) {
            lockedSupplyTarget = nearestAvailable;
            lockedSupplyBestDistance = bestSupplyDist;
            lockedSupplyStallSeconds = 0.0;
            return lockedSupplyTarget;
        }
        return enemyPos;
    }

    /**
     * 清除当前锁定的补给巡查目标及其无进展超时计时器。
     */
    private void clearLockedSupplyTarget() {
        lockedSupplyTarget = null;
        lockedSupplyBestDistance = Double.POSITIVE_INFINITY;
        lockedSupplyStallSeconds = 0.0;
    }

    /**
     * 将到达点及其邻近半径内的所有 {@code P} 刷新点统一记入访问冷却，避免在相邻刷新点之间往返滞留。
     *
     * @param visitedCenter 刚到达的补给点坐标
     * @param allSpawns 地图全部推荐补给点列表
     */
    private void markNearbySupplyClusterVisited(Vector2D visitedCenter, List<Vector2D> allSpawns) {
        for (Vector2D spawn : allSpawns) {
            if (spawn.distanceTo(visitedCenter) <= SUPPLY_CLUSTER_COOLDOWN_RADIUS) {
                visitedSupplyCooldowns.put(spawn, SUPPLY_VISIT_COOLDOWN_SECONDS);
            }
        }
    }
}
