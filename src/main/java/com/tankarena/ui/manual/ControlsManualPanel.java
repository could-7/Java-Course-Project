package com.tankarena.ui.manual;

import com.tankarena.config.GameConfig;
import com.tankarena.config.PowerUpType;
import com.tankarena.math.Vector2D;
import com.tankarena.ui.render.PowerUpRenderer;
import com.tankarena.ui.render.PowerUpVisualState;
import com.tankarena.ui.theme.ArenaTheme;

import javax.swing.AbstractAction;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.TextAttribute;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.text.AttributedString;

/** 绘制双栏战术手册，并处理返回主菜单的键盘与鼠标操作。 */
public final class ControlsManualPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color INK = new Color(0x0A0A0D);
    private static final Color PAPER = new Color(0xF8FAFC);
    private static final Color CRIMSON = new Color(0xE60012);
    private static final Color RED = new Color(0xD90429);
    private static final Polygon BACK_BUTTON = new Polygon(
            new int[]{41, 338, 321, 29}, new int[]{579, 573, 621, 627}, 4);
    private static final double SHOT_PERIOD = 2.8;
    private static final Point2D[] SHOT_PATH = {
        new Point2D.Double(557, 283),
        new Point2D.Double(653, 219),
        new Point2D.Double(761, 291),
        new Point2D.Double(857, 227)
    };

    private final PowerUpRenderer powerUpRenderer = new PowerUpRenderer();
    private ManualListener listener;
    private double animationTime;
    private boolean backHovered;

    /** 创建可聚焦的手册，并注册键盘和鼠标导航。 */
    public ControlsManualPanel() {
        setPreferredSize(new Dimension(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT));
        setFocusable(true);
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "manualBack");
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "manualBack");
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "manualBack");
        getActionMap().put("manualBack", new AbstractAction() {
            /**
             * 处理离开手册的快捷键动作。
             * @param event Swing 动作事件
             */
            @Override
            public void actionPerformed(ActionEvent event) {
                requestBack();
            }
        });

        MouseAdapter mouse = new MouseAdapter() {
            /**
             * 更新返回按钮的悬停状态。
             * @param event 鼠标移动事件
             */
            @Override
            public void mouseMoved(MouseEvent event) {
                setBackHovered(hitsBackAtMouse(event));
            }

            /**
             * 鼠标离开面板后取消悬停高亮。
             * @param event 鼠标离开事件
             */
            @Override
            public void mouseExited(MouseEvent event) {
                setBackHovered(false);
            }

            /**
             * 鼠标左键点击返回按钮时通知监听器。
             * @param event 鼠标点击事件
             */
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getButton() == MouseEvent.BUTTON1 && hitsBackAtMouse(event)) {
                    requestBack();
                }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    /**
     * 设置负责处理返回导航的监听器。
     * @param listener 返回监听器，可为 {@code null}
     */
    public void setListener(ManualListener listener) {
        this.listener = listener;
    }

    /**
     * 推进跳弹演示的循环动画并请求重绘。
     * @param dt 本次步进的秒数，忽略非正数及非有限值
     */
    public void stepAnimation(double dt) {
        if (Double.isFinite(dt) && dt > 0) {
            animationTime = (animationTime + dt % SHOT_PERIOD) % SHOT_PERIOD;
            repaint();
        }
    }

    /**
     * 在固定大小的逻辑画布上绘制手册，也可用于离屏绘制。
     * @param graphics 原点位于逻辑画布左上角的画笔
     */
    public void renderScene(Graphics2D graphics) {
        Graphics2D canvas = (Graphics2D) graphics.create();
        try {
            ArenaTheme.applyHighQualityHints(canvas);
            canvas.clipRect(0, 0, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
            paintBackground(canvas);
            paintControls(canvas);
            paintRules(canvas);
            paintPowerUps(canvas);
            paintBackButton(canvas);
        } finally {
            canvas.dispose();
        }
    }

    /**
     * 判断逻辑画布上的坐标是否位于返回按钮内。
     * @param x 逻辑横坐标
     * @param y 逻辑纵坐标
     * @return 坐标位于按钮四边形内时为 {@code true}
     */
    public boolean hitsBackButton(int x, int y) {
        return BACK_BUTTON.contains(x, y);
    }

    /**
     * 将逻辑画布缩放至 Swing 面板的当前尺寸。
     * @param graphics Swing 提供的画笔
     */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D canvas = (Graphics2D) graphics.create();
        try {
            canvas.scale(getWidth() / (double) GameConfig.WINDOW_WIDTH,
                    getHeight() / (double) GameConfig.WINDOW_HEIGHT);
            renderScene(canvas);
        } finally {
            canvas.dispose();
        }
    }

    /**
     * 把鼠标坐标逆变换到绘制按钮时使用的逻辑画布。
     * @param event 鼠标事件
     * @return 鼠标位于按钮四边形内时为 {@code true}
     */
    private boolean hitsBackAtMouse(MouseEvent event) {
        return getWidth() > 0 && getHeight() > 0
                && BACK_BUTTON.contains(event.getX() * (double) GameConfig.WINDOW_WIDTH / getWidth(),
                        event.getY() * (double) GameConfig.WINDOW_HEIGHT / getHeight());
    }

    /**
     * 在悬停状态变化时更新光标与按钮外观。
     * @param hovered 鼠标是否位于返回按钮上
     */
    private void setBackHovered(boolean hovered) {
        if (backHovered != hovered) {
            backHovered = hovered;
            setCursor(Cursor.getPredefinedCursor(hovered ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            repaint();
        }
    }

    /** 向已安装的监听器发出返回请求。 */
    private void requestBack() {
        if (listener != null) {
            listener.onBackRequested();
        }
    }

    /**
     * 绘制墨色底板、斜切红带、半色调网点与双语标题。
     * @param canvas 逻辑画布
     */
    private void paintBackground(Graphics2D canvas) {
        canvas.setColor(INK);
        canvas.fillRect(0, 0, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
        canvas.setColor(RED);
        canvas.fillPolygon(new int[]{0, 960, 960, 0}, new int[]{116, 8, 105, 216}, 4);
        canvas.setColor(ArenaTheme.withAlpha(INK, 130));
        for (int y = 22; y < 208; y += 9) {
            for (int x = 0; x < GameConfig.WINDOW_WIDTH; x += 10) {
                int offset = (y / 9 % 2) * 5;
                canvas.fillOval(x + offset, y, 3, 3);
            }
        }

        Graphics2D title = (Graphics2D) canvas.create();
        try {
            title.translate(44, 35);
            title.rotate(Math.toRadians(-3));
            title.setColor(INK);
            title.fillPolygon(new int[]{6, 399, 374, -7}, new int[]{8, 8, 67, 67}, 4);
            title.setColor(PAPER);
            title.fillPolygon(new int[]{0, 393, 368, -13}, new int[]{0, 0, 59, 59}, 4);
            paintText(title, "FIELD MANUAL", 13, 43, 40, Font.BOLD | Font.ITALIC, INK);
            title.setColor(CRIMSON);
            title.fillPolygon(new int[]{15, 231, 220, 5}, new int[]{63, 63, 99, 99}, 4);
            paintText(title, "坦克战术手册", 29, 89, 21, Font.BOLD, PAPER);
        } finally {
            title.dispose();
        }
    }

    /**
     * 绘制左右栏通用的斜切卡片及其双语标题。
     * @param canvas 逻辑画布
     * @param x 左边界
     * @param y 上边界
     * @param width 卡片宽度
     * @param height 卡片高度
     * @param title 中文标题
     * @param subtitle 英文标题
     */
    private void paintCard(Graphics2D canvas, int x, int y, int width, int height,
            String title, String subtitle) {
        Polygon card = new Polygon(new int[]{x + 11, x + width, x + width - 11, x},
                new int[]{y, y, y + height, y + height}, 4);
        canvas.setColor(ArenaTheme.ARENA_BACKGROUND);
        canvas.fill(card);
        canvas.setColor(ArenaTheme.GRID_ACCENT);
        canvas.setStroke(new BasicStroke(1.5f));
        canvas.draw(card);
        canvas.setColor(CRIMSON);
        canvas.fillRect(x + 24, y + 16, 5, 19);
        paintText(canvas, title, x + 38, y + 32, 19, Font.BOLD, PAPER);
        int titleWidth = canvas.getFontMetrics().stringWidth(title);
        paintText(canvas, subtitle, x + 51 + titleWidth, y + 32, 14, Font.BOLD, ArenaTheme.MUTED_TEXT);
    }

    /**
     * 绘制双人键位和对局快捷键。
     * @param canvas 逻辑画布
     */
    private void paintControls(Graphics2D canvas) {
        paintCard(canvas, 30, 145, 420, 418, "操作指南", "CONTROLS");
        paintText(canvas, "1P 蓝方坦克", 55, 209, 18, Font.BOLD, ArenaTheme.BLUE_PRIMARY);
        paintMovementKeys(canvas, 55, 223, ArenaTheme.BLUE_PRIMARY, "W", "A", "S", "D");
        paintKey(canvas, 224, 247, 42, "J", ArenaTheme.BLUE_PRIMARY, true);
        paintText(canvas, "开火", 278, 269, 15, Font.PLAIN, PAPER);
        paintText(canvas, "八方向移动", 55, 307, 14, Font.PLAIN, ArenaTheme.MUTED_TEXT);

        paintText(canvas, "2P 红方坦克（双人同屏）", 55, 344, 18, Font.BOLD, ArenaTheme.RED_PRIMARY);
        paintMovementKeys(canvas, 55, 357, ArenaTheme.RED_PRIMARY, "↑", "←", "↓", "→");
        paintKey(canvas, 197, 381, 55, "ENTER", ArenaTheme.RED_PRIMARY, true);
        paintKey(canvas, 259, 381, 30, "0", ArenaTheme.RED_PRIMARY, true);
        paintKey(canvas, 296, 381, 28, "/", ArenaTheme.RED_PRIMARY, true);
        paintKey(canvas, 331, 381, 74, "R-SHIFT", ArenaTheme.RED_PRIMARY, true);
        paintText(canvas, "八方向移动", 55, 442, 14, Font.PLAIN, ArenaTheme.MUTED_TEXT);
        paintText(canvas, "开火任选其一 · 0 为小键盘键", 197, 442, 14, Font.PLAIN, PAPER);

        canvas.setColor(ArenaTheme.GRID_ACCENT);
        canvas.drawLine(55, 461, 414, 461);
        paintText(canvas, "对局快捷键", 55, 488, 16, Font.BOLD, PAPER);
        paintKey(canvas, 55, 502, 28, "P", ArenaTheme.MUTED_TEXT, false);
        paintKey(canvas, 89, 502, 44, "ESC", ArenaTheme.MUTED_TEXT, false);
        paintText(canvas, "暂停对局", 143, 523, 14, Font.PLAIN, PAPER);
        paintKey(canvas, 237, 502, 54, "1–4", ArenaTheme.MUTED_TEXT, false);
        paintText(canvas, "选择对应地图", 301, 523, 14, Font.PLAIN, PAPER);
    }

    /**
     * 按游戏键盘布局绘制四个方向键。
     * @param canvas 逻辑画布
     * @param x 左侧键帽的坐标
     * @param y 顶部键帽的坐标
     * @param color 阵营色
     * @param up 上方向键
     * @param left 左方向键
     * @param down 下方向键
     * @param right 右方向键
     */
    private void paintMovementKeys(Graphics2D canvas, int x, int y, Color color,
            String up, String left, String down, String right) {
        paintKey(canvas, x + 38, y, 32, up, color, false);
        paintKey(canvas, x, y + 34, 32, left, color, false);
        paintKey(canvas, x + 38, y + 34, 32, down, color, false);
        paintKey(canvas, x + 76, y + 34, 32, right, color, false);
    }

    /**
     * 绘制带暗面和居中字符的矢量键帽。
     * @param canvas 逻辑画布
     * @param x 键帽左边界
     * @param y 键帽上边界
     * @param width 键帽宽度
     * @param label 键名
     * @param color 键帽边框色
     * @param glow 是否绘制开火键光晕
     */
    private void paintKey(Graphics2D canvas, int x, int y, int width, String label,
            Color color, boolean glow) {
        if (glow) {
            canvas.setColor(ArenaTheme.withAlpha(color, 35));
            canvas.fillRoundRect(x - 3, y - 3, width + 6, 35, 9, 9);
        }
        canvas.setColor(INK);
        canvas.fillRoundRect(x, y + 3, width, 28, 6, 6);
        canvas.setColor(ArenaTheme.HUD_BACKGROUND);
        canvas.fillRoundRect(x, y, width, 27, 6, 6);
        canvas.setColor(color);
        canvas.setStroke(new BasicStroke(1.2f));
        canvas.drawRoundRect(x, y, width, 27, 6, 6);
        canvas.setFont(ArenaTheme.LABEL_FONT.deriveFont(label.length() == 1 ? 17f : 13f));
        canvas.drawString(label, x + (width - canvas.getFontMetrics().stringWidth(label)) / 2, y + 19);
    }

    /**
     * 绘制跳弹示意图和对局规格。
     * @param canvas 逻辑画布
     */
    private void paintRules(Graphics2D canvas) {
        paintCard(canvas, 468, 145, 464, 246, "跳弹与对局规则", "RICOCHET & RULES");
        paintRicochet(canvas);
        paintRule(canvas, "跳弹", 338, "炮弹撞墙镜面反射，最多 ", GameConfig.BULLET_MAX_BOUNCES + " 次",
                "，存活 ", (int) GameConfig.BULLET_MAX_LIFETIME_SECONDS + " 秒", "。");
        paintRule(canvas, "对局", 366, "初始生命 ", GameConfig.TANK_DEFAULT_HEALTH + " 点",
                "，三局两胜，先赢 ", GameConfig.ROUNDS_TO_WIN + " 局", "获胜。");
    }

    /**
     * 绘制一条带圆点标记的规则，并以粗体强调两个数值。
     * @param canvas 逻辑画布
     * @param label 规则类别
     * @param baseline 文字基线纵坐标
     * @param prefix 第一项数值前的文字
     * @param firstValue 第一项数值及单位
     * @param middle 两项数值之间的文字
     * @param secondValue 第二项数值及单位
     * @param suffix 第二项数值后的文字
     */
    private void paintRule(Graphics2D canvas, String label, int baseline, String prefix,
            String firstValue, String middle, String secondValue, String suffix) {
        canvas.setColor(ArenaTheme.BLUE_PRIMARY);
        canvas.fillOval(494, baseline - 8, 5, 5);
        paintText(canvas, label, 506, baseline, 15, Font.BOLD, ArenaTheme.BLUE_PRIMARY);

        int firstStart = prefix.length();
        int secondStart = firstStart + firstValue.length() + middle.length();
        AttributedString text = new AttributedString(prefix + firstValue + middle + secondValue + suffix);
        Font body = ArenaTheme.LABEL_FONT.deriveFont(Font.PLAIN, 15f);
        Font bold = body.deriveFont(Font.BOLD);
        text.addAttribute(TextAttribute.FONT, body);
        text.addAttribute(TextAttribute.FONT, bold, firstStart, firstStart + firstValue.length());
        text.addAttribute(TextAttribute.FONT, bold, secondStart, secondStart + secondValue.length());
        canvas.setColor(PAPER);
        canvas.drawString(text.getIterator(), 554, baseline);
    }

    /**
     * 绘制两次反射的等角弹道、墙面和沿折线飞行的炮弹。
     * @param canvas 逻辑画布
     */
    private void paintRicochet(Graphics2D canvas) {
        canvas.setColor(ArenaTheme.HUD_BACKGROUND);
        canvas.fillRect(493, 191, 415, 125);
        canvas.setColor(ArenaTheme.GRID_LINE);
        canvas.setStroke(new BasicStroke(1f));
        for (int x = 509; x < 908; x += 16) {
            canvas.drawLine(x, 191, x, 315);
        }
        for (int y = 207; y < 316; y += 16) {
            canvas.drawLine(493, y, 907, y);
        }
        paintWall(canvas, 610, 197);
        paintWall(canvas, 718, 295);
        paintTank(canvas);

        Path2D trail = new Path2D.Double();
        trail.moveTo(SHOT_PATH[0].getX(), SHOT_PATH[0].getY());
        double trailLength = 0;
        for (int index = 1; index < SHOT_PATH.length; index++) {
            trail.lineTo(SHOT_PATH[index].getX(), SHOT_PATH[index].getY());
            trailLength += SHOT_PATH[index - 1].distance(SHOT_PATH[index]);
        }
        canvas.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        canvas.setColor(ArenaTheme.withAlpha(ArenaTheme.BLUE_PRIMARY, 42));
        canvas.draw(trail);
        canvas.setStroke(new BasicStroke(1.5f));
        canvas.setColor(ArenaTheme.BLUE_PRIMARY);
        canvas.draw(trail);

        // 按各段实际长度分配飞行时间，保持过反射点前后的速度一致。
        double distance = animationTime / SHOT_PERIOD * trailLength;
        double firstBounce = SHOT_PATH[0].distance(SHOT_PATH[1]);
        double secondBounce = firstBounce + SHOT_PATH[1].distance(SHOT_PATH[2]);
        paintReflection(canvas, SHOT_PATH[1], 1, Math.abs(distance - firstBounce));
        paintReflection(canvas, SHOT_PATH[2], -1, Math.abs(distance - secondBounce));
        for (int index = 1; index < SHOT_PATH.length; index++) {
            Point2D start = SHOT_PATH[index - 1];
            Point2D end = SHOT_PATH[index];
            double segmentLength = start.distance(end);
            if (distance <= segmentLength) {
                double progress = distance / segmentLength;
                paintBullet(canvas, start.getX() + (end.getX() - start.getX()) * progress,
                        start.getY() + (end.getY() - start.getY()) * progress);
                break;
            }
            distance -= segmentLength;
        }
    }

    /**
     * 绘制具有投影、正面与顶部高光的示意墙体。
     * @param canvas 逻辑画布
     * @param x 墙面左边界
     * @param y 墙面顶部坐标
     */
    private void paintWall(Graphics2D canvas, int x, int y) {
        canvas.setColor(ArenaTheme.WALL_SHADOW);
        canvas.fillRect(x + 4, y + 3, 91, 18);
        canvas.setColor(ArenaTheme.WALL_FACE);
        canvas.fillRect(x, y + 4, 86, 13);
        canvas.setColor(ArenaTheme.WALL_HIGHLIGHT);
        canvas.fillPolygon(new int[]{x, x + 6, x + 92, x + 86},
                new int[]{y + 4, y, y, y + 4}, 4);
        canvas.setColor(ArenaTheme.WALL_BEVEL);
        canvas.fillPolygon(new int[]{x + 86, x + 92, x + 92, x + 86},
                new int[]{y + 4, y, y + 13, y + 17}, 4);
    }

    /**
     * 绘制朝向第一段弹道的蓝方示意坦克。
     * @param canvas 逻辑画布
     */
    private void paintTank(Graphics2D canvas) {
        Graphics2D tank = (Graphics2D) canvas.create();
        try {
            tank.translate(535, 298);
            tank.rotate(-Math.atan2(2, 3));
            tank.setColor(INK);
            tank.fillRoundRect(-17, -13, 32, 8, 4, 4);
            tank.fillRoundRect(-17, 5, 32, 8, 4, 4);
            tank.setColor(ArenaTheme.BLUE_TRIM);
            tank.fillRoundRect(-14, -9, 27, 18, 5, 5);
            tank.setColor(ArenaTheme.BLUE_PRIMARY);
            tank.fillRoundRect(-5, -6, 13, 12, 6, 6);
            tank.fillRect(4, -2, 20, 4);
            tank.setColor(ArenaTheme.BLUE_HIGHLIGHT);
            tank.fillRect(19, -3, 5, 6);
        } finally {
            tank.dispose();
        }
    }

    /**
     * 在反射点绘制法线、角度刻线以及炮弹经过时变亮的火花。
     * @param canvas 逻辑画布
     * @param point 反射点坐标
     * @param direction 法线朝向，下为 1，上为 -1
     * @param distance 炮弹距反射点的弹道距离
     */
    private void paintReflection(Graphics2D canvas, Point2D point, int direction, double distance) {
        double x = point.getX();
        double y = point.getY();
        canvas.setColor(ArenaTheme.MUTED_TEXT);
        canvas.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10f, new float[]{3f, 3f}, 0f));
        canvas.draw(new Line2D.Double(x, y, x, y + direction * 27));
        canvas.setStroke(new BasicStroke(1f));
        // 两段弹道关于墙面法线对称，弧线分别标出入射角和反射角。
        int normalAngle = direction == 1 ? 270 : 90;
        double angle = Math.toDegrees(Math.atan2(3, 2));
        canvas.draw(new Arc2D.Double(x - 17, y - 17, 34, 34, normalAngle - angle, angle, Arc2D.OPEN));
        canvas.draw(new Arc2D.Double(x - 20, y - 20, 40, 40, normalAngle, angle, Arc2D.OPEN));
        int alpha = 115 + (int) (140 * Math.max(0, 1 - distance / 32));
        canvas.setColor(ArenaTheme.withAlpha(ArenaTheme.SPARK_AMBER, alpha));
        canvas.fill(new Ellipse2D.Double(x - 2, y - 2, 4, 4));
        canvas.draw(new Line2D.Double(x - 4, y + direction * 3, x - 10, y + direction * 6));
        canvas.draw(new Line2D.Double(x + 4, y + direction * 3, x + 10, y + direction * 6));
    }

    /**
     * 绘制飞行炮弹的青色光晕和亮芯。
     * @param canvas 逻辑画布
     * @param x 炮弹中心横坐标
     * @param y 炮弹中心纵坐标
     */
    private void paintBullet(Graphics2D canvas, double x, double y) {
        canvas.setColor(ArenaTheme.withAlpha(ArenaTheme.BLUE_BULLET_GLOW, 65));
        canvas.fill(new Ellipse2D.Double(x - 9, y - 9, 18, 18));
        canvas.setColor(ArenaTheme.BLUE_BULLET_GLOW);
        canvas.fill(new Ellipse2D.Double(x - 5, y - 5, 10, 10));
        canvas.setColor(ArenaTheme.BULLET_CORE);
        canvas.fill(new Ellipse2D.Double(x - 2, y - 2, 4, 4));
    }

    /**
     * 绘制护盾、加速和散射的徽章与效果说明。
     * @param canvas 逻辑画布
     */
    private void paintPowerUps(Graphics2D canvas) {
        paintCard(canvas, 468, 402, 464, 161, "战场道具", "POWER-UPS");
        paintPowerUp(canvas, 501, PowerUpType.SHIELD, "SHIELD", "抵挡 1 次伤害");
        int speedBonus = (int) Math.round((GameConfig.SPEED_BOOST_MULTIPLIER - 1) * 100);
        paintPowerUp(canvas, 635, PowerUpType.SPEED_BOOST, "SPEED",
                "移速 +" + speedBonus + "% · " + (int) GameConfig.SPEED_BOOST_DURATION_SECONDS + " 秒");
        paintPowerUp(canvas, 769, PowerUpType.TRIPLE_SHOT, "TRIPLE",
                "下 " + GameConfig.TRIPLE_SHOT_AMMO_COUNT + " 次开火");
        paintText(canvas, "每次发射 3 枚散射弹", 769, 546, 13, Font.PLAIN, PAPER);
    }

    /**
     * 使用战场道具渲染器绘制静态矢量徽章及说明。
     * @param canvas 逻辑画布
     * @param x 栏目的左边界
     * @param type 道具类型
     * @param englishName 道具英文名称
     * @param detail 道具效果说明
     */
    private void paintPowerUp(Graphics2D canvas, int x, PowerUpType type, String englishName,
            String detail) {
        powerUpRenderer.render(canvas, new PowerUpVisualState(type.name(), type, Vector2D.of(x + 18, 472), 0));
        paintText(canvas, type.getDisplayName(), x + 43, 468, 15, Font.BOLD, ArenaTheme.powerUpColor(type));
        paintText(canvas, englishName, x + 43, 486, 12, Font.BOLD, ArenaTheme.MUTED_TEXT);
        paintText(canvas, detail, x, 525, 13, Font.PLAIN, PAPER);
    }

    /**
     * 绘制使用同一个四边形进行点击判定的返回按钮。
     * @param canvas 逻辑画布
     */
    private void paintBackButton(Graphics2D canvas) {
        canvas.setColor(ArenaTheme.GRID_LINE);
        canvas.fillRect(0, 584, GameConfig.WINDOW_WIDTH, 49);
        canvas.setColor(backHovered ? PAPER : CRIMSON);
        canvas.fill(BACK_BUTTON);
        Color textColor = backHovered ? INK : PAPER;
        paintText(canvas, "‹", 51, 612, 30, Font.BOLD, textColor);
        paintText(canvas, "返回主菜单", 83, 608, 20, Font.BOLD, textColor);
        paintText(canvas, "[ESC / ENTER]", 197, 607, 14, Font.BOLD, textColor);
    }

    /**
     * 按指定基线绘制文本，沿用战场主题的字体。
     * @param canvas 逻辑画布
     * @param text 文本内容
     * @param x 文本起点横坐标
     * @param baseline 文字基线纵坐标
     * @param size 字号
     * @param style 字体样式
     * @param color 文本颜色
     */
    private void paintText(Graphics2D canvas, String text, int x, int baseline, int size,
            int style, Color color) {
        canvas.setFont(ArenaTheme.LABEL_FONT.deriveFont(style, (float) size));
        canvas.setColor(color);
        canvas.drawString(text, x, baseline);
    }
}
