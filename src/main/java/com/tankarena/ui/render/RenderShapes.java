package com.tankarena.ui.render;

import com.tankarena.ui.theme.ArenaTheme;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;

/** 提供实体渲染器共享的矢量轮廓和光晕绘制。 */
final class RenderShapes {
    /** 禁止实例化图形工具类。 */
    private RenderShapes() {
    }

    /**
     * 将交替排列的横纵坐标连成轮廓。
     * @param coordinates 至少一对顶点坐标
     * @return 开放路径
     */
    static Path2D line(double... coordinates) {
        Path2D path = new Path2D.Double();
        path.moveTo(coordinates[0], coordinates[1]);
        for (int index = 2; index < coordinates.length; index += 2) {
            path.lineTo(coordinates[index], coordinates[index + 1]);
        }
        return path;
    }

    /**
     * 将给定顶点连接成闭合的多边形。
     * @param coordinates 交替排列的横纵坐标
     * @return 闭合轮廓
     */
    static Path2D polygon(double... coordinates) {
        Path2D path = line(coordinates);
        path.closePath();
        return path;
    }

    /**
     * 绘制中心较亮、边缘透明的圆形光晕。
     * @param graphics 目标画布
     * @param x 中心横坐标
     * @param y 中心纵坐标
     * @param radius 光晕半径
     * @param color 光晕颜色
     * @param alpha 中心透明度，范围为 0 到 255
     */
    static void glow(Graphics2D graphics, double x, double y, float radius, Color color, int alpha) {
        graphics.setPaint(new RadialGradientPaint(new Point2D.Double(x, y), radius,
                new float[]{0, 0.38f, 1},
                new Color[]{ArenaTheme.withAlpha(color, alpha), ArenaTheme.withAlpha(color, alpha / 2),
                    ArenaTheme.withAlpha(color, 0)}));
        graphics.fill(new Ellipse2D.Double(x - radius, y - radius, 2 * radius, 2 * radius));
    }
}
