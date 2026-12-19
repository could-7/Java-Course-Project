package com.tankarena.ai;

import com.tankarena.config.Direction;
import com.tankarena.config.GameConfig;
import com.tankarena.controller.ControlCommand;
import com.tankarena.engine.GameWorld;
import com.tankarena.map.ArenaMap;
import com.tankarena.math.Vector2D;
import com.tankarena.model.Tank;

import java.util.Objects;
import java.util.Optional;

/**
 * 普通难度人机 AI 策略。
 * 行为特征：借助 24×15 网格 BFS 寻路主动追踪最近敌方并绕过柱体/掩体（杜绝局部振荡）；
 * 进入过近距离时横向拉开身位，并在存在清晰直线视野且炮塔对准时保持稳定冷却精准射击。
 */
public final class NormalAiStrategy implements AiStrategy {

    /** 进入横向切线拉扯的近距阈值（像素，与退出阈值构成滞回区间防止临界点振荡）。 */
    private static final double STRAFE_ENTER_DISTANCE = 128.0;

    /** 退出横向切线拉扯、恢复 BFS 追击的远距阈值（像素）。 */
    private static final double STRAFE_EXIT_DISTANCE = 152.0;

    /** 横移期间连续失去视野多久后恢复追击（秒），用于过滤墙角的短暂遮挡。 */
    private static final double STRAFE_LOS_LOSS_DELAY_SECONDS = 0.18;

    /** 普通 AI 的稳定开火冷却（秒）。 */
    private static final double FIRE_DECISION_COOLDOWN_SECONDS = 0.65;

    /** 开火前要求炮塔已基本转至目标方向的最大允许夹角（弧度，约 12 度）。 */
    private static final double TURRET_FIRE_TOLERANCE_RADIANS = Math.toRadians(12.0);

    /** 前向障碍探测距离（像素）。 */
    private static final double WALL_PROBE_DISTANCE = GameConfig.TILE_SIZE * 0.55;

    /** 当前对局使用的战术地图。 */
    private final ArenaMap map;

    /** 距离下一次允许开火的剩余冷却时间（秒）。 */
    private double fireCooldownSeconds;

    /** 当前是否处于近距横向切线机动状态（配合滞回区间避免在阈值两侧两帧振荡）。 */
    private boolean strafingMode;

    /** 横移期间视线连续被遮挡的时长（秒）。 */
    private double sightLossSeconds;

    /** 当前横移是否沿反向切线进行，避免绕开墙角后立即折返。 */
    private boolean reverseStrafe;

    /**
     * 创建普通难度 AI 策略。
     *
     * @param map 当前战术地图，不能为空
     * @throws NullPointerException 如果地图为 {@code null}
     */
    public NormalAiStrategy(ArenaMap map) {
        this.map = Objects.requireNonNull(map, "战术地图不能为空");
        this.fireCooldownSeconds = 0.0;
        this.strafingMode = false;
        this.sightLossSeconds = 0.0;
        this.reverseStrafe = false;
    }

    /**
     * 计算普通 AI 在本帧的网格寻路绕障与直线瞄准射击指令。
     * 若炮塔尚未转至目标角，则先转动炮塔而不提前开火浪费冷却。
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

        Optional<Tank> enemyOpt = AiTactics.findNearestEnemy(self, world);
        if (enemyOpt.isEmpty()) {
            strafingMode = false;
            sightLossSeconds = 0.0;
            return ControlCommand.IDLE;
        }

        Vector2D selfPos = self.getPosition();
        Vector2D enemyPos = enemyOpt.get().getPosition();
        double distance = selfPos.distanceTo(enemyPos);
        double aimAngle = enemyPos.subtract(selfPos).angle();
        boolean clearLineOfSight = AiTactics.hasClearLineOfSight(map, selfPos, enemyPos);

        // 仅对横移退出做视野防抖，开火仍要求本帧视线畅通。
        sightLossSeconds = strafingMode && !clearLineOfSight ? sightLossSeconds + deltaSeconds : 0.0;
        if (distance > STRAFE_EXIT_DISTANCE || sightLossSeconds >= STRAFE_LOS_LOSS_DELAY_SECONDS) {
            strafingMode = false;
        } else if (!strafingMode && clearLineOfSight && distance < STRAFE_ENTER_DISTANCE) {
            strafingMode = true;
            reverseStrafe = false;
        }

        Direction moveDirection;
        if (strafingMode) {
            double angle = aimAngle + (reverseStrafe ? -Math.PI / 2.0 : Math.PI / 2.0);
            Vector2D tangent = Vector2D.fromAngle(angle).scale(GameConfig.TILE_SIZE * 2.0);
            moveDirection = AiTactics.chooseNavigableDirection(map, selfPos, selfPos.add(tangent), WALL_PROBE_DISTANCE);
            // 墙角处优先选下一步仍能看见敌人的切线，避免横移进掩体后沿原路折返。
            if (clearLineOfSight && !keepsLineOfSight(selfPos, enemyPos, moveDirection)) {
                Direction opposite = AiTactics.chooseNavigableDirection(
                        map, selfPos, selfPos.subtract(tangent), WALL_PROBE_DISTANCE
                );
                if (keepsLineOfSight(selfPos, enemyPos, opposite)) {
                    moveDirection = opposite;
                    reverseStrafe = !reverseStrafe;
                }
            }
        } else {
            moveDirection = AiTactics.choosePathDirection(map, selfPos, enemyPos, WALL_PROBE_DISTANCE);
        }

        boolean canShoot = clearLineOfSight
                && fireCooldownSeconds <= 0.0
                && AiTactics.isTurretAligned(self, aimAngle, TURRET_FIRE_TOLERANCE_RADIANS);
        if (canShoot) {
            fireCooldownSeconds = FIRE_DECISION_COOLDOWN_SECONDS;
            return ControlCommand.withAim(moveDirection, true, aimAngle);
        }

        return ControlCommand.withAim(moveDirection, false, aimAngle);
    }

    /**
     * 按物理引擎的固定步长预测横移一步后能否继续直视敌人。
     *
     * @param position 自身当前坐标
     * @param target 敌人坐标
     * @param direction 待尝试的移动方向
     * @return 移动后视线仍畅通时返回 {@code true}
     */
    private boolean keepsLineOfSight(Vector2D position, Vector2D target, Direction direction) {
        double distance = GameConfig.TANK_MOVE_SPEED * GameConfig.FIXED_TIME_STEP;
        Vector2D step = Vector2D.of(direction.getUnitX() * distance, direction.getUnitY() * distance);
        return AiTactics.hasClearLineOfSight(map, position.add(step), target);
    }
}
