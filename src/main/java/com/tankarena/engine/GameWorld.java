package com.tankarena.engine;

import com.tankarena.event.GameEventBus;
import com.tankarena.model.Tank;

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
}
