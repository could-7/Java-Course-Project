package com.tankarena.ai;

import com.tankarena.config.Direction;
import com.tankarena.config.GameConfig;
import com.tankarena.engine.GameWorld;
import com.tankarena.map.ArenaMap;
import com.tankarena.math.RectBounds;
import com.tankarena.math.Vector2D;
import com.tankarena.model.Tank;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * 人机 AI 战术几何与射线辅助工具类。
 * 集中封装最近敌方检索、直线视野（LOS）判定、八方向绕障寻路以及一次反弹跳弹角度预判，
 * 供简单、普通与困难三档策略复用。
 */
final class AiTactics {

    /** 按顺时针排列的 8 个非静止移动方向，便于按角度偏转绕障。 */
    private static final Direction[] CLOCKWISE_DIRECTIONS = {
            Direction.RIGHT,
            Direction.DOWN_RIGHT,
            Direction.DOWN,
            Direction.DOWN_LEFT,
            Direction.LEFT,
            Direction.UP_LEFT,
            Direction.UP,
            Direction.UP_RIGHT
    };

    /** 绕障时尝试的角度偏转步数顺序（0°、±45°、±90°、±135°、180°）。 */
    private static final int[] DEFLECTION_OFFSETS = {0, 1, -1, 2, -2, 3, -3, 4};

    /** 直线视野射线采样的步进距离（像素）。 */
    private static final double LOS_STEP_PIXELS = 8.0;

    /** 跳弹试探射线步进距离（像素）。 */
    private static final double RICOCHET_STEP_PIXELS = 6.0;

    /** 跳弹试探射线的最大飞行距离（像素）。 */
    private static final double RICOCHET_MAX_DISTANCE = 920.0;

    /** 跳弹试探候选角度数量（每 4 度扫描一束射线，兼顾 500px 级跳弹命中精度与帧耗时）。 */
    private static final int RICOCHET_ANGLE_SAMPLES = 90;

    /**
     * 私有构造方法，禁止外部实例化工具类。
     */
    private AiTactics() {
    }

    /**
     * 在战场中查找距离当前坦克最近的存活敌方坦克。
     *
     * @param self 当前 AI 控制的坦克
     * @param world 当前战场世界
     * @return 最近的存活敌方坦克，不存在时返回 {@link Optional#empty()}
     */
    static Optional<Tank> findNearestEnemy(Tank self, GameWorld world) {
        Objects.requireNonNull(self, "自身坦克不能为空");
        Objects.requireNonNull(world, "战场世界不能为空");

        Tank nearest = null;
        double bestDistanceSquared = Double.POSITIVE_INFINITY;
        Vector2D selfPos = self.getPosition();

        for (Tank candidate : world.getTanks()) {
            if (candidate == null || !candidate.isActive() || candidate.getTeam() == self.getTeam()) {
                continue;
            }
            double dx = candidate.getPosition().getX() - selfPos.getX();
            double dy = candidate.getPosition().getY() - selfPos.getY();
            double distSq = dx * dx + dy * dy;
            if (distSq < bestDistanceSquared) {
                bestDistanceSquared = distSq;
                nearest = candidate;
            }
        }
        return Optional.ofNullable(nearest);
    }

