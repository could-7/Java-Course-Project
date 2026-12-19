package com.tankarena.ui.render;

import com.tankarena.math.RectBounds;
import java.util.List;

/**
 * 单帧战场内容的不可变快照。
 * @param walls 墙体边界列表
 * @param tanks 坦克列表
 * @param bullets 炮弹列表
 * @param powerUps 道具列表
 * @param hud 战况栏信息
 * @param animationTimeSeconds 动画时间，单位为秒
 */
public record ArenaRenderSnapshot(
        List<RectBounds> walls,
        List<TankVisualState> tanks,
        List<BulletVisualState> bullets,
        List<PowerUpVisualState> powerUps,
        HudVisualState hud,
        double animationTimeSeconds
) {
    /**
     * 创建快照并保存列表的不可变副本。
     * @param walls 墙体边界列表
     * @param tanks 坦克列表
     * @param bullets 炮弹列表
     * @param powerUps 道具列表
     * @param hud 战况栏信息
     * @param animationTimeSeconds 动画时间，单位为秒
     * @throws NullPointerException 列表或列表元素为 null
     */
    public ArenaRenderSnapshot {
        walls = List.copyOf(walls);
        tanks = List.copyOf(tanks);
        bullets = List.copyOf(bullets);
        powerUps = List.copyOf(powerUps);
    }
}
