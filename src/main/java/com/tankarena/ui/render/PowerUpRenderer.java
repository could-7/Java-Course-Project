package com.tankarena.ui.render;

import com.tankarena.config.GameConfig;
import com.tankarena.config.PowerUpType;
import com.tankarena.ui.theme.ArenaTheme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

/** 绘制带悬浮动画和独立矢量图标的战场道具。 */
public final class PowerUpRenderer {
    /** 创建道具渲染器。 */
    public PowerUpRenderer() {
    }

    /**
     * 绘制地面投影、浮动光核、旋转外环和稳定朝向的图标。
     * @param graphics 目标画布
     * @param powerUp 道具快照
     */
    public void render(Graphics2D graphics, PowerUpVisualState powerUp) {
        Graphics2D layer = (Graphics2D) graphics.create();
        try {
            double phase = powerUp.pulsePhase();
            double x = powerUp.position().getX();
            double y = powerUp.position().getY();
            double radius = GameConfig.POWER_UP_RADIUS;
            Color color = ArenaTheme.powerUpColor(powerUp.type());
            layer.setColor(ArenaTheme.WALL_SHADOW);
            layer.fill(new Ellipse2D.Double(x - 12, y + 11, 24, 6));
            layer.translate(x, y + 4 * Math.sin(phase));
            RenderShapes.glow(layer, 0, 0, 28, color, (int) (160 + 34 * Math.sin(phase)));
            layer.setColor(ArenaTheme.HUD_BACKGROUND);
            layer.fill(new Ellipse2D.Double(-12, -12, 24, 24));
            layer.setStroke(new BasicStroke(1.55f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D ring = new Path2D.Double();
            for (int index = 0; index < 8; index++) {
                double angle = phase * 0.5 + index * Math.PI / 4;
                double vertexX = (radius + 5) * Math.cos(angle);
                double vertexY = (radius + 5) * Math.sin(angle);
                if (index == 0) {
                    ring.moveTo(vertexX, vertexY);
                } else {
                    ring.lineTo(vertexX, vertexY);
                }
            }
            ring.closePath();
            layer.setColor(color);
            layer.draw(ring);
            if (powerUp.type() == PowerUpType.TRIPLE_SHOT) {
                layer.setColor(ArenaTheme.TRIPLE_SHOT_ACCENT);
                layer.draw(new Ellipse2D.Double(-12, -12, 24, 24));
            }
            paintIcon(layer, powerUp.type(), color);
        } finally {
            layer.dispose();
        }
    }

    /**
     * 绘制护盾徽记、加速双箭头或散射弹道。
     * @param graphics 道具局部画布
     * @param type 道具类型
     * @param color 道具识别色
     */
    private void paintIcon(Graphics2D graphics, PowerUpType type, Color color) {
        graphics.setColor(color);
        switch (type) {
            case SHIELD -> {
                Path2D crest = RenderShapes.polygon(0, -8, 7, -5, 6, 3, 0, 8, -6, 3, -7, -5);
                graphics.draw(crest);
                graphics.draw(RenderShapes.line(-3, 0, -1, 2, 4, -3));
            }
            case SPEED_BOOST -> {
                graphics.draw(RenderShapes.line(-8, -6, -2, 0, -8, 6));
                graphics.draw(RenderShapes.line(0, -6, 6, 0, 0, 6));
            }
            case TRIPLE_SHOT -> {
                graphics.draw(RenderShapes.line(-6, 3, 4, -6));
                graphics.draw(RenderShapes.line(-5, 6, 8, 0));
                graphics.draw(RenderShapes.line(-1, 8, 8, 6));
            }
        }
    }
}
