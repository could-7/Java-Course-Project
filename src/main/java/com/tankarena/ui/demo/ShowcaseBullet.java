package com.tankarena.ui.demo;

import com.tankarena.config.GameConfig;
import com.tankarena.config.Team;
import com.tankarena.event.GameEvent;
import com.tankarena.event.GameEventBus;
import com.tankarena.math.RectBounds;
import com.tankarena.math.Vector2D;
import com.tankarena.ui.render.BulletVisualState;

import java.util.ArrayList;
import java.util.List;

/** 用小步长演示圆形炮弹的墙面反射，并保存精确的折线路径节点。 */
final class ShowcaseBullet {
    private static final double MAX_SUBSTEP_DISTANCE = 0.9;
    private static final double CONTACT_GAP = 0.001;

    final String id;
    final Team team;
    Vector2D position;

    private final List<Vector2D> trail;
    private Vector2D velocity;
    private double age;
    private int remainingBounces = GameConfig.BULLET_MAX_BOUNCES;

    /**
     * 创建具有初始轨迹的演示炮弹。
     * @param id 炮弹编号
     * @param team 炮弹阵营
     * @param position 初始位置
     * @param velocity 初始速度，单位为像素每秒
     * @param history 已经过的轨迹点
     */
    ShowcaseBullet(String id, Team team, Vector2D position, Vector2D velocity, List<Vector2D> history) {
        this.id = id;
        this.team = team;
        this.position = position;
        this.velocity = velocity;
        trail = new ArrayList<>(history);
    }

    /**
     * 推进炮弹并将墙面碰撞发布到事件总线。
     * @param dt 经过的秒数
     * @param walls 战场墙体
     * @param eventBus 接收反弹事件的总线
     * @return 炮弹是否仍存活
     */
    boolean update(double dt, List<RectBounds> walls, GameEventBus eventBus) {
        age += dt;
        if (age >= GameConfig.BULLET_MAX_LIFETIME_SECONDS) {
            return false;
        }
        recordTrail(position);
        double speed = Math.hypot(velocity.getX(), velocity.getY());
        int steps = Math.max(1, (int) Math.ceil(speed * dt / MAX_SUBSTEP_DISTANCE));
        double step = dt / steps;
        for (int index = 0; index < steps; index++) {
            position = position.add(velocity.scale(step));
            for (RectBounds wall : walls) {
                double contactX = Math.max(wall.getX(), Math.min(position.getX(), wall.getX() + wall.getWidth()));
                double contactY = Math.max(wall.getY(), Math.min(position.getY(), wall.getY() + wall.getHeight()));
                double normalX = position.getX() - contactX;
                double normalY = position.getY() - contactY;
                double distanceSquared = normalX * normalX + normalY * normalY;
                if (distanceSquared == 0 || distanceSquared >= GameConfig.BULLET_RADIUS * GameConfig.BULLET_RADIUS) {
                    continue;
                }
                Vector2D normal = Vector2D.of(normalX, normalY).scale(1 / Math.sqrt(distanceSquared));
                double incoming = velocity.getX() * normal.getX() + velocity.getY() * normal.getY();
                if (incoming >= 0) {
                    continue;
                }
                if (remainingBounces == 0) {
                    return false;
                }
                // 最近点到圆心的方向是接触法线，减去两倍法向速度得到镜面反射。
                Vector2D contact = Vector2D.of(contactX, contactY);
                position = contact.add(normal.scale(GameConfig.BULLET_RADIUS + CONTACT_GAP));
                velocity = velocity.subtract(normal.scale(2 * incoming));
                remainingBounces--;
                recordTrail(position);
                eventBus.publish(GameEvent.bulletBounced(contact, team, id));
                break;
            }
        }
        return true;
    }

    /**
     * 生成当前炮弹和历史轨迹的不可变快照。
     * @return 本帧炮弹状态
     */
    BulletVisualState snapshot() {
        return new BulletVisualState(id, team, position, velocity, trail, remainingBounces);
    }

    /**
     * 保留最近的轨迹采样和反弹折点。
     * @param point 需要保存的轨迹点
     */
    private void recordTrail(Vector2D point) {
        trail.add(point);
        if (trail.size() > GameConfig.BULLET_MAX_TRAIL_POINTS) {
            trail.remove(0);
        }
    }
}
