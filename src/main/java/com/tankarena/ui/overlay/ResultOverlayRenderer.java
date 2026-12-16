package com.tankarena.ui.overlay;

import com.tankarena.config.GameConfig;
import com.tankarena.ui.theme.ArenaTheme;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Shape;

/** 在战场画面之上绘制回合结算或整场比赛结算。 */
public final class ResultOverlayRenderer {
    private static final Color SCRIM = new Color(10, 10, 13, 201);
    private static final ResultOverlayAction[] ACTIONS = ResultOverlayAction.values();
    private static final Font STATS_FONT = ArenaTheme.LABEL_FONT.deriveFont(14f);
    private static final Shape TITLE_PANEL = OverlayArt.polygon(183, 68, 813, 43, 776, 155, 154, 180);
    private static final Shape SCORE_CARD = OverlayArt.polygon(140, 290, 836, 279, 810, 485, 118, 485);

    /** 创建结算覆盖层渲染器。 */
    public ResultOverlayRenderer() {
    }

    /**
     * 在逻辑画布上绘制结算覆盖层。
     * @param graphics 已映射到游戏逻辑坐标的绘图上下文
     * @param state 回合或整场比赛的结算状态
     * @param animTime 动画时间，单位为秒
     */
    public void render(Graphics2D graphics, ResultOverlayState state, double animTime) {
        Graphics2D layer = (Graphics2D) graphics.create();
        try {
            ArenaTheme.applyHighQualityHints(layer);
            drawBackdrop(layer);
            drawTitle(layer, state, animTime);
            drawScoreboard(layer, state);
            for (int index = 0; index < ACTIONS.length; index++) {
                ResultOverlayAction action = ACTIONS[index];
                boolean rematch = state.matchOver() && action == ResultOverlayAction.PRIMARY_CONTINUE;
                OverlayArt.ribbon(layer, actionShape(index), rematch ? "再战一场" : action.getTitle(),
                        rematch ? "REMATCH" : action.getTag(), index == state.selectedIndex());
            }
        } finally {
            layer.dispose();
        }
    }

    /**
     * 根据飘带正面轮廓检测结算菜单操作。
     * @param x 游戏逻辑横坐标
     * @param y 游戏逻辑纵坐标
     * @return 命中的结算操作，未命中时返回空
     */
    public ResultOverlayAction hitTest(int x, int y) {
        for (int index = 0; index < ACTIONS.length; index++) {
            if (actionShape(index).contains(x, y)) {
                return ACTIONS[index];
            }
        }
        return null;
    }