    /**
     * 判断从起点到终点之间是否存在无墙体阻挡的清晰直线视野。
     *
     * @param map 当前战术地图
     * @param from 起点逻辑坐标
     * @param to 终点逻辑坐标
     * @return 连线上无墙体遮挡返回 {@code true}，否则返回 {@code false}
     */
    static boolean hasClearLineOfSight(ArenaMap map, Vector2D from, Vector2D to) {
        Objects.requireNonNull(map, "战术地图不能为空");
        Vector2D delta = to.subtract(from);
        double distance = delta.length();
        if (distance <= LOS_STEP_PIXELS) {
            return true;
        }

        Vector2D step = delta.normalize().scale(LOS_STEP_PIXELS);
        int steps = (int) (distance / LOS_STEP_PIXELS);
        Vector2D probe = from;
        for (int i = 1; i < steps; i++) {
            probe = probe.add(step);
            if (map.isWallAtPosition(probe)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 计算从起点指向目标的最接近八方向枚举。
     *
     * @param from 起点坐标
     * @param to 目标坐标
     * @return 最接近的八方向枚举，重合时返回 {@link Direction#NONE}
     */
    static Direction directionToward(Vector2D from, Vector2D to) {
        Vector2D delta = to.subtract(from);
        if (delta.isZero()) {
            return Direction.NONE;
        }
        return directionFromAngle(delta.angle());
    }

    /**
     * 将任意弧度角量化到最接近的 8 方向枚举。
     *
     * @param angleRadians 方向角（弧度）
     * @return 最接近的八方向枚举
     */
    static Direction directionFromAngle(double angleRadians) {
        double normalized = angleRadians;
        while (normalized < 0.0) {
            normalized += Math.PI * 2.0;
        }
        int octant = (int) Math.round(normalized / (Math.PI / 4.0)) % CLOCKWISE_DIRECTIONS.length;
        return CLOCKWISE_DIRECTIONS[octant];
    }

    /**
     * 判断坦克沿给定方向探测一段距离时是否会撞墙。
     *
     * @param map 当前战术地图
     * @param from 坦克当前中心坐标
     * @param direction 待检测移动方向
     * @param probeDistance 前向探测距离（像素）
     * @return 前方被墙体阻挡返回 {@code true}
     */
    static boolean isDirectionBlocked(ArenaMap map, Vector2D from, Direction direction, double probeDistance) {
        if (!direction.isMoving()) {
            return false;
        }
        Vector2D unit = Vector2D.of(direction.getUnitX(), direction.getUnitY());
        Vector2D futureCenter = from.add(unit.scale(probeDistance));
        double checkRadius = GameConfig.TANK_RADIUS + 2.0;

        for (RectBounds wall : map.getWallBounds()) {
            if (wall.intersectsCircle(futureCenter, checkRadius)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 选择朝向目标且前方无墙体阻挡的最佳八方向（遇到掩体时按 45° 递增偏转绕障）。
     *
     * @param map 当前战术地图
     * @param from 自身坐标
     * @param target 目标坐标
     * @param probeDistance 前向探测距离（像素）
     * @return 可通行的八方向枚举，四周均被堵死时返回 {@link Direction#NONE}
     */
    static Direction chooseNavigableDirection(ArenaMap map, Vector2D from, Vector2D target, double probeDistance) {
        Direction ideal = directionToward(from, target);
        if (!ideal.isMoving()) {
            return Direction.NONE;
        }
        int baseIndex = indexOfDirection(ideal);
        for (int offset : DEFLECTION_OFFSETS) {
            int candidateIndex = Math.floorMod(baseIndex + offset, CLOCKWISE_DIRECTIONS.length);
            Direction candidate = CLOCKWISE_DIRECTIONS[candidateIndex];
            if (!isDirectionBlocked(map, from, candidate, probeDistance)) {
                return candidate;
            }
        }
        return Direction.NONE;
    }

    /**
     * 计算两个角度之间的最小绝对夹角（范围 0 到 π）。
     *
     * @param angleA 角度 A（弧度）
     * @param angleB 角度 B（弧度）
     * @return 最小夹角绝对值（弧度）
     */
    static double smallestAngleDifference(double angleA, double angleB) {
        double diff = (angleA - angleB) % (Math.PI * 2.0);
        if (diff > Math.PI) {
            diff -= Math.PI * 2.0;
        } else if (diff < -Math.PI) {
            diff += Math.PI * 2.0;
        }
        return Math.abs(diff);
    }

    /**
     * 困难 AI 专用：试探发射射线并模拟至多 1 次墙面镜像反弹，寻找能够命中掩体后目标的跳弹射击角。
     *
     * @param map 当前战术地图
     * @param origin 发射起点坐标
     * @param target 敌方目标坐标
     * @return 若存在有效的一次反弹路径，返回对应发射角（弧度）；否则返回 {@link OptionalDouble#empty()}
     */
    static OptionalDouble findOneBounceAimAngle(ArenaMap map, Vector2D origin, Vector2D target) {
        Objects.requireNonNull(map, "战术地图不能为空");
        List<RectBounds> walls = map.getWallBounds();
        double hitRadiusSquared = Math.pow(GameConfig.TANK_RADIUS * 1.4, 2);

        for (int sample = 0; sample < RICOCHET_ANGLE_SAMPLES; sample++) {
            double candidateAngle = (Math.PI * 2.0 * sample) / RICOCHET_ANGLE_SAMPLES;
            if (simulatesOneBounceHit(walls, origin, target, candidateAngle, hitRadiusSquared)) {
                return OptionalDouble.of(candidateAngle);
            }
        }
        return OptionalDouble.empty();
    }

    /**
     * 模拟单束射线沿指定角度推进并在首次撞墙后按法线镜像反射，检测反射段是否命中目标。
     *
     * @param walls 地图墙体 AABB 列表
     * @param origin 射线起点
     * @param target 目标坐标
     * @param angleRadians 初始发射角（弧度）
     * @param hitRadiusSquared 判定命中的距离平方阈值
     * @return 经过一次有效墙面反弹后命中目标返回 {@code true}
     */
    private static boolean simulatesOneBounceHit(
            List<RectBounds> walls,
            Vector2D origin,
            Vector2D target,
            double angleRadians,
            double hitRadiusSquared
    ) {
        double vx = Math.cos(angleRadians);
        double vy = Math.sin(angleRadians);
        double x = origin.getX();
        double y = origin.getY();
        boolean hasBounced = false;
        double traveled = 0.0;

        while (traveled < RICOCHET_MAX_DISTANCE) {
            double nextX = x + vx * RICOCHET_STEP_PIXELS;
            double nextY = y + vy * RICOCHET_STEP_PIXELS;
            traveled += RICOCHET_STEP_PIXELS;

            Vector2D nextPoint = Vector2D.of(nextX, nextY);
            RectBounds hitWall = findHitWall(walls, nextPoint);
            if (hitWall != null) {
                if (hasBounced) {
                    // 仅预测 1 次反弹路径，第二次撞墙立即终止本束试探。
                    return false;
                }
                // 根据撞击点到矩形最近点的水平/垂直穿透差判断墙面法线，执行镜像反射。
                Vector2D closest = hitWall.closestPointTo(Vector2D.of(x, y));
                double dx = Math.abs(x - closest.getX());
                double dy = Math.abs(y - closest.getY());
                if (dx >= dy) {
                    vx = -vx;
                } else {
                    vy = -vy;
                }
                hasBounced = true;
                continue;
            }

            x = nextX;
            y = nextY;

            // 仅在完成一次墙面反弹后检查是否命中目标，确保本方法专用于跳弹拐角射击。
            if (hasBounced) {
                double toTargetX = x - target.getX();
                double toTargetY = y - target.getY();
                if (toTargetX * toTargetX + toTargetY * toTargetY <= hitRadiusSquared) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 检查给定坐标点是否与任一墙体相交（按炮弹碰撞半径判定）。
     *
     * @param walls 墙体边界列表
     * @param point 待检测坐标
     * @return 首个碰撞墙体，无碰撞时返回 {@code null}
     */
    private static RectBounds findHitWall(List<RectBounds> walls, Vector2D point) {
        for (RectBounds wall : walls) {
            if (wall.intersectsCircle(point, GameConfig.BULLET_RADIUS)) {
                return wall;
            }
        }
        return null;
    }

    /**
     * 获取非静止八方向在顺时针数组中的索引位置。
     *
     * @param direction 目标方向
     * @return 数组索引，未找到时返回 0
     */
    private static int indexOfDirection(Direction direction) {
        for (int i = 0; i < CLOCKWISE_DIRECTIONS.length; i++) {
            if (CLOCKWISE_DIRECTIONS[i] == direction) {
                return i;
            }
        }
        return 0;
    }

    /**
     * 返回包含全部 8 个非静止方向的数组副本，供简单 AI 随机游走选向使用。
     *
     * @return 八方向数组
     */
    static Direction[] allMovingDirections() {
        return CLOCKWISE_DIRECTIONS.clone();
    }
}
