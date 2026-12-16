package com.tankarena.ui.menu;

import com.tankarena.config.GameConfig;
import com.tankarena.ui.theme.ArenaTheme;

import java.awt.BasicStroke;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;

import static com.tankarena.ui.menu.MenuArt.*;

/** 绘制预告信扫屏、目标锁定图案和剪纸宣言。 */
final class CallingCardArtwork {
    private static final Font DISPLAY = ArenaTheme.LABEL_FONT.deriveFont(Font.BOLD | Font.ITALIC, 53f);
    private static final Font SUBTITLE = ArenaTheme.LABEL_FONT.deriveFont(18f);
    private static final Font DECLARATION = ArenaTheme.LABEL_FONT.deriveFont(24f);
    private static final Font MONO = ArenaTheme.MONO_FONT.deriveFont(15f);

    /** 禁止实例化预告信绘制工具类。 */
    private CallingCardArtwork() {
    }

    /**
     * 将完整预告信画面裁切到当前斜向扫屏范围内。
     * @param graphics 目标画布
     * @param progress 预告信弹簧当前位移，零表示关闭
     * @param time 已经过的动画秒数
     */
    static void paint(Graphics2D graphics, double progress, double time) {
        if (progress <= 0) {
            return;
        }
        int height = GameConfig.WINDOW_HEIGHT;
        // 上沿领先下沿，让扫屏接缝保持固定斜率。
        double edge = -95 + progress * (GameConfig.WINDOW_WIDTH + 400);
        Graphics2D card = (Graphics2D) graphics.create();
        try {
            card.clip(polygon(0, 0, edge, 0, edge - 233, height, 0, height));
            paintBackground(card, time);
            paintHeadline(card);
            paintDeclaration(card);
        } finally {
            card.dispose();
        }
        piece(graphics, INK, edge - 21, 0, edge + 48, 0, edge - 194, height, edge - 255, height);
        piece(graphics, PAPER, edge - 9, 0, edge + 21, 0, edge - 208, height, edge - 234, height);
        piece(graphics, CRIMSON, edge + 3, 0, edge + 14, 0, edge - 215, height, edge - 226, height);
    }

