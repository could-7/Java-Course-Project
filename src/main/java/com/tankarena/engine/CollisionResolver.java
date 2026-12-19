package com.tankarena.engine;

import com.tankarena.math.RectBounds;
import com.tankarena.math.Vector2D;

import java.util.List;
import java.util.Objects;

/**
 * 【补齐说明】本类由 AI 助手按 M1 引擎需求补齐，集中提供圆与轴对齐墙体的碰撞检测、
 * 法线计算、穿透修正以及坦克分轴滑动等纯几何工具方法，不依赖任何 Swing/AWT 类。
 */
public final class CollisionResolver {

    /** 浮点距离判定使用的极小容差，避免除零并消除浮点残差。 */
    private static final double DISTANCE_EPSILON = 1e-9;

    /** 推出墙体后额外保留的安全净距，防止下一帧再次判定为相切碰撞。 */
    private static final double PUSH_OUT_MARGIN = 1e-6;

    /** 将圆形推出墙体时的最大迭代次数，用于处理多个相邻墙体的情况。 */
    private static final int MAX_PUSH_OUT_ITERATIONS = 4;

    /**
     * 私有构造方法，禁止外部实例化几何工具类。
     */
    private CollisionResolver() {
    }

    /**
     * 判断给定圆形是否与任意一堵墙相交或相切。
     *
     * @param center 圆心坐标，不能为空
     * @param radius 圆形半径，必须为非负有限数值
     * @param walls 墙体边界列表，不能为空
     * @return 与任意一堵墙相交或相切时返回 {@code true}
     * @throws NullPointerException 如果圆心或墙体列表为 {@code null}
     * @throws IllegalArgumentException 如果半径为负数、{@code NaN} 或无穷大
     */
    public static boolean collidesWithAnyWall(Vector2D center, double radius, List<RectBounds> walls) {
        Objects.requireNonNull(center, "圆心不能为空");
        Objects.requireNonNull(walls, "墙体边界列表不能为空");
        if (!Double.isFinite(radius) || radius < 0.0) {
            throw new IllegalArgumentException("圆形半径必须为非负有限数值");
        }
        for (RectBounds wall : walls) {
            if (wall.intersectsCircle(center, radius)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 计算坦克单帧位移在墙体阻挡后的落点：先尝试横轴移动，再在横轴结果上尝试纵轴移动，
     * 任一轴会撞墙时仅取消该轴位移，从而实现贴墙滑动而不卡死。
     *
     * @param start 坦克当前中心坐标，不能为空
     * @param displacement 本帧期望位移向量，不能为空
     * @param radius 坦克碰撞半径，必须为非负有限数值
     * @param walls 墙体边界列表，不能为空
     * @return 不发生穿墙的实际落点坐标
     * @throws NullPointerException 如果起点、位移或墙体列表为 {@code null}
     * @throws IllegalArgumentException 如果半径为负数或非有限数值
     */
    public static Vector2D resolveTankMovement(
            Vector2D start,
            Vector2D displacement,
            double radius,
            List<RectBounds> walls
    ) {
        Objects.requireNonNull(start, "坦克起点不能为空");
        Objects.requireNonNull(displacement, "期望位移不能为空");
        Objects.requireNonNull(walls, "墙体边界列表不能为空");
        if (!Double.isFinite(radius) || radius < 0.0) {
            throw new IllegalArgumentException("坦克碰撞半径必须为非负有限数值");
        }
        Vector2D position = start;
        if (displacement.getX() != 0.0) {
            Vector2D movedX = Vector2D.of(position.getX() + displacement.getX(), position.getY());
            if (!collidesWithAnyWall(movedX, radius, walls)) {
                position = movedX;
            }
        }
        if (displacement.getY() != 0.0) {
            Vector2D movedY = Vector2D.of(position.getX(), position.getY() + displacement.getY());
            if (!collidesWithAnyWall(movedY, radius, walls)) {
                position = movedY;
            }
        }
        return position;
    }

    /**
     * 计算从墙体表面指向圆心的单位分离法线；当圆心位于矩形内部时退化为距离最近边的外法线。
     *
     * @param center 圆心坐标，不能为空
     * @param bounds 墙体矩形边界，不能为空
     * @return 单位长度的墙体分离法线
     * @throws NullPointerException 如果圆心或矩形边界为 {@code null}
     */
    public static Vector2D collisionNormal(Vector2D center, RectBounds bounds) {
        Objects.requireNonNull(center, "圆心不能为空");
        Objects.requireNonNull(bounds, "墙体矩形边界不能为空");
        Vector2D closestPoint = bounds.closestPointTo(center);
        double offsetX = center.getX() - closestPoint.getX();
        double offsetY = center.getY() - closestPoint.getY();
        double distance = Math.hypot(offsetX, offsetY);
        if (distance > DISTANCE_EPSILON) {
            return Vector2D.of(offsetX / distance, offsetY / distance);
        }

        // 圆心落在矩形内部或边界上：选择距离圆心最近的边，以其外法线作为分离方向。
        double toLeft = center.getX() - bounds.getMinX();
        double toRight = bounds.getMaxX() - center.getX();
        double toTop = center.getY() - bounds.getMinY();
        double toBottom = bounds.getMaxY() - center.getY();
        double nearestEdge = Math.min(Math.min(toLeft, toRight), Math.min(toTop, toBottom));
        if (nearestEdge == toLeft) {
            return Vector2D.of(-1.0, 0.0);
        }
        if (nearestEdge == toRight) {
            return Vector2D.of(1.0, 0.0);
        }
        if (nearestEdge == toTop) {
            return Vector2D.of(0.0, -1.0);
        }
        return Vector2D.of(0.0, 1.0);
    }

    /**
     * 若圆形与指定墙体相交，则沿分离法线把圆心推出到墙体外部并保留极小安全净距。
     *
     * @param center 圆心坐标，不能为空
     * @param radius 圆形半径，必须为非负有限数值
     * @param bounds 墙体矩形边界，不能为空
     * @return 修正后的圆心坐标；未相交时原样返回
     * @throws NullPointerException 如果圆心或矩形边界为 {@code null}
     * @throws IllegalArgumentException 如果半径为负数或非有限数值
     */
    public static Vector2D depenetrate(Vector2D center, double radius, RectBounds bounds) {
        Objects.requireNonNull(center, "圆心不能为空");
        Objects.requireNonNull(bounds, "墙体矩形边界不能为空");
        if (!Double.isFinite(radius) || radius < 0.0) {
            throw new IllegalArgumentException("圆形半径必须为非负有限数值");
        }
        if (!bounds.intersectsCircle(center, radius)) {
            return center;
        }
        Vector2D closestPoint = bounds.closestPointTo(center);
        double offsetX = center.getX() - closestPoint.getX();
        double offsetY = center.getY() - closestPoint.getY();
        double distance = Math.hypot(offsetX, offsetY);
        Vector2D normal = collisionNormal(center, bounds);
        double penetrationDepth;
        if (distance > DISTANCE_EPSILON) {
            penetrationDepth = radius - distance;
        } else {
            // 圆心处在矩形内部：需要越过最近边再额外推出一个半径。
            double distanceToEdge;
            if (normal.getX() < -0.5) {
                distanceToEdge = center.getX() - bounds.getMinX();
            } else if (normal.getX() > 0.5) {
                distanceToEdge = bounds.getMaxX() - center.getX();
            } else if (normal.getY() < -0.5) {
                distanceToEdge = center.getY() - bounds.getMinY();
            } else {
                distanceToEdge = bounds.getMaxY() - center.getY();
            }
            penetrationDepth = distanceToEdge + radius;
        }
        double pushDistance = Math.max(0.0, penetrationDepth) + PUSH_OUT_MARGIN;
        return Vector2D.of(
                center.getX() + normal.getX() * pushDistance,
                center.getY() + normal.getY() * pushDistance
        );
    }

    /**
     * 把圆形从所有相交墙体中逐轮推出，用于处理贴墙生成炮弹或相邻墙体夹角的穿透修正。
     *
     * @param center 圆心坐标，不能为空
     * @param radius 圆形半径，必须为非负有限数值
     * @param walls 墙体边界列表，不能为空
     * @return 修正后的圆心坐标
     * @throws NullPointerException 如果圆心或墙体列表为 {@code null}
     * @throws IllegalArgumentException 如果半径为负数或非有限数值
     */
    public static Vector2D pushOutOfWalls(Vector2D center, double radius, List<RectBounds> walls) {
        Objects.requireNonNull(center, "圆心不能为空");
        Objects.requireNonNull(walls, "墙体边界列表不能为空");
        if (!Double.isFinite(radius) || radius < 0.0) {
            throw new IllegalArgumentException("圆形半径必须为非负有限数值");
        }
        Vector2D corrected = center;
        for (int iteration = 0; iteration < MAX_PUSH_OUT_ITERATIONS; iteration++) {
            boolean moved = false;
            for (RectBounds wall : walls) {
                if (wall.intersectsCircle(corrected, radius)) {
                    corrected = depenetrate(corrected, radius, wall);
                    moved = true;
                }
            }
            if (!moved) {
                break;
            }
        }
        return corrected;
    }
}
