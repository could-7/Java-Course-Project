package com.tankarena.controller;

import com.tankarena.config.Direction;

import java.util.Objects;

/**
 * 表示与图形界面框架无关的玩家按键快照（DTO）。
 * 界面层负责将 Swing {@code KeyEvent} 翻译为本对象后传入控制器，
 * 从而保证逻辑层与控制器包完全不依赖 Swing/AWT 类库。
 */
public final class InputState {

    /** 所有按键均未按下的共享空闲输入状态。 */
    public static final InputState IDLE = new InputState(false, false, false, false, false);

    /** 是否按下向上移动键。 */
    private final boolean up;

    /** 是否按下向下移动键。 */
    private final boolean down;

    /** 是否按下向左移动键。 */
    private final boolean left;

    /** 是否按下向右移动键。 */
    private final boolean right;

    /** 是否按下开火键。 */
    private final boolean firing;

    /**
     * 创建包含四方向移动标志与开火标志的不可变输入状态快照。
     *
     * @param up 是否向上移动
     * @param down 是否向下移动
     * @param left 是否向左移动
     * @param right 是否向右移动
     * @param firing 是否触发开火
     */
    public InputState(boolean up, boolean down, boolean left, boolean right, boolean firing) {
        this.up = up;
        this.down = down;
        this.left = left;
        this.right = right;
        this.firing = firing;
    }

    /**
     * 判断是否按下向上移动键。
     *
     * @return 按下返回 {@code true}，否则返回 {@code false}
     */
    public boolean isUp() {
        return up;
    }

    /**
     * 判断是否按下向下移动键。
     *
     * @return 按下返回 {@code true}，否则返回 {@code false}
     */
    public boolean isDown() {
        return down;
    }

    /**
     * 判断是否按下向左移动键。
     *
     * @return 按下返回 {@code true}，否则返回 {@code false}
     */
    public boolean isLeft() {
        return left;
    }

    /**
     * 判断是否按下向右移动键。
     *
     * @return 按下返回 {@code true}，否则返回 {@code false}
     */
    public boolean isRight() {
        return right;
    }

    /**
     * 判断是否按下开火键。
     *
     * @return 按下返回 {@code true}，否则返回 {@code false}
     */
    public boolean isFiring() {
        return firing;
    }

    /**
     * 将四方向按键状态合成为八方向或静止枚举。
     * 同时按下相反方向键（如左与右）时会自动抵消为该轴无位移。
     *
     * @return 合成后的移动方向枚举
     */
    public Direction toDirection() {
        int horizontal = (right ? 1 : 0) - (left ? 1 : 0);
        int vertical = (down ? 1 : 0) - (up ? 1 : 0);
        return Direction.fromAxes(horizontal, vertical);
    }

    /**
     * 按各按键标志判断两个输入状态快照是否相等。
     *
     * @param obj 待比较对象，可为 {@code null}
     * @return 两个输入状态完全一致时返回 {@code true}
     */
    @Override
    public boolean equals(Object obj) {
        return obj instanceof InputState other
                && up == other.up
                && down == other.down
                && left == other.left
                && right == other.right
                && firing == other.firing;
    }

    /**
     * 根据所有按键标志计算哈希值。
     *
     * @return 与相等性判断一致的哈希值
     */
    @Override
    public int hashCode() {
        return Objects.hash(up, down, left, right, firing);
    }

    /**
     * 生成包含各按键状态的调试文本。
     *
     * @return 输入状态的字符串表示
     */
    @Override
    public String toString() {
        return "InputState{"
                + "up=" + up
                + ", down=" + down
                + ", left=" + left
                + ", right=" + right
                + ", firing=" + firing
                + '}';
    }
}
