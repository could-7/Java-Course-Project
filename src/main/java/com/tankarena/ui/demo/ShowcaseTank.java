package com.tankarena.ui.demo;

import com.tankarena.config.AiDifficulty;
import com.tankarena.config.GameConfig;
import com.tankarena.config.Team;
import com.tankarena.math.Vector2D;
import com.tankarena.ui.render.TankVisualState;
import com.tankarena.ui.vfx.SpringValue;

/** 保存演示坦克的可变动画状态，并将它转换为渲染快照。 */
final class ShowcaseTank {
    private static final double HIT_FLASH_SECONDS = 2 * GameConfig.FIXED_TIME_STEP;

    final String id;
    final Team team;
    Vector2D position;
    double turretAngle;
    int health;
    int shield;
    int wins;
    int tripleShotAmmo;
    boolean speedBoost;
    AiDifficulty difficulty;

    private final SpringValue recoil = new SpringValue(810, 34);
    private double hullAngle;
    private double treadPhase;
    private double hitFlash;

    /**
     * 创建具有指定阵营的演示坦克。
     * @param id 坦克编号
     * @param team 坦克阵营
     */
    ShowcaseTank(String id, Team team) {
        this.id = id;
        this.team = team;
    }

    /**
     * 将坦克放回出场位置并恢复默认状态。
     * @param start 出场位置
     * @param heading 初始朝向，单位为弧度
     * @param health 初始生命值
     */
    void reset(Vector2D start, double heading, int health) {
        position = start;
        hullAngle = heading;
        turretAngle = heading;
        this.health = health;
        shield = 0;
        tripleShotAmmo = 0;
        speedBoost = false;
        recoil.snapTo(0);
        treadPhase = 0;
        hitFlash = 0;
    }

    /**
     * 推进护甲闪白和炮管回弹。
     * @param dt 经过的秒数
     */
    void update(double dt) {
        hitFlash = Math.max(0, hitFlash - dt);
        recoil.update(dt);
    }

    /**
     * 让坦克沿演出路线移动，并向目标平滑追踪。
     * @param next 巡逻坐标
     * @param target 目标坐标
     * @param dt 经过的秒数
     */
    void patrol(Vector2D next, Vector2D target, double dt) {
        Vector2D movement = next.subtract(position);
        double distance = Math.hypot(movement.getX(), movement.getY());
        if (distance > 0.0001) {
            hullAngle = turnToward(hullAngle, movement.angle(), 3.1 * dt);
            treadPhase += distance;
        }
        position = next;
        turretAngle = turnToward(turretAngle, target.subtract(position).angle(), 4 * dt);
    }

    /**
     * 求炮口位置并施加一次后坐冲量。
     * @return 开火瞬间的炮口坐标
     */
    Vector2D fire() {
        Vector2D muzzle = position.add(Vector2D.of(29 - recoilOffset(), 0).rotate(turretAngle));
        recoil.impulse(208);
        return muzzle;
    }

    /** 将坦克标记为短时受击闪白。 */
    void flash() {
        hitFlash = HIT_FLASH_SECONDS;
    }

    /**
     * 获取带有当前动画参数的坦克快照。
     * @return 本帧坦克状态
     */
    TankVisualState snapshot() {
        return new TankVisualState(id, team, position, hullAngle, turretAngle, health,
                GameConfig.TANK_DEFAULT_HEALTH, shield, speedBoost, tripleShotAmmo, recoilOffset(),
                hitFlash / HIT_FLASH_SECONDS, treadPhase, difficulty, health > 0);
    }

    /**
     * 获取限制在炮管行程内的后退量。
     * @return 炮管后退像素数
     */
    private double recoilOffset() {
        return Math.min(6, Math.max(0, recoil.getValue()));
    }

    /**
     * 沿最短圆周方向旋转，跨越正负圆周边界时也保持连续。
     * @param current 当前角度
     * @param target 目标角度
     * @param limit 本步最大旋转角度
     * @return 调整后的角度
     */
    private double turnToward(double current, double target, double limit) {
        double difference = Math.IEEEremainder(target - current, 2 * Math.PI);
        return current + Math.max(-limit, Math.min(limit, difference));
    }
}
