package com.tankarena.ui.render;

import com.tankarena.config.Team;
import com.tankarena.math.Vector2D;
import java.util.List;

/**
 * 炮弹头及其历史跳弹轨迹快照。
 * @param id 炮弹编号
 * @param team 阵营
 * @param position 弹头当前位置
 * @param velocity 当前速度向量
 * @param trailPoints 从最旧到最新排列的历史路径点
 * @param remainingBounces 剩余反弹次数
 */
public record BulletVisualState(
        String id,
        Team team,
        Vector2D position,
        Vector2D velocity,
        List<Vector2D> trailPoints,
        int remainingBounces
) {
    /**
     * 创建快照并保存列表的不可变副本。
     * @param id 炮弹编号
     * @param team 阵营
     * @param position 弹头当前位置
     * @param velocity 当前速度向量
     * @param trailPoints 从最旧到最新排列的历史路径点
     * @param remainingBounces 剩余反弹次数
     * @throws NullPointerException 列表或列表元素为 null
     */
    public BulletVisualState {
        trailPoints = List.copyOf(trailPoints);
    }
}
