package com.tankarena.ui.render;

import com.tankarena.config.GameConfig;
import com.tankarena.ui.theme.ArenaTheme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

/** 将坦克的车体、炮塔和状态指示绘制为相互独立的图层。 */
public final class TankRenderer {
    private static final double RING_RADIUS = GameConfig.TANK_RADIUS + 9;
    private static final Path2D HULL = RenderShapes.polygon(-10, -12, 11, -12, 17, -6, 17, 6,
            11, 12, -10, 12, -16, 6, -16, -6);
    private static final Path2D TURRET = RenderShapes.polygon(-8, -5, -4, -9, 6, -9, 11, -4,
            11, 4, 6, 9, -4, 9, -8, 5);

    /** 创建坦克渲染器。 */
    public TankRenderer() {
    }

    /**
     * 绘制活动坦克及其战术标识。
     * @param graphics 目标画布
     * @param tank 坦克快照
     */
    public void render(Graphics2D graphics, TankVisualState tank) {
        if (!tank.active()) {
            return;
        }
        Graphics2D layer = (Graphics2D) graphics.create();
        try {
            layer.translate(tank.position().getX(), tank.position().getY());
            paintRing(layer, tank);
            paintHull(layer, tank);
            paintTurret(layer, tank);
            paintStatus(layer, tank);
        } finally {
            layer.dispose();
        }
    }

    /**
     * 绘制分段战术环与护盾六边形。
     * @param graphics 坦克局部画布
     * @param tank 坦克快照
     */
    private void paintRing(Graphics2D graphics, TankVisualState tank) {
        Color primary = ArenaTheme.teamPrimary(tank.team());
        graphics.setColor(ArenaTheme.withAlpha(primary, 122));
        graphics.setStroke(new BasicStroke(1.1f));
        for (int angle = 14; angle < 360; angle += 90) {
            graphics.draw(new Arc2D.Double(-RING_RADIUS, -RING_RADIUS, 2 * RING_RADIUS,
                    2 * RING_RADIUS, angle, 62, Arc2D.OPEN));
        }
        if (tank.shieldCharges() > 0) {
            Path2D shield = RenderShapes.polygon(-31, 0, -16, -27, 16, -27, 31, 0, 16, 27, -16, 27);
            graphics.setColor(ArenaTheme.withAlpha(ArenaTheme.SHIELD, 37));
            graphics.fill(shield);
            graphics.setColor(ArenaTheme.withAlpha(ArenaTheme.SHIELD, 208));
            graphics.setStroke(new BasicStroke(1.4f));
            graphics.draw(shield);
            graphics.setColor(ArenaTheme.BLUE_HIGHLIGHT);
            graphics.draw(RenderShapes.line(-31, 0, -27, -7));
            graphics.draw(RenderShapes.line(27, 7, 31, 0));
        }
    }

    /**
     * 以车体角度绘制履带、倒角装甲与加速尾标。
     * @param graphics 坦克局部画布
     * @param tank 坦克快照
     */
    private void paintHull(Graphics2D graphics, TankVisualState tank) {
        Graphics2D hull = (Graphics2D) graphics.create();
        try {
            hull.rotate(tank.hullAngle());
            Color trim = ArenaTheme.teamTrim(tank.team());
            Color primary = ArenaTheme.teamPrimary(tank.team());
            Color highlight = ArenaTheme.teamHighlight(tank.team());
            boolean hit = tank.hitFlashProgress() > 0;
            if (tank.hasSpeedBoost()) {
                for (int index = 0; index < 3; index++) {
                    double x = -24 - index * 6;
                    hull.setColor(ArenaTheme.withAlpha(ArenaTheme.SPEED_BOOST, 220 - index * 56));
                    hull.setStroke(new BasicStroke(2));
                    hull.draw(RenderShapes.line(x - 5, -8, x, 0, x - 5, 8));
                }
            }
            for (int treadY : new int[]{-16, 9}) {
                hull.setColor(hit ? ArenaTheme.FLASH_WHITE : ArenaTheme.HUD_BACKGROUND);
                hull.fill(new RoundRectangle2D.Double(-17, treadY, 33, 7, 4, 4));
                hull.setColor(trim);
                hull.setStroke(new BasicStroke(1.4f));
                double phase = tank.treadPhase() - Math.floor(tank.treadPhase() / 4) * 4;
                for (double x = -15 + phase; x < 14; x += 4) {
                    hull.draw(new Line2D.Double(x, treadY + 1, x - 1, treadY + 6));
                }
            }
            hull.setColor(trim);
            hull.translate(0, 2);
            hull.fill(HULL);
            hull.translate(0, -2);
            hull.setColor(hit ? ArenaTheme.FLASH_WHITE : primary);
            hull.fill(HULL);
            if (!hit) {
                hull.setColor(highlight);
                hull.setStroke(new BasicStroke(1.3f));
                hull.draw(RenderShapes.line(-15, -5, -10, -12, 11, -12, 17, -6));
                hull.setColor(trim);
                hull.draw(RenderShapes.line(-15, 5, -10, 11, 11, 11, 17, 5));
                hull.draw(RenderShapes.line(-11, -5, -9, -7, -5, -7));
                hull.draw(RenderShapes.line(-11, 5, -9, 7, -5, 7));
            }
        } finally {
            hull.dispose();
        }
    }

