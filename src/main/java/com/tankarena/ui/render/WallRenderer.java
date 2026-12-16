package com.tankarena.ui.render;

import com.tankarena.math.RectBounds;
import com.tankarena.ui.theme.ArenaTheme;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.util.List;

/** 将墙体边界绘制成带斜面和铆钉的战术装甲板。 */
public final class WallRenderer {
    /** 创建墙体渲染器。 */
    public WallRenderer() {
    }

    /**
     * 先绘制整批墙体的投影，再绘制每块装甲板。
     * @param graphics 目标画布
     * @param walls 墙体矩形列表
     */
    public void render(Graphics2D graphics, List<RectBounds> walls) {
        Graphics2D layer = (Graphics2D) graphics.create();
        try {
            layer.setColor(ArenaTheme.WALL_SHADOW);
            for (RectBounds wall : walls) {
                layer.fill(new Rectangle2D.Double(wall.getX() + 4, wall.getY() + 5,
                        wall.getWidth(), wall.getHeight()));
            }
            layer.setStroke(new BasicStroke(1));
            for (RectBounds wall : walls) {
                paintWall(layer, wall);
            }
        } finally {
            layer.dispose();
        }
    }

    /**
     * 绘制单块墙的面板、两侧斜面、接缝和铆钉。
     * @param graphics 墙体图层
     * @param wall 墙体边界
     */
    private void paintWall(Graphics2D graphics, RectBounds wall) {
        double x = wall.getX();
        double y = wall.getY();
        double right = x + wall.getWidth();
        double bottom = y + wall.getHeight();
        double bevel = Math.min(5, Math.min(wall.getWidth(), wall.getHeight()) / 4);
        graphics.setColor(ArenaTheme.WALL_FACE);
        graphics.fill(new Rectangle2D.Double(x, y, wall.getWidth(), wall.getHeight()));
        graphics.setColor(ArenaTheme.WALL_HIGHLIGHT);
        graphics.fill(RenderShapes.polygon(x, bottom, x, y, right, y,
                right - bevel, y + bevel, x + bevel, y + bevel, x + bevel, bottom - bevel));
        graphics.setColor(ArenaTheme.WALL_BEVEL);
        graphics.fill(RenderShapes.polygon(x, bottom, x + bevel, bottom - bevel, right - bevel,
                bottom - bevel, right - bevel, y + bevel, right, y, right, bottom));
        if (wall.getWidth() >= 16 && wall.getHeight() >= 16) {
            graphics.draw(new Rectangle2D.Double(x + bevel + 2, y + bevel + 2,
                    wall.getWidth() - 2 * bevel - 4, wall.getHeight() - 2 * bevel - 4));
            graphics.setColor(ArenaTheme.WALL_HIGHLIGHT);
            for (double rivetX : new double[]{x + bevel + 5, right - bevel - 5}) {
                for (double rivetY : new double[]{y + bevel + 5, bottom - bevel - 5}) {
                    graphics.fill(new Ellipse2D.Double(rivetX - 1.25, rivetY - 1.25, 2.5, 2.5));
                }
            }
        }
    }
}
