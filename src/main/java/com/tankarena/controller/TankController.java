package com.tankarena.controller;

import com.tankarena.engine.GameWorld;
import com.tankarena.model.Tank;

/**
 * 坦克控制器策略接口。
 * 统一抽象真人玩家键盘操作（{@link PlayerController}）与人机 AI 决策（{@code AiController}），
 * 使同一套 {@link Tank} 实体能够无缝支持单人人机、1v多 人机与双人同屏对战。
 */
@FunctionalInterface
public interface TankController {

    /**
     * 根据当前坦克自身状态、战场世界信息及帧时间步长，计算本帧的控制指令。
     *
     * @param self 当前被控制的坦克，不能为空
     * @param world 当前战场世界容器，不能为空
     * @param deltaSeconds 本帧固定时间步长（秒），应为非负数
     * @return 本帧生成的操控指令，不应返回 {@code null}
     */
    ControlCommand decide(Tank self, GameWorld world, double deltaSeconds);
}
