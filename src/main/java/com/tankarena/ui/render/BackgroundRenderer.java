package com.tankarena.ui.render;

import com.tankarena.config.GameConfig;
import com.tankarena.ui.theme.ArenaTheme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

/** 缓存固定的战术网格、角落暗化和围界光。 */
public final class BackgroundRenderer {
    private final BufferedImage background;

    /** 预绘制大小与逻辑战场相同的背景图层。 */
    public BackgroundRenderer() {
        int width = GameConfig.ARENA_WIDTH;
        int height = GameConfig.ARENA_HEIGHT;
        int tile = GameConfig.TILE_SIZE;
        background = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = background.createGraphics();
        try {
            ArenaTheme.applyHighQualityHints(graphics);
            graphics.setColor(ArenaTheme.ARENA_BACKGROUND);
            graphics.fillRect(0, 0, width, height);
            graphics.setColor(ArenaTheme.GRID_LINE);
            for (int x = tile; x < width; x += tile) {
                graphics.fillRect(x, 0, 1, height);
            }
            for (int y = tile; y < height; y += tile) {
                graphics.fillRect(0, y, width, 1);
            }
            graphics.setColor(ArenaTheme.GRID_ACCENT);
            for (int y = tile * 2; y < height; y += tile * 2) {
                for (int x = tile * 2; x < width; x += tile * 2) {
                    graphics.fillRect(x - 4, y, 9, 1);
                    graphics.fillRect(x, y - 4, 1, 9);
                }
            }

            graphics.setPaint(new RadialGradientPaint(width / 2f, height / 2f, width * 0.57f,
                    new float[]{0, 0.53f, 1}, new Color[]{new Color(0, 0, 0, 0),
                        new Color(0, 0, 0, 0), new Color(0, 0, 0, 105)}));
            graphics.fillRect(0, 0, width, height);
            graphics.setColor(ArenaTheme.withAlpha(ArenaTheme.PERIMETER, 125));
            graphics.setStroke(new BasicStroke(9));
            graphics.draw(new Rectangle2D.Double(16, 16, width - 32, height - 32));
            graphics.setColor(ArenaTheme.withAlpha(ArenaTheme.BLUE_PRIMARY, 88));
            graphics.setStroke(new BasicStroke(1));
            graphics.draw(new Rectangle2D.Double(17.5, 17.5, width - 35, height - 35));
        } finally {
            graphics.dispose();
        }
    }

    /**
     * 将缓存背景绘入战场。
     * @param graphics 目标画布
     */
    public void render(Graphics2D graphics) {
        graphics.drawImage(background, 0, 0, null);
    }
}
