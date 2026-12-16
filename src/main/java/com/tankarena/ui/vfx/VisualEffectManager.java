package com.tankarena.ui.vfx;

import com.tankarena.config.GameConfig;
import com.tankarena.config.Team;
import com.tankarena.event.GameEvent;
import com.tankarena.event.GameEventListener;
import com.tankarena.event.GameEventType;
import com.tankarena.math.Vector2D;
import com.tankarena.ui.theme.ArenaTheme;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/** 在同一条更新与绘制线程中将战斗事件转换为短时矢量特效。 */
public final class VisualEffectManager implements GameEventListener {
    private static final double MUZZLE_DURATION = 0.29;
    private final List<EffectBurst> effects = new ArrayList<>();
    private final SpringValue shakeX = new SpringValue(620, 30);
    private final SpringValue shakeY = new SpringValue(730, 32);

    /** 创建没有活动特效的管理器。 */
    public VisualEffectManager() {
    }

    /**
     * 处理具有空间位置的战斗事件，流程事件不产生场景特效。
     * @param event 事件总线发布的事件
     */
    @Override
    public void onEvent(GameEvent event) {
        Vector2D position = event.getPosition();
        if (position == null) {
            return;
        }

        double duration;
        double kick = 0;
        switch (event.getType()) {
            case BULLET_FIRED -> duration = MUZZLE_DURATION;
            case BULLET_BOUNCED -> {
                duration = 0.26;
                kick = 36;
            }
            case TANK_HIT -> {
                duration = 0.34;
                kick = 135;
            }
            case TANK_DESTROYED -> {
                duration = 0.79;
                kick = 310;
            }
            case POWER_UP_SPAWNED -> duration = 0.46;
            case POWER_UP_PICKED -> duration = 0.53;
            default -> {
                return;
            }
        }
        effects.add(new EffectBurst(event, duration));
        double direction = position.getX() < GameConfig.ARENA_WIDTH / 2.0 ? -1 : 1;
        shakeX.impulse(direction * kick);
        shakeY.impulse(-0.65 * kick);
    }

    /**
     * 在已有炮口朝向的场景中直接播放定向开火特效。
     * @param position 炮口的世界坐标
     * @param team 发射方阵营
     * @param angle 炮口朝向，单位为弧度
     */
    public void triggerMuzzle(Vector2D position, Team team, double angle) {
        effects.add(new EffectBurst(GameEventType.BULLET_FIRED, position,
                ArenaTheme.teamBulletGlow(team), MUZZLE_DURATION, angle));
    }

    /**
     * 推进粒子寿命和相机弹簧，并移除已结束的特效。
     * @param dt 经过的秒数
     */
    public void update(double dt) {
        if (!Double.isFinite(dt) || dt <= 0) {
            return;
        }
        effects.removeIf(effect -> effect.advance(dt));
        shakeX.update(dt);
        shakeY.update(dt);
    }

    /**
     * 在世界坐标中绘制矢量特效。
     * @param graphics 已应用相机偏移的画布
     */
    public void render(Graphics2D graphics) {
        Graphics2D layer = (Graphics2D) graphics.create();
        try {
            ArenaTheme.applyHighQualityHints(layer);
            for (EffectBurst effect : effects) {
                effect.render(layer);
            }
        } finally {
            layer.dispose();
        }
    }

    /**
     * 在屏幕坐标中叠加短促白闪，白闪中心与抖动后的受击位置对齐。
     * @param graphics 原始屏幕坐标画布
     */
    public void renderPostOverlay(Graphics2D graphics) {
        Graphics2D overlay = (Graphics2D) graphics.create(0, 0, GameConfig.ARENA_WIDTH, GameConfig.ARENA_HEIGHT);
        try {
            ArenaTheme.applyHighQualityHints(overlay);
            int flashAlpha = 0;
            for (EffectBurst effect : effects) {
                flashAlpha = Math.max(flashAlpha, effect.flashAlpha());
            }
            if (flashAlpha > 0) {
                overlay.setColor(ArenaTheme.withAlpha(ArenaTheme.FLASH_WHITE, flashAlpha));
                overlay.fillRect(0, 0, GameConfig.ARENA_WIDTH, GameConfig.ARENA_HEIGHT);
                overlay.translate(shakeX.getValue(), shakeY.getValue());
                for (EffectBurst effect : effects) {
                    effect.renderFlash(overlay);
                }
            }
        } finally {
            overlay.dispose();
        }
    }

    /**
     * 获取相机相对原点的偏移。
     * @return 横纵位移，单位为像素
     */
    public Vector2D getShakeOffset() {
        return Vector2D.of(shakeX.getValue(), shakeY.getValue());
    }

    /**
     * 获取仍在播放的事件特效数量。
     * @return 活动特效数量
     */
    public int getActiveEffectCount() {
        return effects.size();
    }

    /** 清除所有粒子和白闪，并将相机复位。 */
    public void clear() {
        effects.clear();
        shakeX.snapTo(0);
        shakeY.snapTo(0);
    }
}
