package com.tankarena.ui.menu;

import com.tankarena.ui.theme.ArenaTheme;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Path2D;

import static com.tankarena.ui.menu.MenuArt.*;

/** 绘制菜单右侧的跳弹轨迹和三分之四视角坦克剪影。 */
final class TankKeyVisual {
    /** 禁止实例化坦克绘制工具类。 */
    private TankKeyVisual() {
    }

    /**
     * 先绘制跳弹轨迹，再在上方绘制有后坐反应的坦克。
     * @param graphics 目标画布
     * @param time 已经过的动画秒数
     * @param kick 坦克弹簧当前位移
     */
    static void paint(Graphics2D graphics, double time, double kick) {
        paintTrajectory(graphics, time);
        Graphics2D tank = (Graphics2D) graphics.create();
        try {
            tank.translate(699 - kick * 1.6, 356 + Math.sin(time * 2.3) * 2 + kick);
            tank.rotate(-0.17 - kick * 0.009);
            paintHull(tank);
            paintTurret(tank);
        } finally {
            tank.dispose();
        }
    }

    /**
     * 绘制有转折点、发光轮廓和移动弹头的弹道。
     * @param graphics 目标画布
     * @param time 已经过的动画秒数
     */
    private static void paintTrajectory(Graphics2D graphics, double time) {
        Graphics2D trail = (Graphics2D) graphics.create();
        try {
            Path2D path = new Path2D.Double();
            path.moveTo(456, 460);
            path.lineTo(601, 215);
            path.lineTo(845, 427);
            path.lineTo(960, 239);
            trail.setStroke(new BasicStroke(15, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            trail.setColor(ArenaTheme.withAlpha(CYAN, 100));
            trail.draw(path);
            trail.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            trail.setColor(CYAN);
            trail.draw(path);
            trail.setStroke(new BasicStroke(2));
            trail.setColor(ArenaTheme.FLASH_WHITE);
            trail.draw(path);
            star(trail, PAPER, 601, 215, 22, time * 1.2);
            star(trail, AMBER, 845, 427, 16, -time * 1.5);
            // 末段按比例插值，外发光沿着跳弹出射方向移动。
            double travel = (0.55 + time * 0.78) % 1;
            double x = 845 + 115 * travel;
            double y = 427 - 188 * travel;
            star(trail, ArenaTheme.FLASH_WHITE, x, y, 16, 0.6);
        } finally {
            trail.dispose();
        }
    }

    /**
     * 在坦克局部坐标中绘制履带、首上装甲和侧裙。
     * @param graphics 坦克局部画布
     */
    private static void paintHull(Graphics2D graphics) {
        piece(graphics, INK, -216, 114, -108, 63, 204, 35, 245, 41, 123, 111, -128, 132);
        piece(graphics, PAPER, -186, 41, -138, -32, -75, -60, 98, -59,
                165, -27, 180, 37, 139, 69, -101, 102, -163, 86);
        piece(graphics, INK, -177, 42, -132, -27, -73, -51, 97, -51,
                158, -22, 172, 35, 134, 62, -99, 93, -157, 79);
        piece(graphics, RED, -162, 49, -98, 62, 155, 27, 126, 50, -100, 84, -148, 74);
        for (int index = 0; index < 7; index++) {
            int x = -104 + index * 33;
            int y = 75 - index * 5;
            piece(graphics, PAPER, x, y - 13, x + 23, y - 16, x + 18, y - 5, x - 5, y - 2);
        }
        piece(graphics, PAPER, -162, 38, -122, -23, -67, -41, 100, -42,
                147, -18, 116, 3, -111, 49);
        piece(graphics, CYAN, -161, 39, -92, 23, 116, 3, 143, -14, 138, 12, -108, 59);
        piece(graphics, INK, -151, 41, -108, 49, 96, 17, 69, 33, -114, 57);
        Shape shade = polygon(-139, 32, -113, -13, -47, -21, -19, 8, -99, 33);
        dots(graphics, shade, ArenaTheme.withAlpha(INK, 186), 8, 2.0);
        piece(graphics, INK, -140, 23, -122, 21, -130, 31, -146, 35);
        piece(graphics, AMBER, -137, 25, -127, 23, -132, 29, -141, 31);
    }

    /**
     * 绘制炮塔折面、轮廓和伸向右上方的炮管。
     * @param graphics 坦克局部画布
     */
    private static void paintTurret(Graphics2D graphics) {
        piece(graphics, INK, 20, -70, 183, -112, 199, -91, 193, -72, 40, -34);
        piece(graphics, PAPER, 40, -68, 177, -103, 185, -91, 49, -56);
        piece(graphics, CYAN, 49, -56, 185, -91, 185, -81, 57, -45);
        piece(graphics, PAPER, 168, -109, 187, -115, 197, -106, 183, -102);
        piece(graphics, RED, -110, 9, -92, -50, -61, -76, 41, -87,
                80, -67, 93, -31, 53, -5, -69, 27);
        piece(graphics, INK, -105, 0, -84, -53, -55, -80, 36, -92,
                78, -73, 88, -36, 48, -11, -70, 16);
        piece(graphics, PAPER, -96, -4, -75, -52, -48, -73, 32, -85,
                68, -69, 32, -56, -50, -44, -72, 4);
        piece(graphics, CYAN, -72, 5, -50, -44, 32, -56, 68, -69,
                78, -40, 43, -20, -61, 9);
        piece(graphics, INK, -48, -31, 20, -45, 6, -25, -56, -9);
        piece(graphics, ArenaTheme.BLUE_HIGHLIGHT, -44, -28, 10, -39, -5, -29, -49, -18);
        piece(graphics, INK, -42, -66, 3, -74, 20, -69, -24, -58);
        piece(graphics, PAPER, -38, -67, 1, -73, 11, -70, -24, -62);
        star(graphics, PAPER, 43, -35, 12, 0.19);
    }
}
