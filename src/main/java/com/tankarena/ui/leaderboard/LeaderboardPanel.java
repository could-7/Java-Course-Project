package com.tankarena.ui.leaderboard;

import com.tankarena.config.GameConfig;
import com.tankarena.config.GameMode;
import com.tankarena.storage.ScoreRecord;
import com.tankarena.ui.theme.ArenaTheme;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Shape;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** 绘制对战排行榜，支持按模式筛选和返回主菜单。 */
public final class LeaderboardPanel extends JPanel {
    private static final int WIDTH = GameConfig.WINDOW_WIDTH;
    private static final int HEIGHT = GameConfig.WINDOW_HEIGHT;
    private static final int MAX_VISIBLE_ROWS = 8;
    private static final int ROW_HEIGHT = 34;
    private static final double STAR_PERIOD_SECONDS = 5.0;
    private static final Color INK = new Color(0x0A0A0D);
    private static final Color PAPER = new Color(0xF8FAFC);
    private static final Color CRIMSON = new Color(0xE60012);
    private static final Color RED = new Color(0xD90429);
    private static final Color SILVER = new Color(0xE2E8F0);
    private static final Color BRONZE = new Color(0xFB923C);
    private static final Color TABLE_FACE = new Color(0x171820);
    private static final Color ALTERNATE_ROW = new Color(0x22232D);
    private static final Color[] PODIUM_COLORS = {ArenaTheme.SPARK_AMBER, SILVER, BRONZE};
    private static final GameMode[] FILTERS = {
        null, GameMode.PVE_ONE_VS_ONE, GameMode.PVE_ONE_VS_MANY, GameMode.PVP_LOCAL
    };
    private static final String[] FILTER_LABELS = {"全部 (ALL)", "1v1 人机", "1v多 人机", "双人同屏"};
    private static final String[] COLUMN_LABELS = {"排名", "玩家 / 模式", "地图 / 难度", "胜方", "比分", "用时", "记录时间"};
    private static final int[] COLUMN_X = {77, 145, 340, 526, 603, 676, 781};
    private static final Polygon BACK_BUTTON = slant(610, 565, 286, 50, 15);
    private static final Font TITLE_FONT = ArenaTheme.LABEL_FONT.deriveFont(Font.BOLD | Font.ITALIC, 53f);
    private static final Font LABEL_FONT = ArenaTheme.LABEL_FONT.deriveFont(16f);
    private static final Font BODY_FONT = ArenaTheme.BODY_FONT.deriveFont(14f);
    private static final Font DETAIL_FONT = ArenaTheme.BODY_FONT.deriveFont(12f);
    private static final Font NUMBER_FONT = ArenaTheme.MONO_FONT.deriveFont(14f);

    private final Timer animationTimer = new Timer(33, event -> {
        if (isShowing()) {
            stepAnimation(0.033);
        }
    });
    private List<ScoreRecord> records = List.of();
    private List<ScoreRecord> filteredRecords = List.of();
    private LeaderboardListener listener;
    private int activeFilterIndex;
    private double starAngle;

