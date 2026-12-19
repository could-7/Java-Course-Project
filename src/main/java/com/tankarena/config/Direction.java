package com.tankarena.config;

/**
 * 表示屏幕坐标中的八个移动方向和静止状态。
 * 横轴向右为正，纵轴向下为正。
 */
public enum Direction {

    /** 静止，两个轴均无位移。 */
    NONE(0, 0),

    /** 向上移动。 */
    UP(0, -1),

    /** 向下移动。 */
    DOWN(0, 1),

    /** 向左移动。 */
    LEFT(-1, 0),

    /** 向右移动。 */
    RIGHT(1, 0),

    /** 向左上方移动。 */
    UP_LEFT(-1, -1),

    /** 向右上方移动。 */
    UP_RIGHT(1, -1),

    /** 向左下方移动。 */
    DOWN_LEFT(-1, 1),

    /** 向右下方移动。 */
    DOWN_RIGHT(1, 1);

    /** 横轴上的原始方向分量，取值为 -1、0 或 1。 */
    private final int deltaX;

    /** 纵轴上的原始方向分量，取值为 -1、0 或 1。 */
    private final int deltaY;

    /**
     * 保存该方向在屏幕横轴和纵轴上的原始分量。
     *
     * @param deltaX 横轴方向分量，向右为正
     * @param deltaY 纵轴方向分量，向下为正
     */
    Direction(int deltaX, int deltaY) {
        this.deltaX = deltaX;
        this.deltaY = deltaY;
    }

    /**
     * 获取归一化前的横轴方向分量。
     *
     * @return 向左为 -1，无横向移动为 0，向右为 1
     */
    public int getDeltaX() {
        return deltaX;
    }

    /**
     * 获取归一化前的纵轴方向分量。
     *
     * @return 向上为 -1，无纵向移动为 0，向下为 1
     */
    public int getDeltaY() {
        return deltaY;
    }

    /**
     * 获取单位移动方向在横轴上的分量。
     *
     * @return 归一化后的横轴分量，静止时为 0.0
     */
    public double getUnitX() {
        // 斜向原始长度为根号 2，两个分量同除以该长度，使斜向和直向速度一致。
        // 使用 JDK 自带的 Math，使基础配置包无需依赖项目的 math 包。
        return deltaX != 0 && deltaY != 0 ? deltaX / Math.sqrt(2.0) : deltaX;
    }

    /**
     * 获取单位移动方向在纵轴上的分量。
     *
     * @return 归一化后的纵轴分量，静止时为 0.0
     */
    public double getUnitY() {
        // 纵轴沿用横轴的缩放比例，使斜向的总长度为 1。
        return deltaX != 0 && deltaY != 0 ? deltaY / Math.sqrt(2.0) : deltaY;
    }

    /**
     * 判断当前方向是否表示移动。
     *
     * @return 有移动方向时返回 {@code true}，静止时返回 {@code false}
     */
    public boolean isMoving() {
        return this != NONE;
    }

    /**
     * 根据两个轴的输入符号查找对应方向，输入幅度不影响结果。
     *
     * @param horizontal 横轴输入，负数向左，正数向右
     * @param vertical 纵轴输入，负数向上，正数向下
     * @return 对应的方向，两个输入均为零时返回 {@link #NONE}
     */
    public static Direction fromAxes(int horizontal, int vertical) {
        // 与零比较，把任意整数转换成 -1、0 或 1，包括整数的最大值和最小值。
        int normalizedX = Integer.compare(horizontal, 0);
        int normalizedY = Integer.compare(vertical, 0);

        for (Direction direction : values()) {
            if (direction.deltaX == normalizedX && direction.deltaY == normalizedY) {
                return direction;
            }
        }
        return NONE;
    }
}
