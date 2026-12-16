package com.tankarena.ui.demo;

import com.tankarena.config.AiDifficulty;
import com.tankarena.config.GameConfig;
import com.tankarena.config.GameMode;
import com.tankarena.config.PowerUpType;
import com.tankarena.config.Team;
import com.tankarena.event.GameEvent;
import com.tankarena.event.GameEventBus;
import com.tankarena.math.RectBounds;
import com.tankarena.math.Vector2D;
import com.tankarena.ui.render.ArenaRenderSnapshot;
import com.tankarena.ui.render.BulletVisualState;
import com.tankarena.ui.render.HudVisualState;
import com.tankarena.ui.render.PowerUpVisualState;
import com.tankarena.ui.vfx.VisualEffectManager;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** 使用固定步长演出巡逻、反弹和连击，并为窗口与导出提供同一场景。 */
final class ShowcaseTimeline {
    private static final int CYCLE_FRAMES = 8 * GameConfig.TARGET_FPS;
    private static final Vector2D BLUE_START = Vector2D.of(217, 224);
    private static final Vector2D RED_START = Vector2D.of(742, 365);
    private static final PowerUpType[] POWER_TYPES = PowerUpType.values();
    private static final AiDifficulty[] DIFFICULTIES = AiDifficulty.values();
    private static final List<Vector2D> POWER_POSITIONS = List.of(
            Vector2D.of(480, 166), Vector2D.of(368, 391), Vector2D.of(577, 445));
    private static final List<RectBounds> WALLS = createWalls();

    private final VisualEffectManager effects = new VisualEffectManager();
    private final GameEventBus eventBus = new GameEventBus();
    private final ShowcaseTank blue = new ShowcaseTank("blue-demo", Team.BLUE);
    private final ShowcaseTank red = new ShowcaseTank("red-demo", Team.RED);
    private final List<ShowcaseBullet> bullets = new ArrayList<>();
    private int frame;
    private int bulletSequence;
    private int pickupIndex;
    private int redRespawnFrame;
    private double animationTime;
    private boolean paused;
    private String status;

    /** 订阅领域事件并执行开场镜头。 */
    ShowcaseTimeline() {
        eventBus.subscribe(effects);
        reset();
    }

    /** 清除上次演出的状态，重新进入开场。 */
    void reset() {
        effects.clear();
        bullets.clear();
        frame = 0;
        bulletSequence = 0;
        pickupIndex = 0;
        redRespawnFrame = Integer.MAX_VALUE;
        animationTime = 0;
        paused = false;
        blue.wins = 0;
        red.wins = 0;
        blue.reset(BLUE_START, -0.50, GameConfig.TANK_DEFAULT_HEALTH);
        red.reset(RED_START, Math.PI, 2);
        blue.shield = 1;
        blue.tripleShotAmmo = GameConfig.TRIPLE_SHOT_AMMO_COUNT;
        red.difficulty = AiDifficulty.NORMAL;
        fire(blue, false);

        // 两发蓝弹已在右侧通道飞行，依次命中红方；红弹的旧折点位于下侧围墙。
        addBullet(Team.BLUE, Vector2D.of(684, 361), 0,
                List.of(Vector2D.of(533, 361), Vector2D.of(608, 361)));
        addBullet(Team.BLUE, Vector2D.of(636, 370), 0,
                List.of(Vector2D.of(510, 370), Vector2D.of(572, 370)));
        addBullet(Team.RED, Vector2D.of(604, 536), -Math.atan2(43, 62),
                List.of(Vector2D.of(494, 546), Vector2D.of(542, 579), Vector2D.of(573, 557.5)));
        status = "开场 · 炮口闪光";
    }

    /** 推进一个固定更新步，暂停时仍播放手动触发的动画。 */
    void step() {
        double dt = GameConfig.FIXED_TIME_STEP;
        animationTime += dt;
        effects.update(dt);
        blue.update(dt);
        red.update(dt);
        if (!paused) {
            frame++;
            if (frame >= CYCLE_FRAMES) {
                reset();
                return;
            }
            updateChoreography(dt);
        }
        Iterator<ShowcaseBullet> iterator = bullets.iterator();
        while (iterator.hasNext()) {
            ShowcaseBullet bullet = iterator.next();
            if (!bullet.update(dt, WALLS, eventBus) || hitTarget(bullet)) {
                iterator.remove();
            }
        }
    }

