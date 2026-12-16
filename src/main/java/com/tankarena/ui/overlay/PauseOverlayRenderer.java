package com.tankarena.ui.overlay;

import com.tankarena.config.GameConfig;
import com.tankarena.ui.theme.ArenaTheme;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Shape;

/** 在战场画面之上绘制暂停菜单和当前比赛状态。 */
public final class PauseOverlayRenderer {
    private static final Color SCRIM = new Color(10, 10, 13, 185);
    private static final PauseOverlayAction[] ACTIONS = PauseOverlayAction.values();
    private static final Font LABEL_FONT = ArenaTheme.LABEL_FONT.deriveFont(14f);
    private static final Font VALUE_FONT = ArenaTheme.LABEL_FONT.deriveFont(19f);
    private static final Shape HEADER = OverlayArt.polygon(81, 72, 551, 51, 504, 173, 53, 190);
    private static final Shape STATUS_CARD = OverlayArt.polygon(70, 225, 471, 214, 443, 550, 57, 550);

    /** 创建暂停覆盖层渲染器。 */
    public PauseOverlayRenderer() {
    }

    /**
     * 在逻辑画布上绘制暂停覆盖层。
     * @param graphics 已映射到游戏逻辑坐标的绘图上下文
     * @param state 暂停时的比赛与菜单状态
     * @param animTime 动画时间，单位为秒
     */
    public void render(Graphics2D graphics, PauseOverlayState state, double animTime) {
        Graphics2D layer = (Graphics2D) graphics.create();
        try {
            ArenaTheme.applyHighQualityHints(layer);
            layer.setColor(SCRIM);
            layer.fillRect(0, 0, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
            drawHeader(layer, animTime);
            drawStatus(layer, state);
            for (int index = 0; index < ACTIONS.length; index++) {
                PauseOverlayAction action = ACTIONS[index];
                OverlayArt.ribbon(layer, actionShape(index), action.getTitle(), action.getTag(),
                        index == state.selectedIndex());
            }
            OverlayArt.text(layer, "W/S 或 ↑/↓  移动  ·  ENTER  确认  ·  P/ESC  继续游戏",
                    LABEL_FONT, ArenaTheme.MUTED_TEXT, 64, 601, 832, true);
        } finally {
            layer.dispose();
        }
    }

    /**
     * 根据飘带正面轮廓检测暂停菜单操作。
     * @param x 游戏逻辑横坐标
     * @param y 游戏逻辑纵坐标
     * @return 命中的暂停操作，未命中时返回空
     */
    public PauseOverlayAction hitTest(int x, int y) {
        for (int index = 0; index < ACTIONS.length; index++) {
            if (actionShape(index).contains(x, y)) {
                return ACTIONS[index];
            }
        }
        return null;
    }

    /**
     * 绘制朱红色暂停标题和旋转星形。
     * @param graphics 绘图上下文
     * @param animTime 动画时间，单位为秒
     */
    private void drawHeader(Graphics2D graphics, double animTime) {
        OverlayArt.piece(graphics, HEADER, OverlayArt.CRIMSON, OverlayArt.INK);
        OverlayArt.dots(graphics, HEADER, ArenaTheme.withAlpha(OverlayArt.INK, 67), 10, 3);
        Shape titleCutout = OverlayArt.polygon(88, 85, 411, 73, 389, 147, 74, 153);
        OverlayArt.piece(graphics, titleCutout, OverlayArt.INK, OverlayArt.RED);
        OverlayArt.text(graphics, "PAUSED", OverlayArt.DISPLAY_FONT.deriveFont(55f),
                OverlayArt.PAPER, 100, 134, 280, false);
        OverlayArt.text(graphics, "游戏暂停", VALUE_FONT, OverlayArt.PAPER, 99, 174, 190, false);
        double angle = Double.isFinite(animTime) ? (animTime % 8) * Math.PI / 4 : 0;
        OverlayArt.piece(graphics, OverlayArt.star(463, 116, 38, angle),
                ArenaTheme.SPARK_AMBER, OverlayArt.INK);
    }

    /**
     * 绘制地图、回合、阵营比分与比赛计时。
     * @param graphics 绘图上下文
     * @param state 暂停时的比赛状态
     */
    private void drawStatus(Graphics2D graphics, PauseOverlayState state) {
        OverlayArt.piece(graphics, STATUS_CARD, ArenaTheme.HUD_BACKGROUND, OverlayArt.INK);
        graphics.setColor(ArenaTheme.HUD_BORDER);
        graphics.draw(STATUS_CARD);
        drawStatusRow(graphics, "模式", state.modeLabel(), 267);
        drawStatusRow(graphics, "地图", state.mapName(), 306);
        drawStatusRow(graphics, "回合", state.roundLabel(), 345);
        graphics.setColor(ArenaTheme.HUD_BORDER);
        graphics.drawLine(92, 365, 423, 365);

        OverlayArt.text(graphics, "蓝方", LABEL_FONT, ArenaTheme.BLUE_PRIMARY, 100, 398, 130, true);
        OverlayArt.text(graphics, "红方", LABEL_FONT, ArenaTheme.RED_PRIMARY, 286, 398, 130, true);
        Font scoreFont = ArenaTheme.MONO_FONT.deriveFont(43f);
        OverlayArt.text(graphics, Integer.toString(state.blueScore()), scoreFont,
                ArenaTheme.BLUE_PRIMARY, 100, 450, 130, true);
        OverlayArt.text(graphics, ":", scoreFont, ArenaTheme.HUD_TEXT, 234, 450, 48, true);
        OverlayArt.text(graphics, Integer.toString(state.redScore()), scoreFont,
                ArenaTheme.RED_PRIMARY, 286, 450, 130, true);
        drawStatusRow(graphics, "用时", OverlayArt.time(state.elapsedSeconds(), false), 511);
    }

    /**
     * 在状态卡内绘制一行字段。
     * @param graphics 绘图上下文
     * @param label 字段名称
     * @param value 字段内容
     * @param baseline 文字基线纵坐标
     */
    private void drawStatusRow(Graphics2D graphics, String label, String value, int baseline) {
        OverlayArt.text(graphics, label, LABEL_FONT, ArenaTheme.MUTED_TEXT, 94, baseline, 58, false);
        OverlayArt.text(graphics, value, VALUE_FONT, ArenaTheme.HUD_TEXT, 164, baseline, 254, false);
    }

    /**
     * 计算指定暂停选项的轮廓。
     * @param index 从零开始的选项索引
     * @return 飘带正面轮廓
     */
    private Shape actionShape(int index) {
        return OverlayArt.ribbonShape(511 - index * 6, 221 + index * 80, 381, 58);
    }
}
