package com.tankarena.ui.render;

import com.tankarena.config.AiDifficulty;
import com.tankarena.config.Team;
import com.tankarena.math.Vector2D;

/**
 * 坦克的独立车体、炮塔与状态显示快照。
 * @param id 坦克编号
 * @param team 阵营
 * @param position 坦克中心
 * @param hullAngle 车体朝向，单位为弧度
 * @param turretAngle 炮塔朝向，单位为弧度
 * @param health 当前生命值
 * @param maxHealth 最大生命值
 * @param shieldCharges 剩余护盾次数
 * @param hasSpeedBoost 是否处于加速状态
 * @param tripleShotAmmo 剩余散射弹药
 * @param recoilOffset 炮管后退像素数，范围为 0 到 6
 * @param hitFlashProgress 受击闪白强度，范围为 0 到 1
 * @param treadPhase 履带纹理位移，单位为像素
 * @param aiDifficulty 人机难度，人类玩家为 null
 * @param active 坦克是否仍在场
 */
public record TankVisualState(
        String id,
        Team team,
        Vector2D position,
        double hullAngle,
        double turretAngle,
        int health,
        int maxHealth,
        int shieldCharges,
        boolean hasSpeedBoost,
        int tripleShotAmmo,
        double recoilOffset,
        double hitFlashProgress,
        double treadPhase,
        AiDifficulty aiDifficulty,
        boolean active
) {
}
