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
 * 行为特征：主动追踪最近敌方方位，遇掩体自动沿切线偏转绕障；
 * 进入过近距离时横向拉开身位，并在存在清晰直线视野时保持稳定冷却精准射击。
 */
public final class NormalAiStrategy implements AiStrategy {

    /** 期望与敌方保持的最小安全交战距离（像素）。 */
    private static final double MIN_ENGAGEMENT_DISTANCE = 140.0;

    /** 普通 AI 的稳定开火冷却（秒）。 */
    private static final double FIRE_DECISION_COOLDOWN_SECONDS = 0.65;

    /** 前向障碍探测距离（像素）。 */
    private static final double WALL_PROBE_DISTANCE = GameConfig.TILE_SIZE * 0.7;

    /** 当前对局使用的战术地图。 */
    private final ArenaMap map;

    /** 距离下一次允许开火的剩余冷却时间（秒）。 */
    private double fireCooldownSeconds;

    /**
     * 创建普通难度 AI 策略。
     *
     * @param map 当前战术地图，不能为空
     * @throws NullPointerException 如果地图为 {@code null}
     */
    public NormalAiStrategy(ArenaMap map) {
        this.map = Objects.requireNonNull(map, "战术地图不能为空");
        this.fireCooldownSeconds = 0.0;
    }

    /**
     * 计算普通 AI 在本帧的追踪绕障与直线瞄准射击指令。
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
        double distance = selfPos.distanceTo(enemyPos);
        double aimAngle = enemyPos.subtract(selfPos).angle();

        // 若距离敌方过近，朝垂直于连线的切线方向机动，避免贴脸硬拼；否则追踪绕障接近。
        Vector2D moveTarget;
        if (distance < MIN_ENGAGEMENT_DISTANCE) {
            Vector2D strafeOffset = Vector2D.fromAngle(aimAngle + Math.PI / 2.0).scale(GameConfig.TILE_SIZE * 2.0);
            moveTarget = selfPos.add(strafeOffset);
        } else {
            moveTarget = enemyPos;
        }
        Direction moveDirection = AiTactics.chooseNavigableDirection(map, selfPos, moveTarget, WALL_PROBE_DISTANCE);

        boolean canShoot = fireCooldownSeconds <= 0.0 && AiTactics.hasClearLineOfSight(map, selfPos, enemyPos);
        if (canShoot) {
            fireCooldownSeconds = FIRE_DECISION_COOLDOWN_SECONDS;
            return ControlCommand.withAim(moveDirection, true, aimAngle);
        }

        return ControlCommand.withAim(moveDirection, false, aimAngle);
    }
}
