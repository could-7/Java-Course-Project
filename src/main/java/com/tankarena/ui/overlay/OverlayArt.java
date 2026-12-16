package com.tankarena.ui.overlay;

import com.tankarena.ui.theme.ArenaTheme;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.Locale;

/** 提供战术覆盖层共用的漫画剪纸图形和文字排版。 */
final class OverlayArt {
    static final Color INK = new Color(0x0A0A0D);
    static final Color PAPER = new Color(0xF8FAFC);
    static final Color CRIMSON = new Color(0xE60012);
    static final Color RED = new Color(0xD90429);
    static final Font DISPLAY_FONT = ArenaTheme.LABEL_FONT.deriveFont(Font.BOLD | Font.ITALIC);

    /** 禁止实例化绘图工具类。 */
    private OverlayArt() {
    }

    /**
     * 按顺序连接各顶点并闭合轮廓。
     * @param coordinates 交替排列的横纵坐标，至少包含一个完整顶点
     * @return 闭合的多边形
     */
    static Shape polygon(double... coordinates) {
        Path2D path = new Path2D.Double();
        path.moveTo(coordinates[0], coordinates[1]);
        for (int index = 2; index < coordinates.length; index += 2) {
            path.lineTo(coordinates[index], coordinates[index + 1]);
        }
        path.closePath();
        return path;
    }

    /**
     * 绘制带有右下偏移阴影的实色剪纸。
     * @param graphics 绘图上下文
     * @param shape 剪纸轮廓
     * @param face 剪纸正面颜色
     * @param shadow 阴影颜色
     */
    static void piece(Graphics2D graphics, Shape shape, Color face, Color shadow) {
        graphics.setColor(shadow);
        graphics.fill(AffineTransform.getTranslateInstance(6, 6).createTransformedShape(shape));
        graphics.setColor(face);
        graphics.fill(shape);
    }

    /**
     * 将交错圆点裁切到指定轮廓内。
     * @param graphics 绘图上下文
     * @param shape 圆点的裁切范围
     * @param color 圆点颜色
     * @param spacing 圆点间距，单位为逻辑像素，须为正数
     * @param diameter 圆点直径，单位为逻辑像素
     */
    static void dots(Graphics2D graphics, Shape shape, Color color, int spacing, int diameter) {
        Graphics2D layer = (Graphics2D) graphics.create();
        try {
            layer.clip(shape);
            layer.setColor(color);
            Rectangle bounds = shape.getBounds();
            Ellipse2D dot = new Ellipse2D.Double();
            int row = 0;
            for (int y = bounds.y; y < bounds.y + bounds.height; y += spacing) {
                int offset = (row++ % 2) * (spacing / 2);
                for (int x = bounds.x - diameter + offset; x < bounds.x + bounds.width; x += spacing) {
                    dot.setFrame(x, y, diameter, diameter);
                    layer.fill(dot);
                }
            }
        } finally {
            layer.dispose();
        }
    }

    /**
     * 生成可旋转的 Gemini 四角星徽彩蛋。
     * @param centerX 星徽中心横坐标
     * @param centerY 星徽中心纵坐标
     * @param radius 外接圆半径
     * @param angle 旋转角，单位为弧度
     * @return 闭合的四角星徽轮廓
     */
    static Shape star(double centerX, double centerY, double radius, double angle) {
        return ArenaTheme.createGeminiSparkle(centerX, centerY, radius, angle);
    }

    /**
     * 在指定宽度内绘制单行文字，超长时以省略号收尾。
     * @param graphics 绘图上下文
     * @param value 显示文字
     * @param font 文字字体
     * @param color 文字颜色
     * @param x 文字区域左边界
     * @param baseline 文字基线纵坐标
     * @param width 文字区域宽度，单位为逻辑像素
     * @param centered 是否居中
     */
    static void text(Graphics2D graphics, String value, Font font, Color color,
                     int x, int baseline, int width, boolean centered) {
        graphics.setFont(font);
        FontMetrics metrics = graphics.getFontMetrics();
        String line = value.replace('\n', ' ').replace('\r', ' ').replace('\t', ' ');
        if (metrics.stringWidth(line) > width) {
            String ellipsis = "…";
            int end = 0;
            while (end < line.length()) {
                int next = line.offsetByCodePoints(end, 1);
                if (metrics.stringWidth(line.substring(0, next) + ellipsis) > width) {
                    break;
                }
                end = next;
            }
            line = line.substring(0, end) + ellipsis;
        }
        int left = centered ? x + (width - metrics.stringWidth(line)) / 2 : x;
        graphics.setColor(color);
        graphics.drawString(line, left, baseline);
    }

    /**
     * 生成按钮飘带的正面轮廓，供绘制和点击检测共用。
     * @param x 飘带的最左横坐标
     * @param y 飘带的最上纵坐标
     * @param width 飘带宽度
     * @param height 飘带高度
     * @return 两端倾斜的飘带轮廓
     */
    static Shape ribbonShape(int x, int y, int width, int height) {
        return polygon(x + 17, y, x + width, y, x + width - 17, y + height, x, y + height);
    }

    /**
     * 绘制一个带有中文标题与英文标签的操作飘带。
     * @param graphics 绘图上下文
     * @param face 飘带正面轮廓
     * @param title 中文操作名
     * @param tag 英文操作标签
     * @param selected 是否为当前选项
     */
    static void ribbon(Graphics2D graphics, Shape face, String title, String tag, boolean selected) {
        Rectangle bounds = face.getBounds();
        piece(graphics, face, selected ? PAPER : INK, selected ? CRIMSON : ArenaTheme.HUD_BORDER);
        int x = bounds.x + 24;
        int width = bounds.width - 48;
        text(graphics, title, ArenaTheme.LABEL_FONT.deriveFont(21f), selected ? INK : PAPER,
                x, bounds.y + 25, width, true);
        text(graphics, tag, ArenaTheme.LABEL_FONT.deriveFont(Font.BOLD, 12f),
                selected ? RED : ArenaTheme.MUTED_TEXT, x, bounds.y + 43, width, true);
    }

    /**
     * 返回可直接绘制的标签，为缺失值提供占位文本。
     * @param value 原始标签
     * @param fallback 缺失时的显示文字
     * @return 去除首尾空白的标签或占位文本
     */
    static String label(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.strip();
    }

    /**
     * 将选项索引限制在有效范围内。
     * @param index 传入的选项索引
     * @param count 选项总数，须为正数
     * @return 可用的选项索引
     */
    static int selection(int index, int count) {
        return Math.max(0, Math.min(count - 1, index));
    }

    /**
     * 将秒数格式化为比赛计时，非有限值和负数按零处理。
     * @param seconds 比赛耗时，单位为秒
     * @param showTenths 是否显示十分之一秒
     * @return 分钟与秒数，可附带一位小数
     */
    static String time(double seconds, boolean showTenths) {
        double elapsed = Double.isFinite(seconds) ? Math.max(0, seconds) : 0;
        if (showTenths) {
            long tenths = Math.round(elapsed * 10);
            return String.format(Locale.ROOT, "%02d:%02d.%d", tenths / 600, tenths / 10 % 60, tenths % 10);
        }
        long wholeSeconds = (long) elapsed;
        return String.format(Locale.ROOT, "%02d:%02d", wholeSeconds / 60, wholeSeconds % 60);
    }
}
