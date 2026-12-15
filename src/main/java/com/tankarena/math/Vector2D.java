package com.tankarena.math;

import java.util.Objects;

/**
 * 表示由横向分量和纵向分量组成的不可变二维向量。
 * 可用于描述位置、位移、速度或方向。
 */
public final class Vector2D {
    /** 两个分量都为零的共享向量。 */
    public static final Vector2D ZERO = new Vector2D(0.0, 0.0);

    /** 判断向量是否接近零时使用的长度阈值。 */
    private static final double EPSILON = 1e-9;

    /** 横向分量。 */
    private final double x;

    /** 纵向分量。 */
    private final double y;

    /**
     * 以给定分量创建向量。分量一经赋值便固定，后续运算通过返回结果表达变化。
     *
     * @param x 横向分量
     * @param y 纵向分量
     */
    public Vector2D(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * 根据两个分量创建新向量。
     *
     * @param x 横向分量
     * @param y 纵向分量
     * @return 新建的二维向量
     */
    public static Vector2D of(double x, double y) {
        return new Vector2D(x, y);
    }

    /**
     * 根据相对于横轴正方向的弧度角创建单位向量。
     *
     * @param radians 方向角，单位为弧度
     * @return 指向给定角度的单位向量
     */
    public static Vector2D fromAngle(double radians) {
        return new Vector2D(Math.cos(radians), Math.sin(radians));
    }

    /**
     * 获取横向分量。
     *
     * @return 横向分量
     */
    public double getX() {
        return x;
    }

    /**
     * 获取纵向分量。
     *
     * @return 纵向分量
     */
    public double getY() {
        return y;
    }

    /**
     * 逐分量相加，得到新的向量。
     *
     * @param other 要加上的向量
     * @return 当前向量与给定向量的和
     * @throws NullPointerException 如果要加上的向量为 null
     */
    public Vector2D add(Vector2D other) {
        Objects.requireNonNull(other, "要加上的向量不能为空");
        return new Vector2D(x + other.x, y + other.y);
    }

    /**
     * 从当前向量中逐分量减去给定向量。
     *
     * @param other 要减去的向量
     * @return 当前向量与给定向量的差
     * @throws NullPointerException 如果要减去的向量为 null
     */
    public Vector2D subtract(Vector2D other) {
        Objects.requireNonNull(other, "要减去的向量不能为空");
        return new Vector2D(x - other.x, y - other.y);
    }

    /**
     * 将两个分量同时乘以给定倍数。
     *
     * @param factor 缩放倍数
     * @return 缩放后得到的新向量
     */
    public Vector2D scale(double factor) {
        return new Vector2D(x * factor, y * factor);
    }

    /**
     * 计算向量长度的平方，适合只需比较长度大小的场景。
     *
     * @return 两个分量的平方和
     */
    public double lengthSquared() {
        return x * x + y * y;
    }

    /**
     * 计算向量的欧几里得长度。
     *
     * @return 向量的长度
     */
    public double length() {
        return Math.hypot(x, y);
    }

    /**
     * 判断向量长度是否在零向量的容差范围内。
     *
     * @return 长度小于或等于容差阈值时返回 true
     */
    public boolean isZero() {
        // 浮点运算可能留下极小的残差，比较长度平方即可应用容差。
        return lengthSquared() <= EPSILON * EPSILON;
    }

    /**
     * 将向量转换为同方向的单位向量。
     *
     * @return 同方向的新单位向量，长度小于或等于容差阈值时返回共享零向量
     */
    public Vector2D normalize() {
        double magnitude = length();
        // 接近零的向量没有稳定的方向，也应避免用零作除数。
        if (magnitude <= EPSILON) {
            return ZERO;
        }
        return new Vector2D(x / magnitude, y / magnitude);
    }

    /**
     * 计算点积，即对应分量的乘积之和。
     *
     * @param other 参与点积的另一个向量
     * @return 两个向量的点积
     * @throws NullPointerException 如果另一个向量为 null
     */
    public double dot(Vector2D other) {
        Objects.requireNonNull(other, "参与点积的向量不能为空");
        return x * other.x + y * other.y;
    }

    /**
     * 将两个向量视为坐标点，计算两点之间的直线距离。
     *
     * @param other 目标点的坐标
     * @return 当前点与目标点之间的欧几里得距离
     * @throws NullPointerException 如果目标点为 null
     */
    public double distanceTo(Vector2D other) {
        Objects.requireNonNull(other, "目标点不能为空");
        return Math.hypot(x - other.x, y - other.y);
    }

    /**
     * 根据两个分量计算相对于横轴正方向的角度。
     *
     * @return 以弧度表示的角度，范围为负 π 到正 π
     */
    public double angle() {
        return Math.atan2(y, x);
    }

    /**
     * 将向量绕坐标原点旋转给定角度。
     *
     * @param radians 旋转角度，单位为弧度
     * @return 旋转后得到的新向量
     */
    public Vector2D rotate(double radians) {
        double cosine = Math.cos(radians);
        double sine = Math.sin(radians);
        // 将两个分量乘以二维旋转矩阵，得到旋转后的横纵分量。
        return new Vector2D(x * cosine - y * sine, x * sine + y * cosine);
    }

    /**
     * 按照双精度浮点数的比较规则判断两个向量的分量是否分别相等。
     *
     * @param obj 要比较的对象，可以为 null
     * @return 对象是二维向量且两个分量分别相等时返回 true
     */
    @Override
    public boolean equals(Object obj) {
        // Double.compare 区分正零和负零，并将 NaN 视为相等，与分量的哈希规则一致。
        return obj instanceof Vector2D other
                && Double.compare(x, other.x) == 0
                && Double.compare(y, other.y) == 0;
    }

    /**
     * 根据两个分量计算哈希值。
     *
     * @return 与相等性判断一致的哈希值
     */
    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    /**
     * 生成包含横向和纵向分量的调试文本。
     *
     * @return 向量的字符串表示
     */
    @Override
    public String toString() {
        return "Vector2D{x=" + x + ", y=" + y + "}";
    }
}
