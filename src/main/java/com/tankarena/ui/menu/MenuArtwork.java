package com.tankarena.ui.menu;

import com.tankarena.config.GameConfig;
import com.tankarena.ui.theme.ArenaTheme;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.AffineTransform;

import static com.tankarena.ui.menu.MenuArt.*;

/** 绘制主菜单的背景、选单条带、标题和战术信息。 */
final class MenuArtwork {
    private static final int[] ROW_OFFSETS = {52, 65, 78, 88, 81, 68};
    private static final double[] ROW_ANGLES = {-0.06, -0.035, 0.02, -0.03, 0.035, -0.025};
    private static final Font DISPLAY = ArenaTheme.LABEL_FONT.deriveFont(Font.BOLD | Font.ITALIC, 48f);
    private static final Font ROW_TITLE = ArenaTheme.LABEL_FONT.deriveFont(25f);
    private static final Font TAG = ArenaTheme.MONO_FONT.deriveFont(12f);
    private static final Font DETAILS = ArenaTheme.BODY_FONT.deriveFont(16f);
    private static final Font LABEL = ArenaTheme.LABEL_FONT.deriveFont(15f);
    private static final Shape CARD_BADGE = polygon(746, 51, 929, 26, 921, 78, 764, 89, 776, 76, 750, 80);
    private static final Shape BACKDROP_DOTS = polygon(510, 196, 955, 96, 926, 274, 615, 431, 530, 357);

    /** 禁止实例化主菜单绘制工具类。 */
    private MenuArtwork() {
    }

