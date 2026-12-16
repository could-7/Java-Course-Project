package com.tankarena.controller;

import com.tankarena.config.Direction;
import com.tankarena.math.Vector2D;

import java.util.Objects;

/**
 * 表示控制器在单帧内生成的不可变坦克操控指令。
 * 包含移动方向、开火意图以及可选的显式瞄准角（用于 AI 精准瞄准或跳弹角度控制）。
 */
public final class ControlCommand {

    /** 不移动且不开火的共享空指令。 */
    public static final ControlCommand IDLE = new ControlCommand(Direction.NONE, false, null);

    /** 本帧期望的移动方向，不可为空。 */
    private final Direction moveDirection;

    /** 本帧是否尝试开火。 */
    private final boolean firing;

    /** 可选的显式炮塔瞄准角度（弧度）；为 {@code null} 时炮塔跟随移动方向转向。 */
    private final Double aimAngleRadians;

    /**
     * 创建不指定显式瞄准角的控制指令（炮塔默认随移动方向平滑转向）。
     *
     * @param moveDirection 移动方向，不能为空
     * @param firing 是否开火
     * @throws NullPointerException 如果移动方向为 {@code null}
     */
    public ControlCommand(Direction moveDirection, boolean firing) {
        this(moveDirection, firing, null);
    }

    /**
     * 创建包含可选显式瞄准角的完整控制指令。
     *
     * @param moveDirection 移动方向，不能为空
     * @param firing 是否开火
     * @param aimAngleRadians 显式炮塔瞄准角度（弧度），可为 {@code null}
     * @throws NullPointerException 如果移动方向为 {@code null}
     * @throws IllegalArgumentException 如果显式瞄准角为非有限数值（NaN 或无穷大）
     */
    public ControlCommand(Direction moveDirection, boolean firing, Double aimAngleRadians) {
        this.moveDirection = Objects.requireNonNull(moveDirection, "移动方向不能为空");
        if (aimAngleRadians != null && !Double.isFinite(aimAngleRadians)) {
            throw new IllegalArgumentException("显式瞄准角度必须为有限数值");
        }
        this.firing = firing;
        this.aimAngleRadians = aimAngleRadians;
    }

    /**
     * 创建标准移动与开火控制指令。
     *
     * @param moveDirection 移动方向，不能为空
     * @param firing 是否开火
     * @return 新建的控制指令
     * @throws NullPointerException 如果移动方向为 {@code null}
     */
    public static ControlCommand of(Direction moveDirection, boolean firing) {
        return new ControlCommand(moveDirection, firing, null);
    }

    /**
     * 创建带显式瞄准角的控制指令，便于人机 AI 指定射击或跳弹角度。
     *
     * @param moveDirection 移动方向，不能为空
     * @param firing 是否开火
     * @param aimAngleRadians 显式炮塔瞄准角度（弧度）
     * @return 新建的控制指令
     * @throws NullPointerException 如果移动方向为 {@code null}
     * @throws IllegalArgumentException 如果瞄准角度为 NaN 或无穷大
     */
    public static ControlCommand withAim(Direction moveDirection, boolean firing, double aimAngleRadians) {
        return new ControlCommand(moveDirection, firing, aimAngleRadians);
    }

    /**
     * 获取本帧期望的移动方向枚举。
     *
     * @return 移动方向枚举
     */
    public Direction getMoveDirection() {
        return moveDirection;
    }

    /**
     * 获取归一化后的单位移动向量（静止时为零向量）。
     *
     * @return 单位移动向量
     */
    public Vector2D getMoveVector() {
        if (!moveDirection.isMoving()) {
            return Vector2D.ZERO;
        }
        return Vector2D.of(moveDirection.getUnitX(), moveDirection.getUnitY());
    }

    /**
     * 判断本帧是否请求开火。
     *
     * @return 请求开火返回 {@code true}，否则返回 {@code false}
     */
    public boolean isFiring() {
        return firing;
    }

    /**
     * 判断本指令是否携带显式炮塔瞄准角度。
     *
     * @return 存在显式瞄准角度时返回 {@code true}
     */
    public boolean hasExplicitAimAngle() {
        return aimAngleRadians != null;
    }

    /**
     * 获取显式炮塔瞄准角度（弧度）。
     *
     * @return 显式瞄准角度，未指定时返回 {@code null}
     */
    public Double getAimAngleRadians() {
        return aimAngleRadians;
    }

    /**
     * 判断两个控制指令的移动方向、开火标志与瞄准角是否完全一致。
     *
     * @param obj 待比较对象，可为 {@code null}
     * @return 全部属性相等时返回 {@code true}
     */
    @Override
    public boolean equals(Object obj) {
        return obj instanceof ControlCommand other
                && moveDirection == other.moveDirection
                && firing == other.firing
                && Objects.equals(aimAngleRadians, other.aimAngleRadians);
    }

    /**
     * 根据控制指令的全部字段计算哈希值。
     *
     * @return 与相等性判断一致的哈希值
     */
    @Override
    public int hashCode() {
        return Objects.hash(moveDirection, firing, aimAngleRadians);
    }

    /**
     * 生成控制指令的调试字符串。
     *
     * @return 控制指令的字符串表示
     */
    @Override
    public String toString() {
        return "ControlCommand{"
                + "moveDirection=" + moveDirection
                + ", firing=" + firing
                + ", aimAngleRadians=" + aimAngleRadians
                + '}';
    }
}
