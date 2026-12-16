package com.tankarena.ai;

import com.tankarena.config.Direction;
import com.tankarena.config.GameConfig;
import com.tankarena.controller.ControlCommand;
import com.tankarena.engine.GameWorld;
import com.tankarena.map.ArenaMap;
import com.tankarena.math.Vector2D;
import com.tankarena.model.Tank;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * 困难难度人机 AI 策略。
 * 行为特征：
 * 1. 有清晰直线视野时快速精准瞄准开火；
 * 2. 直线视野被掩体遮挡时，主动调用射线试探寻找 1 次反弹跳弹路径并打出拐角跳弹；
 * 3. 当附近存在地图推荐道具点且敌方较远时，主动靠拢争夺补给位置。
 */
public final class HardAiStrategy implements AiStrategy {

    /** 困难 AI 的快速开火冷却（秒，与坦克基础射击冷却对齐）。 */
    private static final double FIRE_DECISION_COOLDOWN_SECONDS = GameConfig.TANK_FIRE_COOLDOWN_SECONDS;

    /** 前向障碍探测距离（像素）。 */
    private static final double WALL_PROBE_DISTANCE = GameConfig.TILE_SIZE * 0.7;

    /** 主动争夺附近道具刷新点的感知半径（像素）。 */
    private static final double POWER_UP_CONTEST_RADIUS = 180.0;

    /** 当前对局使用的战术地图。 */
    private final ArenaMap map;

    /** 距离下一次允许开火的剩余冷却时间（秒）。 */
    private double fireCooldownSeconds;

    /**
     * 创建困难难度 AI 策略。
     *
     * @param map 当前战术地图，不能为空
     * @throws NullPointerException 如果地图为 {@code null}
     */
    public HardAiStrategy(ArenaMap map) {
        this.map = Objects.requireNonNull(map, "战术地图不能为空");
        this.fireCooldownSeconds = 0.0;
    }

    /**
     * 计算困难 AI 在本帧的机动、直线瞄准或一次反弹跳弹射击指令。
     *
     * @param self 当前由 AI 控制的坦克，不能为空
     * @param world 当前战场世界容器，不能为空
     * @param deltaSeconds 本帧固定时间步长（秒），必须为非负有限数值
     * @return 生成的控制指令
     */
    @Override
    public ControlCommand computeCommand(Tank self, GameWorld world, double deltaSeconds) {
        Objects.requireNonNull(self, "自身坦克不能为空");
        Objects.requireNonNull(world, "战场世界不能为空");
        if (!Double.isFinite(deltaSeconds) || deltaSeconds < 0.0) {
            throw new IllegalArgumentException("时间步长必须为非负有限数值");
        }

        fireCooldownSeconds = Math.max(0.0, fireCooldownSeconds - deltaSeconds);

        Optional<Tank> enemyOpt = AiTactics.findNearestEnemy(self, world);
        if (enemyOpt.isEmpty()) {
            return ControlCommand.IDLE;
        }

        Vector2D selfPos = self.getPosition();
        Vector2D enemyPos = enemyOpt.get().getPosition();
        Vector2D moveTarget = selectTacticalMoveTarget(selfPos, enemyPos);
        Direction moveDirection = AiTactics.chooseNavigableDirection(map, selfPos, moveTarget, WALL_PROBE_DISTANCE);

        // 优先尝试直线视野精准射击。
        if (AiTactics.hasClearLineOfSight(map, selfPos, enemyPos)) {
            double directAngle = enemyPos.subtract(selfPos).angle();
            if (fireCooldownSeconds <= 0.0) {
                fireCooldownSeconds = FIRE_DECISION_COOLDOWN_SECONDS;
                return ControlCommand.withAim(moveDirection, true, directAngle);
            }
            return ControlCommand.withAim(moveDirection, false, directAngle);
        }

        // 直线视野被掩体遮挡时，启动 1 次反弹射线试探寻找拐角跳弹角度。
        OptionalDouble ricochetAngle = AiTactics.findOneBounceAimAngle(map, selfPos, enemyPos);
        if (ricochetAngle.isPresent()) {
            double angle = ricochetAngle.getAsDouble();
            if (fireCooldownSeconds <= 0.0) {
                fireCooldownSeconds = FIRE_DECISION_COOLDOWN_SECONDS;
                return ControlCommand.withAim(moveDirection, true, angle);
            }
            return ControlCommand.withAim(moveDirection, false, angle);
        }

        double fallbackAim = enemyPos.subtract(selfPos).angle();
        return ControlCommand.withAim(moveDirection, false, fallbackAim);
    }

    /**
     * 在追踪敌方与抢占附近道具刷新点之间选择本帧移动目标。
     *
     * @param selfPos 自身坐标
     * @param enemyPos 敌方坐标
     * @return 选定的战术移动目标坐标
     */
    private Vector2D selectTacticalMoveTarget(Vector2D selfPos, Vector2D enemyPos) {
        List<Vector2D> powerUpSpawns = map.getPowerUpSpawns();
        double enemyDistance = selfPos.distanceTo(enemyPos);
        Vector2D nearestSupply = null;
        double bestSupplyDist = POWER_UP_CONTEST_RADIUS;

        for (Vector2D spawn : powerUpSpawns) {
            double dist = selfPos.distanceTo(spawn);
            if (dist > GameConfig.TANK_RADIUS && dist < bestSupplyDist && dist < enemyDistance) {
                bestSupplyDist = dist;
                nearestSupply = spawn;
            }
        }
        return nearestSupply != null ? nearestSupply : enemyPos;
    }
}
