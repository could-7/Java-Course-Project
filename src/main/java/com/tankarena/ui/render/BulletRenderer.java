package com.tankarena.ui.render;

import com.tankarena.config.GameConfig;
import com.tankarena.math.Vector2D;
import com.tankarena.ui.theme.ArenaTheme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.util.List;

/** 根据折线路径绘制保留真实反弹折角的霓虹炮弹。 */
public final class BulletRenderer {
    /** 创建炮弹渲染器。 */
    public BulletRenderer() {
    }

    /**
     * 绘制两层逐段加宽的尾迹、光晕与顺着飞行方向的弹头。
     * @param graphics 目标画布
     * @param bullet 炮弹快照
     */
    public void render(Graphics2D graphics, BulletVisualState bullet) {
        Graphics2D layer = (Graphics2D) graphics.create();
        try {
            Color glow = ArenaTheme.teamBulletGlow(bullet.team());
            paintTrail(layer, bullet, glow, 8.5f, 72);
            paintTrail(layer, bullet, glow, 2.5f, 234);
            double headX = bullet.position().getX();
            double headY = bullet.position().getY();
            RenderShapes.glow(layer, headX, headY, (float) (GameConfig.BULLET_RADIUS * 3.2), glow, 240);
            layer.translate(headX, headY);
            layer.rotate(bullet.velocity().angle());
            layer.setColor(glow);
            layer.fill(new Ellipse2D.Double(-7, -3.8, 14, 7.6));
            layer.setColor(ArenaTheme.BULLET_CORE);
            layer.fill(new Ellipse2D.Double(-5.4, -2.5, 10.8, 5));
        } finally {
            layer.dispose();
        }
    }

    /**
     * 用圆头线段串起尾迹，并按累计长度渐变宽度。
     * @param graphics 炮弹图层
     * @param bullet 炮弹快照
     * @param color 轨迹颜色
     * @param width 靠近弹头的最大线宽
     * @param alpha 靠近弹头的最大透明度
     */
    private void paintTrail(Graphics2D graphics, BulletVisualState bullet, Color color, float width, int alpha) {
        List<Vector2D> points = bullet.trailPoints();
        double totalLength = 0;
        Vector2D next = bullet.position();
        for (int index = points.size() - 1; index >= 0; index--) {
            Vector2D point = points.get(index);
            totalLength += Math.hypot(next.getX() - point.getX(), next.getY() - point.getY());
            next = point;
        }
        double length = 0;
        for (int index = 0; index < points.size(); index++) {
            Vector2D start = points.get(index);
            Vector2D end = index + 1 < points.size() ? points.get(index + 1) : bullet.position();
            double segment = Math.hypot(end.getX() - start.getX(), end.getY() - start.getY());
            if (segment <= 0.001) {
                continue;
            }
            double strength = (length + segment / 2) / totalLength;
            graphics.setColor(ArenaTheme.withAlpha(color, (int) (alpha * (0.13 + 0.87 * strength))));
            graphics.setStroke(new BasicStroke((float) (width * (0.18 + 0.82 * strength)),
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            graphics.draw(new Line2D.Double(start.getX(), start.getY(), end.getX(), end.getY()));
            length += segment;
        }
    }
}
