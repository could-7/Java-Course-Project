package com.tankarena.engine;

import com.tankarena.event.GameEventBus;
import com.tankarena.map.ArenaMap;
import com.tankarena.math.RectBounds;
import com.tankarena.model.Bullet;
import com.tankarena.model.PowerUp;
import com.tankarena.model.Tank;
import com.tankarena.model.Wall;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 战场世界容器的 M0 阶段占位契约定义。
 * 统一承载战场实体与领域事件总线，用于保证 {@code TankController} 等接口签名在公共契约阶段可编译；
 * 将在 M1 阶段扩展墙体、炮弹、道具管理与帧更新逻辑。
 */
public class GameWorld {

    /** 战场使用的领域事件总线。 */
    private final GameEventBus eventBus;

    /** 当前战场中的坦克列表。 */
    private final List<Tank> tanks;

    // ===== 【补齐说明：M1 实体扩展】以下字段与方法由 AI 助手按 M1 需求新增，上方 M0 契约保持不变 =====

    /** 当前战场使用的战术地图，未加载地图时为 {@code null}。 */
    private ArenaMap map;

    /** 当前战场中的不可破坏墙体列表。 */
    private final List<Wall> walls;

    /** 当前战场中的炮弹列表。 */
    private final List<Bullet> bullets;

    /** 当前战场中的道具列表。 */
    private final List<PowerUp> powerUps;

    /**
     * 使用默认新建的事件总线创建空的战场世界占位实例。
     */
    public GameWorld() {
        this(new GameEventBus());
    }

    /**
     * 使用指定的事件总线创建战场世界占位实例。
     *
     * @param eventBus 领域事件总线，不能为空
     * @throws NullPointerException 如果事件总线为 {@code null}
     */
    public GameWorld(GameEventBus eventBus) {
        this.eventBus = Objects.requireNonNull(eventBus, "领域事件总线不能为空");
        this.tanks = new ArrayList<>();
        // 【补齐说明：M1 实体扩展】初始化新增的墙体、炮弹与道具容器。
        this.walls = new ArrayList<>();
        this.bullets = new ArrayList<>();
        this.powerUps = new ArrayList<>();
    }

    /**
     * 获取战场关联的领域事件总线。
     *
     * @return 领域事件总线
     */
    public GameEventBus getEventBus() {
        return eventBus;
    }

    /**
     * 向战场添加一辆坦克。
     *
     * @param tank 待添加的坦克，不能为空
     * @throws NullPointerException 如果坦克为 {@code null}
     */
    public void addTank(Tank tank) {
        Objects.requireNonNull(tank, "待添加的坦克不能为空");
        tanks.add(tank);
    }

    /**
     * 获取当前战场中所有坦克的只读视图，防止外部直接篡改内部集合。
     *
     * @return 不可修改的坦克列表视图
     */
    public List<Tank> getTanks() {
        return Collections.unmodifiableList(tanks);
    }

    /**
     * 【补齐说明：M1 实体扩展】按给定战术地图重建全部静态墙体实体，并清空旧的炮弹与道具列表。
     *
     * @param arenaMap 战术地图，不能为空
     * @throws NullPointerException 如果地图为 {@code null}
     */
    public void loadMap(ArenaMap arenaMap) {
        this.map = Objects.requireNonNull(arenaMap, "战术地图不能为空");
        walls.clear();
        List<RectBounds> mapWallBounds = arenaMap.getWallBounds();
        for (int index = 0; index < mapWallBounds.size(); index++) {
            walls.add(new Wall("wall-" + index, mapWallBounds.get(index)));
        }
        bullets.clear();
        powerUps.clear();
    }

    /**
     * 【补齐说明：M1 实体扩展】获取当前战场使用的战术地图。
     *
     * @return 战术地图，未加载时返回 {@code null}
     */
    public ArenaMap getMap() {
        return map;
    }

    /**
     * 【补齐说明：M1 实体扩展】向战场添加一堵静态墙体。
     *
     * @param wall 待添加的墙体，不能为空
     * @throws NullPointerException 如果墙体为 {@code null}
     */
    public void addWall(Wall wall) {
        Objects.requireNonNull(wall, "待添加的墙体不能为空");
        walls.add(wall);
    }

    /**
     * 【补齐说明：M1 实体扩展】获取当前战场中所有墙体的只读视图。
     *
     * @return 不可修改的墙体列表视图
     */
    public List<Wall> getWalls() {
        return Collections.unmodifiableList(walls);
    }

    /**
     * 【补齐说明：M1 实体扩展】获取当前战场全部墙体的 AABB 边界列表，供物理与渲染层只读使用。
     *
     * @return 不可修改的墙体边界列表
     */
    public List<RectBounds> getWallBounds() {
        List<RectBounds> bounds = new ArrayList<>(walls.size());
        for (Wall wall : walls) {
            bounds.add(wall.getBounds());
        }
        return Collections.unmodifiableList(bounds);
    }

    /**
     * 【补齐说明：M1 实体扩展】向战场添加一颗炮弹。
     *
     * @param bullet 待添加的炮弹，不能为空
     * @throws NullPointerException 如果炮弹为 {@code null}
     */
    public void addBullet(Bullet bullet) {
        Objects.requireNonNull(bullet, "待添加的炮弹不能为空");
        bullets.add(bullet);
    }

    /**
     * 【补齐说明：M1 实体扩展】获取当前战场中所有炮弹的只读视图。
     *
     * @return 不可修改的炮弹列表视图
     */
    public List<Bullet> getBullets() {
        return Collections.unmodifiableList(bullets);
    }

    /**
     * 【补齐说明：M1 实体扩展】向战场添加一枚道具。
     *
     * @param powerUp 待添加的道具，不能为空
     * @throws NullPointerException 如果道具为 {@code null}
     */
    public void addPowerUp(PowerUp powerUp) {
        Objects.requireNonNull(powerUp, "待添加的道具不能为空");
        powerUps.add(powerUp);
    }

    /**
     * 【补齐说明：M1 实体扩展】获取当前战场中所有道具的只读视图。
     *
     * @return 不可修改的道具列表视图
     */
    public List<PowerUp> getPowerUps() {
        return Collections.unmodifiableList(powerUps);
    }

    /**
     * 【补齐说明：M1 实体扩展】清理已销毁的炮弹与道具实体，坦克保留供回合胜负判定与战况栏读取。
     */
    public void removeInactiveEntities() {
        bullets.removeIf(bullet -> !bullet.isActive());
        powerUps.removeIf(powerUp -> !powerUp.isActive());
    }
}