    /**
     * 触发一项演示动作。
     * @param action 按键对应的演示动作编号
     */
    void trigger(int action) {
        switch (action) {
            case 1 -> {
                fire(blue, true);
                status = "蓝方 · 开火";
            }
            case 2 -> {
                addBullet(Team.RED, Vector2D.of(685.001, 161), -0.24,
                        List.of(Vector2D.of(761, 182), Vector2D.of(685, 161)));
                eventBus.publish(GameEvent.bulletBounced(Vector2D.of(680, 161), Team.RED,
                        "showcase-" + bulletSequence));
                status = "墙面 · 反弹";
            }
            case 3 -> {
                if (red.health == 0) {
                    red.health = GameConfig.TANK_DEFAULT_HEALTH;
                }
                red.health = Math.max(1, red.health - 1);
                flashHit(blue.id);
            }
            case 4 -> destroyRed(blue.id);
            case 5 -> pickUp();
            default -> {
            }
        }
    }

    /** 切换自动巡逻、时间轴和定时事件的暂停状态。 */
    void togglePause() {
        paused = !paused;
    }

    /**
     * 返回当前已订阅事件的特效管理器。
     * @return 特效和相机抖动的当前状态
     */
    VisualEffectManager effects() {
        return effects;
    }

    /**
     * 收集当前可见实体及战况栏数据。
     * @return 不可变场景快照
     */
    ArenaRenderSnapshot snapshot() {
        List<BulletVisualState> bulletStates = new ArrayList<>();
        for (ShowcaseBullet bullet : bullets) {
            bulletStates.add(bullet.snapshot());
        }
        List<PowerUpVisualState> powerUps = new ArrayList<>();
        for (int index = 0; index < POWER_TYPES.length; index++) {
            powerUps.add(new PowerUpVisualState("pickup-" + index, POWER_TYPES[index],
                    POWER_POSITIONS.get(index), animationTime * 3.25 + index * 2));
        }
        HudVisualState hud = new HudVisualState(GameMode.PVE_ONE_VS_ONE.getDisplayName(), "第 1 回合",
                blue.health, GameConfig.TANK_DEFAULT_HEALTH, blue.shield, blue.wins,
                red.health, GameConfig.TANK_DEFAULT_HEALTH, red.shield, red.wins,
                frame * GameConfig.FIXED_TIME_STEP, status, paused);
        return new ArenaRenderSnapshot(WALLS, List.of(blue.snapshot(), red.snapshot()),
                bulletStates, powerUps, hud, animationTime);
    }

    /**
     * 推进坦克巡逻并在指定节拍安排开火和道具事件。
     * @param dt 固定时间步长
     */
    private void updateChoreography(double dt) {
        double time = frame * dt;
        Vector2D blueNext = BLUE_START.add(Vector2D.of(44 * (1 - Math.cos(0.8 * time)),
                61 * (1 - Math.cos(0.72 * time))));
        Vector2D redNext = RED_START.subtract(Vector2D.of(44 * (1 - Math.cos(0.84 * time)),
                60 * (1 - Math.cos(0.76 * time))));
        blue.patrol(blueNext, redNext, dt);
        red.patrol(redNext, blueNext, dt);
        if (frame >= redRespawnFrame) {
            red.health = GameConfig.TANK_DEFAULT_HEALTH;
            redRespawnFrame = Integer.MAX_VALUE;
            status = "红方 · 重新部署";
        }
        red.difficulty = DIFFICULTIES[(1 + frame / (2 * GameConfig.TARGET_FPS)) % DIFFICULTIES.length];

        if (frame == 45) {
            for (int index = 0; index < POWER_TYPES.length; index++) {
                eventBus.publish(GameEvent.powerUpSpawned(POWER_POSITIONS.get(index), POWER_TYPES[index]));
            }
            status = "战术道具 · 已刷新";
        }
        if (frame >= 110 && frame % 57 == 53) {
            trigger(1);
        }
        if (red.health > 0 && frame >= 120 && frame % 69 == 56) {
            fire(red, false);
        }
        if (frame == 150 || frame == 248 || frame == 356) {
            pickUp();
        }
    }

    /**
     * 发布开火事件并按炮口方向创建炮弹。
     * @param tank 开火坦克
     * @param allowSpread 是否允许消耗散射弹药
     */
    private void fire(ShowcaseTank tank, boolean allowSpread) {
        Vector2D muzzle = tank.fire();
        eventBus.publish(GameEvent.bulletFired(muzzle, tank.team, tank.id));
        addBullet(tank.team, muzzle, tank.turretAngle, List.of());
        if (allowSpread && tank.tripleShotAmmo > 0) {
            double spread = GameConfig.TRIPLE_SHOT_SPREAD_RADIANS;
            addBullet(tank.team, muzzle, tank.turretAngle - spread, List.of());
            addBullet(tank.team, muzzle, tank.turretAngle + spread, List.of());
            tank.tripleShotAmmo--;
        }
    }