    /**
     * 绘制信纸背景、放射切线和飞行五角星。
     * @param graphics 目标画布
     * @param time 已经过的动画秒数
     */
    private static void paintBackground(Graphics2D graphics, double time) {
        graphics.setColor(CRIMSON);
        graphics.fillRect(0, 0, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
        piece(graphics, INK, -31, 0, 974, 0, 922, 72, 156, 235, 638, 45, 0, 142);
        piece(graphics, INK, -7, 515, 961, 384, 960, 649, 0, 649);
        piece(graphics, PAPER, -11, 542, 964, 470, 972, 503, 565, 556, 298, 549, -4, 604);
        piece(graphics, RED, -5, 623, 320, 585, 295, 602, 796, 576, 471, 648, -5, 648);
        dots(graphics, polygon(305, 234, 957, 76, 948, 482, 550, 534),
                ArenaTheme.withAlpha(INK, 146), 11, 2.55);
        int centerX = 772;
        int centerY = 375;
        // 将三角射线的外顶点散布在画布外，尖端集中在锁定目标附近。
        for (int index = 0; index < 14; index++) {
            double angle = index * Math.PI / 7 + 0.06;
            piece(graphics, index % 2 == 0 ? INK : RED,
                    centerX + 31 * Math.cos(angle), centerY + 31 * Math.sin(angle),
                    centerX + 920 * Math.cos(angle), centerY + 920 * Math.sin(angle),
                    centerX + 920 * Math.cos(angle + 0.084), centerY + 920 * Math.sin(angle + 0.084));
        }
        for (int index = 0; index < 8; index++) {
            double angle = index * Math.PI / 4 + 0.25;
            double distance = 127 + (index * 53 + time * (48 + index * 4)) % 220;
            star(graphics, index % 3 == 0 ? AMBER : PAPER, centerX + distance * Math.cos(angle),
                    centerY + distance * Math.sin(angle), 12 + index % 4 * 7, angle - time * 2.8);
        }
        paintTarget(graphics, centerX, centerY, time);
    }

    /**
     * 在放射线中心绘制带瞄准环和四角锁定框的目标标记。
     * @param graphics 目标画布
     * @param x 目标中心横坐标
     * @param y 目标中心纵坐标
     * @param time 已经过的动画秒数
     */
    private static void paintTarget(Graphics2D graphics, int x, int y, double time) {
        Graphics2D target = (Graphics2D) graphics.create();
        try {
            target.translate(x, y);
            target.setColor(INK);
            target.fillOval(-89, -89, 178, 178);
            target.setStroke(new BasicStroke(2.7f));
            target.setColor(PAPER);
            target.drawOval(-67, -67, 134, 134);
            target.setColor(CYAN);
            target.drawOval(-43, -43, 86, 86);
            target.drawLine(-111, 0, -49, 0);
            target.drawLine(49, 0, 111, 0);
            target.drawLine(0, -111, 0, -49);
            target.drawLine(0, 49, 0, 111);
            star(target, PAPER, 0, 0, 35, time * 1.9);
            star(target, CRIMSON, 0, 0, 20, time * 1.9);
            Path2D corner = new Path2D.Double();
            corner.moveTo(-79, -53);
            corner.lineTo(-79, -79);
            corner.lineTo(-53, -79);
            target.setColor(AMBER);
            for (int index = 0; index < 4; index++) {
                target.draw(corner);
                target.rotate(Math.PI / 2);
            }
        } finally {
            target.dispose();
        }
    }

    /**
     * 绘制预告信的错落剪纸标题和协议副标题。
     * @param graphics 目标画布
     */
    private static void paintHeadline(Graphics2D graphics) {
        piece(graphics, PAPER, 49, 171, 847, 86, 917, 167, 820, 205, 124, 276);
        piece(graphics, INK, 51, 187, 846, 100, 897, 169, 822, 197, 131, 263);
        Graphics2D headline = (Graphics2D) graphics.create();
        try {
            headline.rotate(-0.096, 451, 167);
            titleTile(headline, "TAKE", 99, 151, 177, -0.084, DISPLAY, PAPER, INK);
            titleTile(headline, "YOUR", 285, 143, 194, 0.045, DISPLAY, CRIMSON, PAPER);
            titleTile(headline, "ARENA!", 488, 137, 268, -0.045, DISPLAY, PAPER, INK);
            star(headline, CYAN, 814, 163, 43, -0.2);
            star(headline, INK, 814, 163, 24, -0.2);
        } finally {
            headline.dispose();
        }
        piece(graphics, CYAN, 118, 274, 579, 234, 556, 278, 132, 310, 143, 294, 112, 299);
        Graphics2D label = (Graphics2D) graphics.create();
        try {
            label.rotate(-0.076, 151, 286);
            text(label, "战术预告信 // PHANTOM PROTOCOL", SUBTITLE, INK, 151, 287);
        } finally {
            label.dispose();
        }
    }

    /**
     * 绘制分行宣言、署名和关闭提示。
     * @param graphics 目标画布
     */
    private static void paintDeclaration(Graphics2D graphics) {
        Graphics2D letter = (Graphics2D) graphics.create();
        try {
            letter.translate(66, 353);
            letter.rotate(-0.035);
            piece(letter, INK, -13, 6, 573, -12, 607, 57, 581, 160, 11, 180, 22, 155, -5, 156);
            piece(letter, PAPER, 2, 1, 566, -4, 588, 51, 562, 148, 10, 165, 23, 133, 3, 140);
            piece(letter, CRIMSON, -13, 14, 260, 3, 249, 39, 6, 47, 16, 35, -9, 39);
            text(letter, "致各位战术指挥官：", SUBTITLE, PAPER, 35, 33);
            text(letter, "今夜我们将以四次跳弹", DECLARATION, INK, 35, 77);
            text(letter, "彻底击穿你的防线。", DECLARATION, INK, 35, 110);
            text(letter, "—— 蓝方幽灵小队", SUBTITLE, RED, 339, 133);
            star(letter, INK, 509, 74, 36, 0.12);
            star(letter, CYAN, 509, 74, 24, 0.12);
        } finally {
            letter.dispose();
        }
        piece(graphics, INK, 438, 565, 919, 549, 901, 596, 451, 609, 461, 594, 431, 597);
        text(graphics, "ESC / E / Space / Enter", MONO, CYAN, 476, 588);
        text(graphics, "或点击画面返回菜单", SUBTITLE, PAPER, 689, 588);
    }
}