    /**
     * 覆盖整张画布并叠加斜切色块、速度线和印刷网点。
     * @param graphics 目标画布
     */
    static void paintBackground(Graphics2D graphics) {
        graphics.setColor(INK);
        graphics.fillRect(0, 0, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
        piece(graphics, RED, 0, 29, 978, -5, 948, 524, 666, 640, 0, 580);
        piece(graphics, CRIMSON, 0, 215, 972, 7, 969, 216, 390, 631, 0, 543);
        piece(graphics, INK, -14, 508, 978, 114, 971, 488, 597, 629, 292, 628, 505, 527, -17, 595);
        piece(graphics, PAPER, 481, 322, 980, 91, 980, 198, 683, 361, 716, 318, 477, 404);
        piece(graphics, RED, 497, 393, 983, 171, 973, 323, 672, 469, 723, 405, 524, 456);
        piece(graphics, CRIMSON, 665, 439, 973, 328, 968, 431, 564, 582);
        dots(graphics, BACKDROP_DOTS, ArenaTheme.withAlpha(INK, 168), 10, 2.25);
        piece(graphics, PAPER, 501, 403, 592, 368, 544, 398, 475, 429);
        piece(graphics, ArenaTheme.BLUE_HIGHLIGHT, 634, 471, 966, 341, 963, 351, 711, 452);
        piece(graphics, ArenaTheme.RED_PRIMARY, 0, 556, 380, 470, 374, 486, 0, 579);
        piece(graphics, PAPER, -2, 594, 331, 546, 227, 582, 0, 602);
        piece(graphics, CRIMSON, 0, 635, 398, 611, 332, 626, 0, 648);
    }

    /**
     * 绘制标题剪纸和可点击的预告信入口。
     * @param graphics 目标画布
     * @param time 已经过的动画秒数
     */
    static void paintHeader(Graphics2D graphics, double time) {
        piece(graphics, INK, 11, 112, 53, 65, 704, 58, 714, 104, 638, 145, 23, 169);
        titleTile(graphics, "TACTICAL", 48, 77, 249, -0.066, DISPLAY, PAPER, INK);
        titleTile(graphics, "TANK", 290, 77, 157, 0.037, DISPLAY, INK, PAPER);
        titleTile(graphics, "ARENA", 440, 73, 204, -0.055, DISPLAY, CYAN, INK);
        piece(graphics, INK, 344, 140, 657, 124, 641, 152, 480, 173, 356, 166, 368, 156);
        piece(graphics, PAPER, 350, 141, 650, 127, 632, 151, 468, 168, 360, 163, 375, 153);
        text(graphics, "战术跳弹坦克大战", LABEL, INK, 402, 154);
        star(graphics, CRIMSON, 606, 142, 11, -time * 1.35);
        piece(graphics, CYAN, 753, 59, 937, 34, 923, 85, 767, 97, 777, 85, 751, 89);
        graphics.setColor(INK);
        graphics.fill(CARD_BADGE);
        star(graphics, PAPER, 775, 62, 16, time * 1.75);
        text(graphics, "CALLING CARD", TAG, PAPER, 800, 57);
        text(graphics, "[ E ]  战术预告信", TAG, AMBER, 800, 73);
    }

    /**
     * 判断画布坐标是否位于预告信入口内。
     * @param x 画布横坐标
     * @param y 画布纵坐标
     * @return 点位于入口轮廓内时返回真
     */
    static boolean hitsCardBadge(double x, double y) {
        return CARD_BADGE.contains(x, y);
    }

    /**
     * 计算条带的位移、倾角和缩放，供绘制和点击判定共用。
     * @param index 菜单入口索引
     * @param slide 条带弹簧位移
     * @return 从条带局部坐标到画布坐标的变换
     */
    static AffineTransform ribbonTransform(int index, double slide) {
        AffineTransform transform = new AffineTransform();
        transform.translate(ROW_OFFSETS[index] + 14 * slide, 188 + index * 64 - slide * 2);
        transform.rotate(ROW_ANGLES[index] - slide * 0.024);
        transform.scale(1 + slide * 0.045, 1 + slide * 0.045);
        return transform;
    }

    /**
     * 创建条带主纸面的锯齿轮廓。
     * @param wide 是否为需要显示配置的宽条带
     * @param selected 是否为选中条带
     * @return 条带局部坐标中的锯齿形轮廓
     */
    static Shape ribbonShape(boolean wide, boolean selected) {
        int width = wide ? 412 : 318;
        return polygon(3, 8, width - 8, 1, width - 20, 13, width, 12, width - 18, 48,
                8, selected ? 56 : 53, 17, 41, -7, 45);
    }

    /**
     * 绘制单条选项及其可选配置文字。
     * @param graphics 已变换到条带局部坐标的画布
     * @param action 条带代表的入口
     * @param selected 是否选中
     * @param option 当前配置文字，空字符串表示无配置
     * @param time 已经过的动画秒数
     */
    static void paintRibbon(Graphics2D graphics, MenuAction action, boolean selected, String option, double time) {
        boolean wide = !option.isEmpty();
        int edge = wide ? 412 : 318;
        if (selected) {
            piece(graphics, CYAN, -31, 47, 21, -9, edge + 24, 4, edge - 1, 20,
                    edge + 17, 18, edge - 10, 39, edge - 53, 55, -20, 62);
            piece(graphics, CRIMSON, -22, 6, edge + 8, -11, edge - 19, 8, edge - 11, 45,
                    edge - 54, 57, -31, 61, -9, 39, -24, 41);
        } else {
            piece(graphics, INK, 8, 10, 325, 4, 312, 52, 2, 60, 18, 47, -8, 50);
        }
        graphics.setColor(selected ? INK : PAPER);
        graphics.fill(ribbonShape(wide, selected));
        if (selected) {
            star(graphics, INK, 1, 28, 28, time * 2 + 0.18);
            star(graphics, PAPER, 1, 28, 20, time * 2 + 0.18);
            star(graphics, RED, 1, 28, 9, time * 2 + 0.18);
        } else {
            piece(graphics, CRIMSON, 10, 19, 21, 16, 13, 37, 5, 37);
        }
        text(graphics, action.getTitle(), ROW_TITLE, selected ? PAPER : INK, 28, 32);
        text(graphics, action.getTag(), TAG.deriveFont(11f), selected ? CYAN : RED, 29, 46);
        if (wide) {
            int start = 176;
            piece(graphics, PAPER, start, 12, 390, 9, 378, 42, start - 9, 44);
            int width = graphics.getFontMetrics(LABEL).stringWidth(option);
            Font font = LABEL.deriveFont(Math.min(15f, 190f * 15f / Math.max(1, width)));
            text(graphics, option, font, INK, start + 5, 32);
        }
    }

    /**
     * 绘制斜切信息卡、确认提示和底部键位。
     * @param graphics 目标画布
     * @param action 当前选中入口
     * @param description 入口的实时说明
     * @param toast 可选的确认提示
     * @param toastTime 确认提示剩余秒数
     */
    static void paintInfo(Graphics2D graphics, MenuAction action, String description, String toast, double toastTime) {
        Graphics2D card = (Graphics2D) graphics.create();
        try {
            card.translate(461, 505);
            card.rotate(-0.087);
            piece(card, PAPER, -11, 6, 451, -2, 481, 21, 462, 77, 48, 92, 2, 65, 19, 53);
            piece(card, INK, 12, 12, 467, 8, 460, 69, 47, 85, 10, 63, 28, 50);
            piece(card, CRIMSON, -17, 11, 228, 4, 213, 12, 225, 27, -4, 36, 4, 25);
            text(card, action.getTag(), TAG.deriveFont(14f), PAPER, 26, 27);
            text(card, action.getTitle(), LABEL, CYAN, 29, 50);
            text(card, description, DETAILS, PAPER, 29, 70);
            if (!toast.isEmpty()) {
                // 确认条带从信息卡上方短促滑入，随后保持可读位置。
                int entryOffset = (int) Math.round(Math.max(0, toastTime - 2.1) * 78);
                card.translate(entryOffset, 0);
                piece(card, INK, 11, -37, 427, -45, 413, -16, 0, -10);
                piece(card, CYAN, 9, -41, 418, -49, 405, -22, -2, -14);
                star(card, INK, 20, -29, 9, -0.35);
                text(card, toast, LABEL, INK, 38, -25);
            }
        } finally {
            card.dispose();
        }
        piece(graphics, PAPER, 461, 594, 945, 575, 918, 616, 446, 627, 460, 614, 448, 614);
        text(graphics, "↑↓ 选择    ←→ 切换配置    Enter 确认    E 预告信彩蛋", LABEL, INK, 476, 608);
    }

    /**
     * 在画布边缘绘制短促的高对比冲击斜线。
     * @param graphics 目标画布
     * @param strong 是否为确认触发的强闪光
     */
    static void paintFlash(Graphics2D graphics, boolean strong) {
        piece(graphics, ArenaTheme.FLASH_WHITE, 962, 176, 886, 219, 962, 153);
        piece(graphics, CYAN, 0, 175, 57, 152, 0, 192);
        if (strong) {
            piece(graphics, ArenaTheme.FLASH_WHITE, 962, 453, 830, 487, 962, 421);
            piece(graphics, CYAN, 962, 466, 907, 487, 962, 450);
            piece(graphics, ArenaTheme.FLASH_WHITE, 0, 581, 204, 539, 0, 598);
        }
    }
}