    /** 创建支持键盘和鼠标操作的排行榜面板。 */
    public LeaderboardPanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);
        bindAction("previousFilter", () -> cycleFilter(-1), "A", "LEFT");
        bindAction("nextFilter", () -> cycleFilter(1), "D", "RIGHT");
        bindAction("back", this::requestBack, "ENTER", "ESCAPE");
        addMouseListener(new MouseAdapter() {
            /**
             * 响应左键点击，并将窗口坐标转换为排行榜逻辑坐标。
             * @param event 鼠标事件
             */
            @Override
            public void mouseClicked(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event)) {
                    requestFocusInWindow();
                    handleClick(event.getX() * (double) WIDTH / getWidth(),
                            event.getY() * (double) HEIGHT / getHeight());
                }
            }
        });
    }

    /**
     * 设置返回请求的监听器。
     * @param listener 导航监听器，传空时取消监听
     */
    public void setListener(LeaderboardListener listener) {
        this.listener = listener;
    }

    /**
     * 复制并按排名顺序保存新的战绩列表。
     * @param records 要显示的战绩
     * @throws NullPointerException 战绩列表或列表元素为空引用
     */
    public void setRecords(List<ScoreRecord> records) {
        this.records = List.copyOf(records).stream().sorted(ScoreRecord.RANKING_ORDER).toList();
        refreshFilteredRecords();
    }

    /**
     * 切换排行榜的模式筛选。
     * @param filter 要显示的对战模式，传空时显示全部模式
     */
    public void setActiveFilter(GameMode filter) {
        activeFilterIndex = Arrays.asList(FILTERS).indexOf(filter);
        refreshFilteredRecords();
    }

    /**
     * 获取当前的模式筛选条件。
     * @return 对战模式，显示全部时返回空
     */
    public GameMode getActiveFilter() {
        return FILTERS[activeFilterIndex];
    }

    /**
     * 获取符合当前筛选条件的全部战绩。
     * @return 按排名排列的不可修改列表
     */
    public List<ScoreRecord> getFilteredRecords() {
        return filteredRecords;
    }

    /**
     * 按经过的时间更新标题星形的角度。
     * @param dt 距上次更新经过的秒数，无效或非正值会被忽略
     */
    public void stepAnimation(double dt) {
        if (Double.isFinite(dt) && dt > 0) {
            double fullTurn = 2.0 * Math.PI;
            starAngle = (starAngle + (dt % STAR_PERIOD_SECONDS) / STAR_PERIOD_SECONDS * fullTurn) % fullTurn;
            repaint();
        }
    }

    /** 面板加入显示层级时启动标题动画。 */
    @Override
    public void addNotify() {
        super.addNotify();
        animationTimer.start();
    }

    /** 面板移出显示层级时停止标题动画。 */
    @Override
    public void removeNotify() {
        animationTimer.stop();
        super.removeNotify();
    }

    /**
     * 将逻辑场景缩放到当前面板尺寸并绘制。
     * @param graphics Swing 提供的绘图上下文
     */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D canvas = (Graphics2D) graphics.create();
        try {
            canvas.scale(getWidth() / (double) WIDTH, getHeight() / (double) HEIGHT);
            renderScene(canvas);
        } finally {
            canvas.dispose();
        }
    }

    /**
     * 从画布原点绘制完整的逻辑场景，供面板与离屏渲染共用。
     * @param graphics 目标绘图上下文
     */
    public void renderScene(Graphics2D graphics) {
        Graphics2D canvas = (Graphics2D) graphics.create();
        try {
            ArenaTheme.applyHighQualityHints(canvas);
            drawBackground(canvas);
            drawTitle(canvas);
            drawFilters(canvas);
            drawTable(canvas);
            canvas.setColor(INK);
            canvas.fill(slant(614, 570, 286, 50, 15));
            canvas.setColor(PAPER);
            canvas.fill(BACK_BUTTON);
            String backLabel = "返回主菜单 [ESC / ENTER]";
            int backWidth = canvas.getFontMetrics(LABEL_FONT).stringWidth(backLabel);
            drawText(canvas, backLabel, 610 + (286 - backWidth) / 2, 596, LABEL_FONT, INK);
        } finally {
            canvas.dispose();
        }
    }

    /** 按当前模式重新计算可见战绩并请求重绘。 */
    private void refreshFilteredRecords() {
        GameMode filter = getActiveFilter();
        filteredRecords = filter == null ? records
                : records.stream().filter(record -> record.getMode() == filter).toList();
        repaint();
    }

    /**
     * 循环切换到相邻筛选项。
     * @param direction 移动方向，向左为负，向右为正
     */
    private void cycleFilter(int direction) {
        setActiveFilter(FILTERS[Math.floorMod(activeFilterIndex + direction, FILTERS.length)]);
    }

    /** 通知监听器返回主菜单。 */
    private void requestBack() {
        if (listener != null) {
            listener.onBackRequested();
        }
    }

    /**
     * 绑定面板显示期间可用的键盘操作。
     * @param name 操作名称
     * @param command 按键触发的操作
     * @param keys 映射到该操作的按键名称
     */
    private void bindAction(String name, Runnable command, String... keys) {
        for (String key : keys) {
            getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), name);
        }
        getActionMap().put(name, new AbstractAction() {
            /**
             * 执行已绑定的键盘操作。
             * @param event 键盘绑定产生的操作事件
             */
            @Override
            public void actionPerformed(ActionEvent event) {
                command.run();
            }
        });
    }

    /**
     * 根据逻辑坐标触发对应的筛选或导航操作。
     * @param x 点击位置的横坐标
     * @param y 点击位置的纵坐标
     */
    private void handleClick(double x, double y) {
        if (BACK_BUTTON.contains(x, y)) {
            requestBack();
            return;
        }
        for (int index = 0; index < FILTERS.length; index++) {
            if (filterTab(index).contains(x, y)) {
                setActiveFilter(FILTERS[index]);
                return;
            }
        }
    }

    /**
     * 绘制斜切色块和错位排列的半色调圆点。
     * @param canvas 逻辑场景的画布
     */
    private void drawBackground(Graphics2D canvas) {
        canvas.setColor(INK);
        canvas.fillRect(0, 0, WIDTH, HEIGHT);
        canvas.setColor(RED);
        canvas.fillPolygon(new int[]{478, WIDTH, WIDTH, 122}, new int[]{0, 0, HEIGHT, HEIGHT}, 4);
        canvas.setColor(CRIMSON);
        canvas.fillPolygon(new int[]{699, WIDTH, WIDTH, 458}, new int[]{0, 0, HEIGHT, HEIGHT}, 4);
        canvas.setColor(ArenaTheme.withAlpha(INK, 95));
        for (int y = 0; y < HEIGHT; y += 12) {
            int leftEdge = 699 - (699 - 458) * y / HEIGHT;
            for (int x = leftEdge + (y / 12 % 2) * 6; x < WIDTH; x += 12) {
                canvas.fillOval(x, y, 5, 5);
            }
        }
    }

    /**
     * 绘制排行榜标题、斜切底板与旋转 Gemini 星徽。
     * @param canvas 逻辑场景的画布
     */
    private void drawTitle(Graphics2D canvas) {
        canvas.setColor(INK);
        canvas.fill(slant(58, 35, 703, 112, 42));
        canvas.setColor(PAPER);
        canvas.fill(slant(46, 26, 703, 112, 42));
        drawText(canvas, "HALL OF FAME", 111, 91, TITLE_FONT, INK);
        drawText(canvas, "战绩排行榜", 114, 120, ArenaTheme.LABEL_FONT.deriveFont(21f), RED);

        Shape star = ArenaTheme.createGeminiSparkle(806, 93, 51, starAngle);
        canvas.setColor(INK);
        canvas.translate(5, 6);
        canvas.fill(star);
        canvas.translate(-5, -6);
        canvas.setColor(ArenaTheme.SPARK_AMBER);
        canvas.fill(star);
    }

    /**
     * 绘制模式筛选条和键盘操作提示。
     * @param canvas 逻辑场景的画布
     */
    private void drawFilters(Graphics2D canvas) {
        for (int index = 0; index < FILTERS.length; index++) {
            Polygon tab = filterTab(index);
            boolean selected = index == activeFilterIndex;
            canvas.setColor(selected ? PAPER : INK);
            canvas.fill(tab);
            canvas.setColor(PAPER);
            canvas.draw(tab);
            drawText(canvas, FILTER_LABELS[index], 78 + index * 148, 180, LABEL_FONT, selected ? INK : PAPER);
        }
        Polygon hintBox = slant(654, 158, 242, 32, 10);
        canvas.setColor(ArenaTheme.withAlpha(INK, 210));
        canvas.fill(hintBox);
        canvas.setColor(ArenaTheme.HUD_BORDER);
        canvas.draw(hintBox);
        drawText(canvas, "切换模式  A / D  ·  ← / →", 674, 179, BODY_FONT, PAPER);
    }

    /**
     * 绘制表头和前八条战绩，当前筛选无结果时绘制空状态。
     * @param canvas 逻辑场景的画布
     */
    private void drawTable(Graphics2D canvas) {
        canvas.setColor(PAPER);
        canvas.fill(slant(43, 204, 874, 345, 22));
        canvas.setColor(TABLE_FACE);
        canvas.fill(slant(46, 207, 868, 339, 22));
        canvas.setColor(INK);
        canvas.fill(slant(50, 216, 858, 34, 16));
        for (int column = 0; column < COLUMN_LABELS.length; column++) {
            drawText(canvas, COLUMN_LABELS[column], COLUMN_X[column], 238, LABEL_FONT, PAPER);
        }
        if (filteredRecords.isEmpty()) {
            canvas.setColor(INK);
            canvas.fill(slant(235, 335, 490, 82, 23));
            String message = "暂无对战记录 · 完成一场对战后再来";
            canvas.setFont(LABEL_FONT);
            int textX = (WIDTH - canvas.getFontMetrics().stringWidth(message)) / 2;
            drawText(canvas, message, textX, 381, LABEL_FONT, PAPER);
            return;
        }
        int visibleRows = Math.min(MAX_VISIBLE_ROWS, filteredRecords.size());
        for (int index = 0; index < visibleRows; index++) {
            drawRow(canvas, filteredRecords.get(index), index);
        }
    }

    /**
     * 绘制一行战绩，前三名带金、银、铜色徽标。
     * @param canvas 逻辑场景的画布
     * @param record 要绘制的战绩
     * @param index 从零开始的排名索引
     */
    private void drawRow(Graphics2D canvas, ScoreRecord record, int index) {
        int top = 255 + index * ROW_HEIGHT;
        canvas.setColor(index % 2 == 0 ? ALTERNATE_ROW : TABLE_FACE);
        canvas.fillRect(70, top, 820, ROW_HEIGHT - 1);
        Color rankText = PAPER;
        if (index < PODIUM_COLORS.length) {
            canvas.setColor(PODIUM_COLORS[index]);
            canvas.fill(slant(77, top + 5, 43, 24, 7));
            rankText = INK;
        }
        drawText(canvas, String.format(Locale.ROOT, "%02d", index + 1), 90, top + 22, NUMBER_FONT, rankText);
        drawFittedText(canvas, record.getPlayerName(), COLUMN_X[1], top + 14, 180, BODY_FONT, PAPER);
        drawText(canvas, record.getMode().getDisplayName(), COLUMN_X[1], top + 28, DETAIL_FONT, ArenaTheme.MUTED_TEXT);
        drawFittedText(canvas, record.getMapName(), COLUMN_X[2], top + 14, 172, BODY_FONT, PAPER);
        String difficulty = record.getDifficulty() == null ? "—" : record.getDifficulty().getDisplayName();
        drawText(canvas, difficulty, COLUMN_X[2], top + 28, DETAIL_FONT, ArenaTheme.MUTED_TEXT);
        drawText(canvas, record.getWinner().getDisplayName(), COLUMN_X[3], top + 22,
                LABEL_FONT, ArenaTheme.teamPrimary(record.getWinner()));
        drawFittedText(canvas, record.getBlueRounds() + " : " + record.getRedRounds(),
                COLUMN_X[4], top + 22, 65, NUMBER_FONT, PAPER);
        drawFittedText(canvas, formatDuration(record.getDurationSeconds()), COLUMN_X[5], top + 22,
                97, NUMBER_FONT, PAPER);
        drawFittedText(canvas, record.getRecordedAt(), COLUMN_X[6], top + 22, 103, DETAIL_FONT, PAPER);
    }

    /**
     * 将用时舍入到十分之一秒，并格式化为分和秒。
     * @param seconds 用时秒数
     * @return 形如 01:23.4 的时间文本
     */
    private static String formatDuration(double seconds) {
        long tenths = Math.round(seconds * 10);
        return String.format(Locale.ROOT, "%02d:%02d.%d", tenths / 600, tenths / 10 % 60, tenths % 10);
    }

    /**
     * 创建指定筛选项的斜切区域，供绘制与鼠标命中检测共用。
     * @param index 筛选项索引
     * @return 筛选项轮廓
     */
    private static Polygon filterTab(int index) {
        return slant(56 + index * 148, 154, 139, 40, 12);
    }

    /**
     * 创建两侧倾斜的四边形。
     * @param x 外接矩形的左边坐标
     * @param y 外接矩形的上边坐标
     * @param width 外接矩形的宽度
     * @param height 外接矩形的高度
     * @param inset 倾斜边的水平偏移量
     * @return 斜切区域轮廓
     */
    private static Polygon slant(int x, int y, int width, int height, int inset) {
        return new Polygon(new int[]{x + inset, x + width, x + width - inset, x},
                new int[]{y, y, y + height, y + height}, 4);
    }

    /**
     * 在指定位置绘制使用主题字体的文字。
     * @param canvas 逻辑场景的画布
     * @param text 要绘制的文字
     * @param x 文本的起点横坐标
     * @param baseline 文本基线的纵坐标
     * @param font 文字字体
     * @param color 文字颜色
     */
    private static void drawText(Graphics2D canvas, String text, int x, int baseline, Font font, Color color) {
        canvas.setFont(font);
        canvas.setColor(color);
        canvas.drawString(text, x, baseline);
    }

    /**
     * 将过长的文本缩短并附加省略号，避免覆盖相邻列。
     * @param canvas 逻辑场景的画布
     * @param text 原始文本
     * @param x 文本的起点横坐标
     * @param baseline 文本基线的纵坐标
     * @param maxWidth 文本可用的逻辑宽度
     * @param font 文字字体
     * @param color 文字颜色
     */
    private static void drawFittedText(Graphics2D canvas, String text, int x, int baseline,
                                       int maxWidth, Font font, Color color) {
        FontMetrics metrics = canvas.getFontMetrics(font);
        if (metrics.stringWidth(text) > maxWidth) {
            String ellipsis = "…";
            int prefixWidth = maxWidth - metrics.stringWidth(ellipsis);
            int end = 0;
            while (end < text.length()) {
                int next = text.offsetByCodePoints(end, 1);
                if (metrics.stringWidth(text.substring(0, next)) > prefixWidth) {
                    break;
                }
                end = next;
            }
            text = text.substring(0, end) + ellipsis;
        }
        drawText(canvas, text, x, baseline, font, color);
    }
}