    /**
     * 按当前角度将新炮弹加入演示。
     * @param team 炮弹阵营
     * @param origin 弹头位置
     * @param angle 速度方向，单位为弧度
     * @param trail 已经过的轨迹
     */
    private void addBullet(Team team, Vector2D origin, double angle, List<Vector2D> trail) {
        Vector2D velocity = Vector2D.of(GameConfig.BULLET_SPEED, 0).rotate(angle);
        bullets.add(new ShowcaseBullet("showcase-" + (++bulletSequence), team, origin, velocity, trail));
    }

    /**
     * 检查弹头与敌方坦克的圆形接触并更新生命值。
     * @param bullet 本步已移动的炮弹
     * @return 炮弹是否接触敌方坦克
     */
    private boolean hitTarget(ShowcaseBullet bullet) {
        ShowcaseTank target = bullet.team == Team.BLUE ? red : blue;
        if (target.health <= 0) {
            return false;
        }
        Vector2D delta = bullet.position.subtract(target.position);
        double radius = GameConfig.TANK_RADIUS + GameConfig.BULLET_RADIUS;
        if (Math.hypot(delta.getX(), delta.getY()) > radius) {
            return false;
        }
        if (target.shield > 0) {
            target.shield--;
        } else if (target == red && target.health == 1) {
            destroyRed(bullet.id);
            return true;
        } else {
            target.health = Math.max(1, target.health - 1);
        }
        if (target == red) {
            flashHit(bullet.id);
        } else {
            blue.flash();
            eventBus.publish(GameEvent.tankHit(blue.position, blue.team, bullet.id, blue.id));
            status = "蓝方 · 受击";
        }
        return true;
    }

    /**
     * 播放红方坦克的受击白闪。
     * @param sourceId 攻击来源编号
     */
    private void flashHit(String sourceId) {
        red.flash();
        eventBus.publish(GameEvent.tankHit(red.position, red.team, sourceId, red.id));
        status = "红方 · 受击";
    }

    /**
     * 发布红方击毁事件并安排重返战场。
     * @param sourceId 攻击来源编号
     */
    private void destroyRed(String sourceId) {
        if (red.health > 0) {
            blue.wins = Math.min(GameConfig.ROUNDS_TO_WIN, blue.wins + 1);
        }
        red.health = 0;
        redRespawnFrame = frame + 77;
        eventBus.publish(GameEvent.tankDestroyed(red.position, red.team, sourceId, red.id));
        status = "红方 · 击毁";
    }

    /** 循环演示三种拾取事件并更新蓝方的战术状态。 */
    private void pickUp() {
        PowerUpType type = POWER_TYPES[pickupIndex];
        Vector2D position = POWER_POSITIONS.get(pickupIndex);
        pickupIndex = (pickupIndex + 1) % POWER_TYPES.length;
        switch (type) {
            case SHIELD -> blue.shield = 2;
            case SPEED_BOOST -> blue.speedBoost = true;
            case TRIPLE_SHOT -> blue.tripleShotAmmo = GameConfig.TRIPLE_SHOT_AMMO_COUNT;
        }
        eventBus.publish(GameEvent.powerUpPicked(position, blue.team, blue.id, type));
        status = "蓝方 · 拾取" + type.getDisplayName();
    }

    /**
     * 创建沿网格排列的对称边界与内墙。
     * @return 不可变墙体列表
     */
    private static List<RectBounds> createWalls() {
        List<RectBounds> walls = new ArrayList<>();
        int tile = GameConfig.TILE_SIZE;
        int perimeter = 16;
        for (int column = 0; column < GameConfig.GRID_COLUMNS; column++) {
            walls.add(new RectBounds(column * tile, 0, tile, perimeter));
            walls.add(new RectBounds(column * tile, GameConfig.ARENA_HEIGHT - perimeter, tile, perimeter));
        }
        for (int row = 0; row < GameConfig.GRID_ROWS; row++) {
            int top = Math.max(row * tile, perimeter);
            int bottom = Math.min((row + 1) * tile, GameConfig.ARENA_HEIGHT - perimeter);
            walls.add(new RectBounds(0, top, perimeter, bottom - top));
            walls.add(new RectBounds(GameConfig.ARENA_WIDTH - perimeter, top, perimeter, bottom - top));
        }
        for (int column : new int[]{7, 16}) {
            for (int row : new int[]{3, 4, 10, 11}) {
                walls.add(new RectBounds(column * tile, row * tile, tile, tile));
            }
        }
        for (int row : new int[]{2, 7, 12}) {
            for (int column : new int[]{11, 12}) {
                walls.add(new RectBounds(column * tile, row * tile, tile, tile));
            }
        }
        return List.copyOf(walls);
    }
}