    /**
     * 绘制结算暗幕、斜向速度带和网点底纹。
     * @param graphics 绘图上下文
     */
    private void drawBackdrop(Graphics2D graphics) {
        graphics.setColor(SCRIM);
        graphics.fillRect(0, 0, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
        Shape redBand = OverlayArt.polygon(0, 38, 960, 390, 960, 463, 0, 122);
        graphics.setColor(ArenaTheme.withAlpha(OverlayArt.CRIMSON, 105));
        graphics.fill(redBand);
        OverlayArt.dots(graphics, redBand, ArenaTheme.withAlpha(OverlayArt.PAPER, 51), 11, 3);
        graphics.setColor(ArenaTheme.withAlpha(ArenaTheme.BLUE_PRIMARY, 94));
        graphics.fill(OverlayArt.polygon(0, 457, 960, 155, 960, 178, 0, 501));
        graphics.setColor(ArenaTheme.withAlpha(ArenaTheme.BLUE_PRIMARY, 52));
        graphics.fill(OverlayArt.polygon(0, 517, 960, 197, 960, 203, 0, 526));
    }

    /**
     * 绘制结算类型、中英文标题及结算说明。
     * @param graphics 绘图上下文
     * @param state 结算状态
     * @param animTime 动画时间，单位为秒
     */
    private void drawTitle(Graphics2D graphics, ResultOverlayState state, double animTime) {
        String splash = "ROUND CLEAR";
        if (state.matchOver()) {
            splash = state.winner() == null ? "MATCH OVER" : "VICTORY";
        }
        OverlayArt.piece(graphics, TITLE_PANEL, OverlayArt.CRIMSON, OverlayArt.INK);
        OverlayArt.dots(graphics, TITLE_PANEL, ArenaTheme.withAlpha(OverlayArt.INK, 66), 10, 3);
        Shape titleCutout = OverlayArt.polygon(211, 83, 698, 63, 679, 145, 189, 161);
        OverlayArt.piece(graphics, titleCutout, OverlayArt.INK, OverlayArt.RED);
        OverlayArt.text(graphics, splash, OverlayArt.DISPLAY_FONT.deriveFont(55f),
                OverlayArt.PAPER, 214, 132, 456, true);
        Color starColor = state.winner() == null ? ArenaTheme.SPARK_AMBER : ArenaTheme.teamPrimary(state.winner());
        double angle = Double.isFinite(animTime) ? Math.sin(animTime * 2) * 0.2 : 0;
        OverlayArt.piece(graphics, OverlayArt.star(737, 103, 34, angle), starColor, OverlayArt.INK);
        OverlayArt.text(graphics, state.headline(), ArenaTheme.LABEL_FONT.deriveFont(33f),
                OverlayArt.PAPER, 128, 219, 704, true);
        OverlayArt.text(graphics, state.subtitle(), ArenaTheme.LABEL_FONT.deriveFont(17f),
                ArenaTheme.HUD_TEXT, 128, 252, 704, true);
    }

    /**
     * 绘制双方胜场、胜场标记和本阶段的统计。
     * @param graphics 绘图上下文
     * @param state 结算状态
     */
    private void drawScoreboard(Graphics2D graphics, ResultOverlayState state) {
        OverlayArt.piece(graphics, SCORE_CARD, ArenaTheme.HUD_BACKGROUND, OverlayArt.INK);
        graphics.setColor(ArenaTheme.HUD_BORDER);
        graphics.draw(SCORE_CARD);
        OverlayArt.text(graphics, "蓝方", STATS_FONT, ArenaTheme.BLUE_PRIMARY, 263, 323, 144, true);
        OverlayArt.text(graphics, "红方", STATS_FONT, ArenaTheme.RED_PRIMARY, 553, 323, 144, true);

        Font scoreFont = ArenaTheme.MONO_FONT.deriveFont(55f);
        OverlayArt.text(graphics, Integer.toString(state.blueRoundsWon()), scoreFont,
                ArenaTheme.BLUE_PRIMARY, 263, 382, 144, true);
        OverlayArt.text(graphics, ":", scoreFont, ArenaTheme.HUD_TEXT, 456, 382, 48, true);
        OverlayArt.text(graphics, Integer.toString(state.redRoundsWon()), scoreFont,
                ArenaTheme.RED_PRIMARY, 553, 382, 144, true);
        drawPips(graphics, 335, state.blueRoundsWon(), ArenaTheme.BLUE_PRIMARY);
        drawPips(graphics, 625, state.redRoundsWon(), ArenaTheme.RED_PRIMARY);

        graphics.setColor(ArenaTheme.HUD_BORDER);
        graphics.drawLine(146, 427, 800, 427);
        String mapLabel = state.modeLabel() + " / 地图 " + state.mapName();
        OverlayArt.text(graphics, mapLabel, STATS_FONT, ArenaTheme.HUD_TEXT, 148, 460, 366, false);
        OverlayArt.text(graphics, "用时 " + OverlayArt.time(state.durationSeconds(), true),
                STATS_FONT, ArenaTheme.SPARK_AMBER, 520, 460, 130, true);
        OverlayArt.text(graphics, "命中 蓝" + state.blueHits() + " / 红" + state.redHits(),
                STATS_FONT, ArenaTheme.HUD_TEXT, 654, 460, 146, true);
    }

    /**
     * 绘制达到整场取胜所需的胜场标记。
     * @param graphics 绘图上下文
     * @param centerX 标记组的中心横坐标
     * @param roundsWon 已获胜回合数
     * @param color 阵营颜色
     */
    private void drawPips(Graphics2D graphics, int centerX, int roundsWon, Color color) {
        int spacing = 28;
        int startX = centerX - (GameConfig.ROUNDS_TO_WIN - 1) * spacing / 2;
        for (int index = 0; index < GameConfig.ROUNDS_TO_WIN; index++) {
            int x = startX + index * spacing;
            Shape pip = OverlayArt.polygon(x, 394, x + 9, 403, x, 412, x - 9, 403);
            graphics.setColor(index < roundsWon ? color : ArenaTheme.HUD_BORDER);
            graphics.fill(pip);
        }
    }

    /**
     * 计算指定结算选项的轮廓。
     * @param index 从零开始的选项索引
     * @return 飘带正面轮廓
     */
    private Shape actionShape(int index) {
        return OverlayArt.ribbonShape(124 + index * 241, 525 + index * 7, 227, 58);
    }
}
