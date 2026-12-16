package com.tankarena.ui.menu;

import com.tankarena.ui.theme.ArenaTheme;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

/** 保存菜单配色和共用的剪纸、网点及文字绘制工具。 */
final class MenuArt {
    static final Color INK = new Color(0x0A0A0D);
    static final Color PAPER = new Color(0xF8FAFC);
    static final Color CRIMSON = new Color(0xE60012);
    static final Color RED = new Color(0xD90429);
    static final Color CYAN = ArenaTheme.BLUE_PRIMARY;
    static final Color AMBER = ArenaTheme.SPARK_AMBER;

    /** 禁止实例化绘制工具类。 */
    private MenuArt() {
    }

    /**
     * 将成对坐标连接为闭合剪纸轮廓。
     * @param coordinates 至少三组横纵坐标
     * @return 闭合的多边形路径
     */
    static Path2D polygon(double... coordinates) {
        Path2D path = new Path2D.Double();
        path.moveTo(coordinates[0], coordinates[1]);
        for (int index = 2; index < coordinates.length; index += 2) {
            path.lineTo(coordinates[index], coordinates[index + 1]);
        }
        path.closePath();
        return path;
    }

    /**
     * 填充一个闭合剪纸轮廓。
     * @param graphics 目标画布
     * @param color 填充颜色
     * @param coordinates 至少三组横纵坐标
     */
    static void piece(Graphics2D graphics, Color color, double... coordinates) {
        graphics.setColor(color);
        graphics.fill(polygon(coordinates));
    }

    /**
     * 在轮廓内绘制交错网点。
     * @param graphics 目标画布
     * @param mask 网点显示范围
     * @param color 网点颜色
     * @param spacing 网点间距
     * @param radius 网点半径
     */
    static void dots(Graphics2D graphics, Shape mask, Color color, int spacing, double radius) {
        Graphics2D layer = (Graphics2D) graphics.create();
        try {
            layer.clip(mask);
            layer.setColor(color);
            Rectangle bounds = mask.getBounds();
            Ellipse2D dot = new Ellipse2D.Double();
            // 相邻网点行错开半格，模拟印刷网屏。
            for (int y = bounds.y, row = 0; y <= bounds.y + bounds.height; y += spacing, row++) {
                int offset = row % 2 * spacing / 2;
                for (int x = bounds.x + offset; x <= bounds.x + bounds.width; x += spacing) {
                    dot.setFrame(x - radius, y - radius, 2 * radius, 2 * radius);
                    layer.fill(dot);
                }
            }
        } finally {
            layer.dispose();
        }
    }

    /**
     * 绘制绕中心旋转的五角星。
     * @param graphics 目标画布
     * @param color 五角星颜色
     * @param x 中心横坐标
     * @param y 中心纵坐标
     * @param radius 外顶点半径
     * @param angle 旋转角度，单位为弧度
     */
    static void star(Graphics2D graphics, Color color, double x, double y, double radius, double angle) {
        double[] points = new double[20];
        // 十个顶点交替落在内外两个圆上，排成五个尖角。
        for (int index = 0; index < 10; index++) {
            double direction = angle - Math.PI / 2 + index * Math.PI / 5;
            double distance = index % 2 == 0 ? radius : radius * 0.43;
            points[2 * index] = x + Math.cos(direction) * distance;
            points[2 * index + 1] = y + Math.sin(direction) * distance;
        }
        piece(graphics, color, points);
    }

    /**
     * 绘制以指定坐标为基线起点的文字。
     * @param graphics 目标画布
     * @param content 文字内容
     * @param font 字体
     * @param color 字色
     * @param x 起始横坐标
     * @param baseline 基线纵坐标
     */
    static void text(Graphics2D graphics, String content, Font font, Color color, int x, int baseline) {
        graphics.setFont(font);
        graphics.setColor(color);
        graphics.drawString(content, x, baseline);
    }

    /**
     * 绘制独立倾斜的标题剪纸，文字过宽时按纸面缩小字号。
     * @param graphics 目标画布
     * @param word 剪纸上的标题
     * @param x 剪纸原点横坐标
     * @param y 剪纸原点纵坐标
     * @param width 剪纸宽度
     * @param angle 剪纸倾角，单位为弧度
     * @param font 标题字体
     * @param paper 剪纸颜色
     * @param ink 字色
     */
    static void titleTile(Graphics2D graphics, String word, int x, int y, int width, double angle,
                          Font font, Color paper, Color ink) {
        Graphics2D tile = (Graphics2D) graphics.create();
        try {
            tile.translate(x, y);
            tile.rotate(angle);
            piece(tile, INK, 4, 9, width + 9, 5, width + 3, 65, 10, 70);
            piece(tile, paper, 0, 4, width, 0, width - 6, 59, 6, 64);
            int textWidth = tile.getFontMetrics(font).stringWidth(word);
            if (textWidth > width - 27) {
                font = font.deriveFont(font.getSize2D() * (width - 27) / textWidth);
                textWidth = tile.getFontMetrics(font).stringWidth(word);
            }
            text(tile, word, font, ink, (width - textWidth) / 2, 49);
        } finally {
            tile.dispose();
        }
    }
}
