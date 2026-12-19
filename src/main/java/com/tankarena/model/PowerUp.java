package com.tankarena.model;

import com.tankarena.config.GameConfig;
import com.tankarena.config.PowerUpType;
import com.tankarena.math.Vector2D;

import java.util.Objects;

/**
 * 【补齐说明】本类由 AI 助手按 M2 契约补齐，抽象表示战场中可被坦克拾取的增益道具。
 * 统一封装道具编号、类型、位置、碰撞半径与生命周期，具体增益效果由子类通过
 * {@link #applyTo(Tank)} 多态实现，避免引擎层使用大量 if-else 判断道具类型。
 */
public abstract class PowerUp extends GameEntity {

    /** 道具类型，不可为空。 */
    private final PowerUpType type;

    /**
     * 创建一枚位于指定坐标的增益道具。
     *
     * @param id 道具唯一编号，不能为空或空白
     * @param type 道具类型，不能为空
     * @param position 道具中心坐标，不能为空且必须为有限数值
     * @throws NullPointerException 如果编号、类型或坐标为 {@code null}
     * @throws IllegalArgumentException 如果编号为空白或坐标分量非有限
     */
    protected PowerUp(String id, PowerUpType type, Vector2D position) {
        super(id, position, GameConfig.POWER_UP_RADIUS);
        this.type = Objects.requireNonNull(type, "道具类型不能为空");
    }

    /**
     * 将本道具的增益效果应用到拾取它的坦克上。
     *
     * @param tank 拾取道具的坦克，不能为空
     * @throws NullPointerException 如果坦克为 {@code null}
     */
    public abstract void applyTo(Tank tank);

    /**
     * 推进道具自身的生命周期状态。静态道具不随时间移动，仅校验时间步长合法性。
     *
     * @param deltaSeconds 本帧固定时间步长（秒），必须为非负有限数值
     * @throws IllegalArgumentException 如果时间步长为负数、{@code NaN} 或无穷大
     */
    @Override
    public void update(double deltaSeconds) {
        requireValidDeltaSeconds(deltaSeconds);
    }

    /**
     * 获取道具类型。
     *
     * @return 道具类型
     */
    public PowerUpType getType() {
        return type;
    }

    /**
     * 根据道具类型创建对应的多态道具子类实例。
     *
     * @param id 道具唯一编号，不能为空或空白
     * @param type 道具类型，不能为空
     * @param position 道具中心坐标，不能为空且必须为有限数值
     * @return 对应类型的道具实例
     * @throws NullPointerException 如果任一参数为 {@code null}
     * @throws IllegalArgumentException 如果编号为空白或坐标分量非有限
     */
    public static PowerUp create(String id, PowerUpType type, Vector2D position) {
        Objects.requireNonNull(type, "道具类型不能为空");
        return switch (type) {
            case SHIELD -> new ShieldPowerUp(id, position);
            case SPEED_BOOST -> new SpeedBoostPowerUp(id, position);
            case TRIPLE_SHOT -> new TripleShotPowerUp(id, position);
        };
    }
}