    /**
     * 以炮塔角度绘制炮管、后坐位移和散射弹药高光。
     * @param graphics 坦克局部画布
     * @param tank 坦克快照
     */
    private void paintTurret(Graphics2D graphics, TankVisualState tank) {
        Graphics2D turret = (Graphics2D) graphics.create();
        try {
            turret.rotate(tank.turretAngle());
            Color trim = ArenaTheme.teamTrim(tank.team());
            Color highlight = ArenaTheme.teamHighlight(tank.team());
            boolean hit = tank.hitFlashProgress() > 0;
            double recoil = Math.max(0, Math.min(6, tank.recoilOffset()));
            double muzzle = 27 - recoil;
            if (tank.tripleShotAmmo() > 0) {
                RenderShapes.glow(turret, muzzle, 0, 12, ArenaTheme.TRIPLE_SHOT_ACCENT, 185);
            }
            turret.setColor(hit ? ArenaTheme.FLASH_WHITE : trim);
            turret.fill(new Rectangle2D.Double(4 - recoil, -3.5, 24, 7));
            turret.setColor(hit ? ArenaTheme.FLASH_WHITE : highlight);
            turret.fill(new Rectangle2D.Double(5 - recoil, -2.5, 22, 2.6));
            if (tank.tripleShotAmmo() > 0) {
                turret.setColor(ArenaTheme.TRIPLE_SHOT_ACCENT);
                turret.fill(new Rectangle2D.Double(muzzle - 2.5, -4, 3, 8));
            }
            turret.setColor(hit ? ArenaTheme.FLASH_WHITE : trim);
            turret.fill(TURRET);
            if (!hit) {
                turret.setColor(highlight);
                turret.setStroke(new BasicStroke(1.3f));
                turret.draw(RenderShapes.line(-8, -5, -4, -9, 6, -9, 11, -4));
                turret.draw(new Ellipse2D.Double(-4, -3.5, 7, 7));
            }
        } finally {
            turret.dispose();
        }
    }

    /**
     * 在屏幕朝向中绘制生命格和可选的人机难度标签。
     * @param graphics 坦克局部画布
     * @param tank 坦克快照
     */
    private void paintStatus(Graphics2D graphics, TankVisualState tank) {
        int count = Math.max(0, tank.maxHealth());
        if (count > 0) {
            double unit = 32.0 / count;
            for (int index = 0; index < count; index++) {
                graphics.setColor(index < tank.health() ? ArenaTheme.teamPrimary(tank.team()) : ArenaTheme.HUD_BORDER);
                graphics.fill(new Rectangle2D.Double(-16 + index * unit, -34, unit * 0.84, 3));
            }
        }
        if (tank.aiDifficulty() != null) {
            String difficulty = tank.aiDifficulty().name();
            graphics.setFont(ArenaTheme.MONO_FONT.deriveFont(9f));
            int width = graphics.getFontMetrics().stringWidth(difficulty);
            graphics.setColor(ArenaTheme.HUD_BACKGROUND);
            graphics.fillRoundRect(-width / 2 - 4, 28, width + 8, 13, 5, 5);
            graphics.setColor(ArenaTheme.teamHighlight(tank.team()));
            graphics.drawString(difficulty, -width / 2, 38);
        }
    }
}
