package com.tankarena.model;

import com.tankarena.config.Team;
import com.tankarena.math.Vector2D;

import java.util.Objects;

/**
 * 坦克实体类的 M0 阶段占位契约定义。
 * 用于在公共契约阶段保证 {@code TankController} 等接口签名可编译；
 * 将在 M1 阶段重构为继承 {@code GameEntity} 的完整战斗坦克实体。
 */
public class Tank {

    /** 坦克唯一编号。 */
    private final String id;

    /** 坦克所属阵营。 */
    private final Team team;

    /** 坦克当前中心坐标。 */
    private Vector2D position;

    /** 炮塔当前朝向角度（弧度）。 */
    private double turretAngle;

    /** 坦克当前是否处于存活状态。 */
    private boolean active;

    /**
     * 创建一个用于契约联调的坦克占位实例。
     *
     * @param id 坦克唯一编号，不能为空
     * @param team 所属阵营，不能为空
     * @param position 初始坐标，不能为空
     * @throws NullPointerException 如果任一参数为 {@code null}
     */
    public Tank(String id, Team team, Vector2D position) {
        this.id = Objects.requireNonNull(id, "坦克编号不能为空");
        this.team = Objects.requireNonNull(team, "坦克阵营不能为空");
        this.position = Objects.requireNonNull(position, "坦克初始坐标不能为空");
        this.turretAngle = 0.0;
        this.active = true;
    }

    /**
     * 获取坦克唯一编号。
     *
     * @return 坦克编号
     */
    public String getId() {
        return id;
    }

    /**
     * 获取坦克所属阵营。
     *
     * @return 所属阵营
     */
    public Team getTeam() {
        return team;
    }

    /**
     * 获取坦克当前中心坐标。
     *
     * @return 当前中心坐标
     */
    public Vector2D getPosition() {
        return position;
    }

    /**
     * 更新坦克当前中心坐标。
     *
     * @param position 新的中心坐标，不能为空
     * @throws NullPointerException 如果新坐标为 {@code null}
     */
    public void setPosition(Vector2D position) {
        this.position = Objects.requireNonNull(position, "坦克坐标不能为空");
    }

    /**
     * 获取炮塔当前朝向角度（弧度）。
     *
     * @return 炮塔朝向弧度
     */
    public double getTurretAngle() {
        return turretAngle;
    }

    /**
     * 设置炮塔朝向角度（弧度）。
     *
     * @param turretAngle 新的炮塔朝向弧度，必须为有限数值
     * @throws IllegalArgumentException 如果朝向角度为 {@code NaN} 或无穷大
     */
    public void setTurretAngle(double turretAngle) {
        if (!Double.isFinite(turretAngle)) {
            throw new IllegalArgumentException("炮塔朝向角度必须为有限数值");
        }
        this.turretAngle = turretAngle;
    }

    /**
     * 判断坦克当前是否存活。
     *
     * @return 存活返回 {@code true}，否则返回 {@code false}
     */
    public boolean isActive() {
        return active;
    }

    /**
     * 将坦克标记为已销毁。
     */
    public void destroy() {
        this.active = false;
    }
}
