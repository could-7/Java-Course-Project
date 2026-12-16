package com.tankarena.ui.render;

import com.tankarena.config.PowerUpType;
import com.tankarena.math.Vector2D;

/**
 * 悬浮道具的类型、位置与动画相位快照。
 * @param id 道具编号
 * @param type 道具类型
 * @param position 道具的逻辑中心点
 * @param pulsePhase 悬浮及旋转相位，单位为弧度
 */
public record PowerUpVisualState(
        String id,
        PowerUpType type,
        Vector2D position,
        double pulsePhase
) {
}
