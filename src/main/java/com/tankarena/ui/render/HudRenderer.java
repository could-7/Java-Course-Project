package com.tankarena.ui.render;

import com.tankarena.config.GameConfig;
import com.tankarena.config.Team;
import com.tankarena.ui.theme.ArenaTheme;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.util.Locale;

/** 绘制固定于窗口底部的战况栏。 */
public final class HudRenderer {
    /** 创建战况栏渲染器。 */
    public HudRenderer() {
    }

    /**
     * 绘制双方状态、比赛时钟和按键提示。
     * @param graphics 目标画布
     * @param hud 战况栏快照
     */
    public void render(Graphics2D graphics, HudVisualState hud) {
        Graphics2D bar = (Graphics2D) graphics.create(0, GameConfig.ARENA_HEIGHT,
                GameConfig.WINDOW_WIDTH, GameConfig.HUD_HEIGHT);
        try {
            bar.setPaint(new GradientPaint(0, 0, ArenaTheme.ARENA_BACKGROUND, 0, 27, ArenaTheme.HUD_BACKGROUND));
            bar.fillRect(0, 0, GameConfig.WINDOW_WIDTH, GameConfig.HUD_HEIGHT);
            bar.setColor(ArenaTheme.HUD_BORDER);
            bar.fillRect(0, 0, GameConfig.WINDOW_WIDTH, 1);
            bar.fillRect(283, 7, 1, 21);
            bar.fillRect(676, 7, 1, 21);
            bar.fillRect(0, 31, GameConfig.WINDOW_WIDTH, 1);

            paintTeam(bar, 16, Team.BLUE, "P1", hud.blueHealth(), hud.blueMaxHealth(), hud.blueShield(), hud.blueWins());
            paintTeam(bar, 692, Team.RED, "P2 / AI", hud.redHealth(), hud.redMaxHealth(), hud.redShield(), hud.redWins());

            bar.setFont(ArenaTheme.MONO_FONT.deriveFont(18f));
            bar.setColor(ArenaTheme.HUD_TEXT);
            drawCentered(bar, clock(hud.elapsedSeconds()), 480, 23);
            bar.setFont(ArenaTheme.LABEL_FONT);
            bar.setColor(ArenaTheme.MUTED_TEXT);
            bar.drawString(hud.modeName(), 302, 21);
            int roundWidth = bar.getFontMetrics().stringWidth(hud.roundLabel());
            bar.drawString(hud.roundLabel(), 658 - roundWidth, 21);

            bar.setFont(ArenaTheme.BODY_FONT.deriveFont(11f));
            bar.drawString("1–5 特效    SPACE 暂停 / 继续    R 重置    H 提示", 16, 44);
            String status = hud.paused() ? "已暂停" : hud.statusBanner();
            if (status != null && !status.isBlank()) {
                bar.setColor(hud.paused() ? ArenaTheme.SPARK_AMBER : ArenaTheme.HUD_TEXT);
                bar.drawString(status, 944 - bar.getFontMetrics().stringWidth(status), 44);
            }
        } finally {
            bar.dispose();
        }
    }

    /**
     * 绘制单方的阵营名、生命格、护盾数和胜场点。
     * @param graphics 战况栏局部画布
     * @param x 阵营区域的起始横坐标
     * @param team 阵营
     * @param label 操作方标签
     * @param health 当前生命值
     * @param maxHealth 最大生命值
     * @param shield 剩余护盾次数
     * @param wins 当前胜场数
     */
    private void paintTeam(Graphics2D graphics, int x, Team team, String label, int health,
            int maxHealth, int shield, int wins) {
        Color color = ArenaTheme.teamPrimary(team);
        graphics.setColor(color);
        graphics.fillRect(x, 8, 3, 17);
        graphics.setFont(ArenaTheme.LABEL_FONT);
        graphics.drawString(label + "  " + team.getDisplayName(), x + 10, 21);
        if (maxHealth > 0) {
            double cell = 65.0 / maxHealth;
            for (int index = 0; index < maxHealth; index++) {
                graphics.setColor(index < health ? color : ArenaTheme.HUD_BORDER);
                int left = x + 93 + (int) (index * cell);
                graphics.fillRect(left, 12, Math.max(1, (int) (cell * 0.84)), 8);
            }
        }
        graphics.setColor(shield > 0 ? ArenaTheme.SHIELD : ArenaTheme.MUTED_TEXT);
        graphics.setFont(ArenaTheme.BODY_FONT.deriveFont(11f));
        graphics.drawString("护盾 " + shield, x + 164, 20);
        for (int index = 0; index < GameConfig.ROUNDS_TO_WIN; index++) {
            graphics.setColor(index < wins ? color : ArenaTheme.HUD_BORDER);
            int center = x + 220 + index * 11;
            graphics.fill(RenderShapes.polygon(center, 12, center + 4, 16, center, 20, center - 4, 16));
        }
    }

    /**
     * 将累计秒数格式化为分钟、秒和毫秒。
     * @param seconds 累计秒数
     * @return 战况栏计时文本
     */
    private String clock(double seconds) {
        long milliseconds = Math.round(Math.max(0, seconds) * 1000);
        return String.format(Locale.ROOT, "%02d:%02d.%03d",
                milliseconds / 60000, milliseconds / 1000 % 60, milliseconds % 1000);
    }

    /**
     * 按指定中心对齐文本。
     * @param graphics 战况栏局部画布
     * @param text 待绘制文本
     * @param centerX 文字中心横坐标
     * @param baseline 文字基线纵坐标
     */
    private void drawCentered(Graphics2D graphics, String text, int centerX, int baseline) {
        graphics.drawString(text, centerX - graphics.getFontMetrics().stringWidth(text) / 2, baseline);
    }
}
