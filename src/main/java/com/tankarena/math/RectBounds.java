package com.tankarena.math;

import java.util.Objects;

/**
 * 表示边与坐标轴平行的不可变矩形（轴对齐包围盒，简称 AABB）。
 * 矩形由横纵坐标的最小值和沿两个坐标轴的尺寸确定。
 */
public final class RectBounds {
    /** 最小横坐标。 */
    private final double x;

    /** 最小纵坐标。 */
    private final double y;

    /** 沿横轴的宽度。 */
    private final double width;

    /** 沿纵轴的高度。 */
    private final double height;

    /**
     * 创建给定位置和尺寸的矩形。宽度和高度可以为零。
     *
     * @param x 最小横坐标
     * @param y 最小纵坐标
     * @param width 沿横轴的宽度
     * @param height 沿纵轴的高度
     * @throws IllegalArgumentException 如果宽度或高度小于零
     */
    public RectBounds(double x, double y, double width, double height) {
        if (width < 0.0 || height < 0.0) {
            throw new IllegalArgumentException("矩形的宽度和高度不能为负数");
        }
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /**
     * 获取矩形起点的横坐标。
     *
     * @return 矩形起点的横坐标
     */
    public double getX() {
        return x;
    }

    /**
     * 获取矩形起点的纵坐标。
     *
     * @return 矩形起点的纵坐标
     */
    public double getY() {
        return y;
    }

    /**
     * 获取矩形沿横轴的尺寸。
     *
     * @return 矩形的宽度
     */
    public double getWidth() {
        return width;
    }

    /**
     * 获取矩形沿纵轴的尺寸。
     *
     * @return 矩形的高度
     */
    public double getHeight() {
        return height;
    }

    /**
     * 获取横轴上的下边界。
     *
     * @return 最小横坐标
     */
    public double getMinX() {
        return x;
    }

    /**
     * 获取纵轴上的下边界。
     *
     * @return 最小纵坐标
     */
    public double getMinY() {
        return y;
    }

    /**
     * 获取沿横轴从起点移动一个宽度后的坐标。
     *
     * @return 最大横坐标
     */
    public double getMaxX() {
        return x + width;
    }

    /**
     * 获取沿纵轴从起点移动一个高度后的坐标。
     *
     * @return 最大纵坐标
     */
    public double getMaxY() {
        return y + height;
    }

    /**
     * 计算矩形中心沿横轴的位置。
     *
     * @return 中心点的横坐标
     */
    public double getCenterX() {
        return x + width / 2.0;
    }

    /**
     * 计算矩形中心沿纵轴的位置。
     *
     * @return 中心点的纵坐标
     */
    public double getCenterY() {
        return y + height / 2.0;
    }

    /**
     * 获取矩形中心点的坐标。
     *
     * @return 表示矩形中心点的新向量
     */
    public Vector2D getCenter() {
        return Vector2D.of(getCenterX(), getCenterY());
    }

    /**
     * 判断给定坐标是否位于矩形内部或边界上。
     *
     * @param px 待检查点的横坐标
     * @param py 待检查点的纵坐标
     * @return 点位于矩形内部或边界上时返回 true
     */
    public boolean contains(double px, double py) {
        return px >= getMinX() && px <= getMaxX()
                && py >= getMinY() && py <= getMaxY();
    }

    /**
     * 判断给定点是否位于矩形内部或边界上。
     *
     * @param point 待检查点的坐标
     * @return 点位于矩形内部或边界上时返回 true
     * @throws NullPointerException 如果待检查点为 null
     */
    public boolean contains(Vector2D point) {
        Objects.requireNonNull(point, "待检查的点不能为空");
        return contains(point.getX(), point.getY());
    }

    /**
     * 使用严格边界比较判断两个矩形是否相交。
     *
     * @param other 参与相交判断的另一个矩形
     * @return 在两个坐标轴上，各矩形的最小坐标均严格小于对方的最大坐标时返回 true
     * @throws NullPointerException 如果另一个矩形为 null
     */
    public boolean intersects(RectBounds other) {
        Objects.requireNonNull(other, "参与相交判断的矩形不能为空");
        return getMinX() < other.getMaxX() && getMaxX() > other.getMinX()
                && getMinY() < other.getMaxY() && getMaxY() > other.getMinY();
    }

    /**
     * 求矩形区域内距离给定点最近的位置。给定点在区域内时，最近位置就是该点。
     *
     * @param point 用于查找最近位置的点
     * @return 表示最近点坐标的新向量
     * @throws NullPointerException 如果给定点为 null
     */
    public Vector2D closestPointTo(Vector2D point) {
        Objects.requireNonNull(point, "用于查找最近位置的点不能为空");
        // 逐轴把坐标限制在边界内：区间内保留原值，越界就取该侧端点。
        double closestX = Math.max(getMinX(), Math.min(point.getX(), getMaxX()));
        double closestY = Math.max(getMinY(), Math.min(point.getY(), getMaxY()));
        // 到圆心的距离用于碰撞检测；圆心在外且位移非零时，归一化后可作反弹法线。
        return Vector2D.of(closestX, closestY);
    }

    /**
     * 判断圆形与矩形区域是否相交或相切。
     *
     * @param center 圆心坐标
     * @param radius 圆的半径
     * @return 圆心到矩形最近点的距离小于或等于半径时返回 true
     * @throws NullPointerException 如果圆心为 null
     * @throws IllegalArgumentException 如果半径小于零
     */
    public boolean intersectsCircle(Vector2D center, double radius) {
        Objects.requireNonNull(center, "圆心不能为空");
        if (radius < 0.0) {
            throw new IllegalArgumentException("圆的半径不能为负数");
        }

        Vector2D closestPoint = closestPointTo(center);
        double dx = center.getX() - closestPoint.getX();
        double dy = center.getY() - closestPoint.getY();
        // 距离和半径均为非负数，比较平方可保留大小关系并省去开平方。
        return dx * dx + dy * dy <= radius * radius;
    }

    /**
     * 根据位置和尺寸判断两个矩形是否相等。
     *
     * @param obj 要比较的对象，可以为 null
     * @return 对象是轴对齐矩形且位置和尺寸分别相等时返回 true
     */
    @Override
    public boolean equals(Object obj) {
        // Double.compare 对正负零和 NaN 的处理方式与字段的哈希规则一致。
        return obj instanceof RectBounds other
                && Double.compare(x, other.x) == 0
                && Double.compare(y, other.y) == 0
                && Double.compare(width, other.width) == 0
                && Double.compare(height, other.height) == 0;
    }

    /**
     * 根据矩形的位置和尺寸计算哈希值。
     *
     * @return 与相等性判断一致的哈希值
     */
    @Override
    public int hashCode() {
        return Objects.hash(x, y, width, height);
    }

    /**
     * 生成包含矩形位置和尺寸的调试文本。
     *
     * @return 矩形的字符串表示
     */
    @Override
    public String toString() {
        return "RectBounds{x=" + x + ", y=" + y + ", width=" + width + ", height=" + height + "}";
    }
}
