package com.tankarena.ui.theme;

import com.tankarena.config.PowerUpType;
import com.tankarena.config.Team;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

/** 集中管理战场配色、字体与 Java2D 绘制质量。 */
public final class ArenaTheme {
    public static final Color ARENA_BACKGROUND = new Color(0x131B24);
    public static final Color GRID_LINE = new Color(0x1E2B38);
    public static final Color GRID_ACCENT = new Color(0x283A4C);
    public static final Color PERIMETER = new Color(0x2A4A66);
    public static final Color WALL_FACE = new Color(0x4F5D6B);
    public static final Color WALL_HIGHLIGHT = new Color(0x6C7C8C);
    public static final Color WALL_BEVEL = new Color(0x2E3842);
    public static final Color WALL_SHADOW = new Color(0, 0, 0, 115);
    public static final Color BLUE_PRIMARY = new Color(0x4FC3F7);
    public static final Color BLUE_HIGHLIGHT = new Color(0xB3E5FC);
    public static final Color BLUE_TRIM = new Color(0x1B4965);
    public static final Color RED_PRIMARY = new Color(0xFF6E5A);
    public static final Color RED_HIGHLIGHT = new Color(0xFFCCBC);
    public static final Color RED_TRIM = new Color(0x6E251D);
    public static final Color BLUE_BULLET_GLOW = new Color(0x5CE1FF);
    public static final Color RED_BULLET_GLOW = new Color(0xFF8A65);
    public static final Color BULLET_CORE = Color.WHITE;
    public static final Color SHIELD = new Color(0x38BDF8);
    public static final Color SPEED_BOOST = new Color(0xFBBF24);
    public static final Color TRIPLE_SHOT = new Color(0xF43F5E);
    public static final Color TRIPLE_SHOT_ACCENT = new Color(0xEC4899);
    public static final Color HUD_BACKGROUND = new Color(0x0D131A);
    public static final Color HUD_BORDER = new Color(0x243447);
    public static final Color HUD_TEXT = new Color(0xE2E8F0);
    public static final Color MUTED_TEXT = new Color(0x94A3B8);
    public static final Color FLASH_WHITE = Color.WHITE;
    public static final Color SPARK_AMBER = new Color(0xFFD166);
    public static final Color IMPACT_MAGENTA = new Color(0xFF4D8D);
    public static final Color SMOKE_LIGHT = new Color(0xE2E8F0);
    public static final Color SMOKE_SHADOW = new Color(0x64748B);

    public static final Font BODY_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    public static final Font LABEL_FONT = new Font(Font.DIALOG, Font.BOLD, 12);
    public static final Font MONO_FONT = new Font(Font.MONOSPACED, Font.BOLD, 12);

    /** 禁止实例化主题工具类。 */
    private ArenaTheme() {
    }

    /**
     * 开启适合矢量轮廓与文字的高质量绘制选项。
     * @param graphics 目标画布
     */
    public static void applyHighQualityHints(Graphics2D graphics) {
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    /**
     * 获取阵营主色。
     * @param team 阵营
     * @return 阵营主色
     */
    public static Color teamPrimary(Team team) {
        return team == Team.RED ? RED_PRIMARY : BLUE_PRIMARY;
    }

    /**
     * 获取阵营高光。
     * @param team 阵营
     * @return 阵营高光色
     */
    public static Color teamHighlight(Team team) {
        return team == Team.RED ? RED_HIGHLIGHT : BLUE_HIGHLIGHT;
    }

    /**
     * 获取阵营暗色装甲饰边。
     * @param team 阵营
     * @return 阵营暗色
     */
    public static Color teamTrim(Team team) {
        return team == Team.RED ? RED_TRIM : BLUE_TRIM;
    }

    /**
     * 获取炮弹光晕颜色。
     * @param team 炮弹阵营
     * @return 阵营弹道光晕色
     */
    public static Color teamBulletGlow(Team team) {
        return team == Team.RED ? RED_BULLET_GLOW : BLUE_BULLET_GLOW;
    }

    /**
     * 获取道具的识别色。
     * @param type 道具类型
     * @return 道具颜色，类型缺失时使用闪光白
     */
    public static Color powerUpColor(PowerUpType type) {
        if (type == null) {
            return FLASH_WHITE;
        }
        return switch (type) {
            case SHIELD -> SHIELD;
            case SPEED_BOOST -> SPEED_BOOST;
            case TRIPLE_SHOT -> TRIPLE_SHOT;
        };
    }

    /**
     * 生成可旋转的 Gemini 四角星徽几何轮廓，用作界面彩蛋装饰。
     *
     * @param centerX 中心横坐标
     * @param centerY 中心纵坐标
     * @param radius 外顶点半径
     * @param angle 旋转角度，单位为弧度
     * @return 闭合的四向内凹曲线星徽轮廓
     */
    public static Shape createGeminiSparkle(double centerX, double centerY, double radius, double angle) {
        double control = radius * 0.16;
        Path2D path = new Path2D.Double();
        path.moveTo(0, -radius);
        path.curveTo(0, -control, control, 0, radius, 0);
        path.curveTo(control, 0, 0, control, 0, radius);
        path.curveTo(0, control, -control, 0, -radius, 0);
        path.curveTo(-control, 0, 0, -control, 0, -radius);
        path.closePath();

        AffineTransform transform = new AffineTransform();
        transform.translate(centerX, centerY);
        transform.rotate(angle);
        return transform.createTransformedShape(path);
    }

    /**
     * 为既有颜色指定透明度。
     * @param color 基础颜色
     * @param alpha 透明度，范围为 0 到 255
     * @return 保留原始 RGB 的新颜色
     * @throws IllegalArgumentException 透明度超出范围
     */
    public static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }
}
