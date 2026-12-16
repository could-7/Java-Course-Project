package com.tankarena.ui.setup;

import com.tankarena.config.AiDifficulty;
import com.tankarena.config.GameConfig;
import com.tankarena.config.GameMode;
import com.tankarena.ui.theme.ArenaTheme;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.util.List;
import java.util.Objects;

/** 提供对战配置、地图预览和部署确认操作。 */
public final class BattleSetupPanel extends JPanel {
    private static final Color INK = new Color(0x0A0A0D);
    private static final Color PAPER = new Color(0xF8FAFC);
    private static final Color CRIMSON = new Color(0xE60012);
    private static final Color RED = new Color(0xD90429);
    private static final GameMode[] MODES = GameMode.values();
    private static final AiDifficulty[] DIFFICULTIES = AiDifficulty.values();
    private static final int CONTROL_X = 38;
    private static final int CONTROL_WIDTH = 374;
    private static final int OPTION_WIDTH = 120;
    private static final int OPTION_STEP = 127;
    private static final int OPTION_HEIGHT = 41;
    private static final int MODE_Y = 143;
    private static final int DIFFICULTY_Y = 224;
    private static final int MAP_LIST_Y = 308;
    private static final int MAP_ROW_HEIGHT = 49;
    private static final int MAP_ROW_STEP = 57;
    private static final int VISIBLE_MAP_COUNT = 4;
    private static final int MAP_X = 449;
    private static final int MAP_Y = 155;
    private static final int CELL_SIZE = 19;
    private static final int MAP_WIDTH = MapPreviewItem.GRID_COLUMNS * CELL_SIZE;
    private static final int MAP_HEIGHT = MapPreviewItem.GRID_ROWS * CELL_SIZE;
    private static final int ACTION_Y = 575;
    private static final int ACTION_HEIGHT = 49;

    /** 标识键盘当前操作的控件组。 */
    private enum ControlGroup {
        MODE, DIFFICULTY, MAP
    }

    private final List<MapPreviewItem> maps;
    private final Timer animationTimer;
    private BattleSetupListener listener;
    private GameMode mode = GameMode.PVE_ONE_VS_ONE;
    private AiDifficulty difficulty = AiDifficulty.NORMAL;
    private ControlGroup focusedGroup = ControlGroup.MODE;
    private int selectedMapIndex;
    private int firstVisibleMap;
    private double animationPhase;
    private long lastAnimationTime;

    /** 使用默认地图创建部署界面。 */
    public BattleSetupPanel() {
        this(null);
    }

    /**
     * 创建部署界面并保存可选地图。
     * @param maps 可选地图，空列表或空引用时使用默认地图
     * @throws NullPointerException 地图列表包含空元素
     */
    public BattleSetupPanel(List<MapPreviewItem> maps) {
        this.maps = maps == null || maps.isEmpty() ? MapPreviewItem.defaultSamples() : List.copyOf(maps);
        setPreferredSize(new Dimension(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT));
        setFocusable(true);
        installKeyboardBindings();
        addMouseListener(new MouseAdapter() {
            /**
             * 将鼠标按下事件交给部署控件处理。
             * @param event 鼠标事件
             */
            @Override
            public void mousePressed(MouseEvent event) {
                handleMouse(event);
            }
        });
        animationTimer = new Timer(1000 / 30, event -> {
            long now = System.nanoTime();
            if (isShowing()) {
                stepAnimation((now - lastAnimationTime) * 1e-9);
            }
            lastAnimationTime = now;
        });
    }

    /**
     * 设置接收确认和返回操作的监听器。
     * @param listener 监听器，空引用表示取消监听
     */
    public void setListener(BattleSetupListener listener) {
        this.listener = listener;
    }

    /**
     * 设置当前对战模式。
     * @param mode 对战模式
     * @throws NullPointerException 模式为空
     */
    public void setMode(GameMode mode) {
        this.mode = Objects.requireNonNull(mode, "mode");
        if (mode.isTwoPlayerLocal() && focusedGroup == ControlGroup.DIFFICULTY) {
            focusedGroup = ControlGroup.MODE;
        }
        repaint();
    }

    /**
     * 获取当前对战模式。
     * @return 对战模式
     */
    public GameMode getMode() {
        return mode;
    }

    /**
     * 设置当前人机难度。
     * @param difficulty 人机难度
     * @throws NullPointerException 难度为空
     */
    public void setDifficulty(AiDifficulty difficulty) {
        this.difficulty = Objects.requireNonNull(difficulty, "difficulty");
        repaint();
    }

    /**
     * 选择地图并滚动列表使其可见。
     * @param index 地图索引，超出范围时取最近的有效索引
     */
    public void setSelectedMapIndex(int index) {
        selectedMapIndex = Math.max(0, Math.min(index, maps.size() - 1));
        firstVisibleMap = Math.min(firstVisibleMap, selectedMapIndex);
        firstVisibleMap = Math.max(firstVisibleMap, selectedMapIndex - VISIBLE_MAP_COUNT + 1);
        repaint();
    }

    /**
     * 获取所选地图的索引。
     * @return 从零开始的地图索引
     */
    public int getSelectedMapIndex() {
        return selectedMapIndex;
    }

    /**
     * 生成当前配置的快照。
     * @return 包含模式、难度和地图的不可变配置
     */
    public BattleSetupSelection getSelection() {
        return new BattleSetupSelection(mode, difficulty, maps.get(selectedMapIndex));
    }

    /**
     * 按经过的时间推进出生点光晕动画。
     * @param dt 经过的秒数，无效或非正数时保持当前帧
     */
    public void stepAnimation(double dt) {
        if (Double.isFinite(dt) && dt > 0.0) {
            animationPhase = (animationPhase + (dt % 2.0) * Math.PI) % (2.0 * Math.PI);
            repaint();
        }
    }

    /** 在面板加入 Swing 容器后启动预览动画。 */
    @Override
    public void addNotify() {
        super.addNotify();
        lastAnimationTime = System.nanoTime();
        animationTimer.start();
    }

    /** 在面板移出 Swing 容器时停止预览动画。 */
    @Override
    public void removeNotify() {
        animationTimer.stop();
        super.removeNotify();
    }

    /**
     * 绘制完整的 960 × 648 逻辑场景。
     * @param graphics 在逻辑坐标系中绘制的目标画布
     */
    public void renderScene(Graphics2D graphics) {
        Graphics2D scene = (Graphics2D) graphics.create();
        try {
            ArenaTheme.applyHighQualityHints(scene);
            scene.clipRect(0, 0, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
            drawBackground(scene);
            drawControls(scene);
            drawPreview(scene, maps.get(selectedMapIndex));
            drawActions(scene);
        } finally {
            scene.dispose();
        }
    }

    /**
     * 将逻辑场景缩放至面板当前尺寸。
     * @param graphics Swing 提供的画布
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
     * 绘制斜切背景和倾斜标题。
     * @param graphics 场景画布
     */
    private void drawBackground(Graphics2D graphics) {
        graphics.setColor(INK);
        graphics.fillRect(0, 0, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
        graphics.setColor(RED);
        graphics.fill(slant(-115, 23, 720, 73, 32));
        graphics.setColor(ArenaTheme.ARENA_BACKGROUND);
        graphics.fill(slant(-66, 101, 1110, 453, 85));
        graphics.setColor(ArenaTheme.GRID_LINE);
        for (int x = 426; x < GameConfig.WINDOW_WIDTH; x += 18) {
            graphics.drawLine(x, 104, x - 86, 550);
        }
        Graphics2D title = (Graphics2D) graphics.create();
        try {
            title.rotate(-0.035, CONTROL_X, 62);
            title.setColor(INK);
            title.fill(slant(31, 29, 529, 53, 17));
            title.setColor(PAPER);
            title.fill(slant(34, 24, 529, 53, 17));
            drawText(title, "BATTLE SETUP", 52, 64, 300, 35, Font.BOLD, INK);
            drawText(title, "战术部署", 365, 63, 154, 22, Font.BOLD, RED);
        } finally {
            title.dispose();
        }
    }

    /**
     * 绘制模式、难度和地图选项。
     * @param graphics 场景画布
     */
    private void drawControls(Graphics2D graphics) {
        drawSection(graphics, "对战模式", ControlGroup.MODE, 132);
        for (GameMode option : MODES) {
            drawOption(graphics, option.getDisplayName(), option.ordinal(), MODE_Y, option == mode, true);
        }

        boolean difficultyEnabled = !mode.isTwoPlayerLocal();
        drawSection(graphics, "AI 难度", ControlGroup.DIFFICULTY, 213);
        if (!difficultyEnabled) {
            graphics.setColor(ArenaTheme.HUD_BORDER);
            graphics.fill(slant(265, 194, 147, 24, 7));
            drawText(graphics, "双人同屏无 AI", 277, 211, 123, 13, Font.BOLD, ArenaTheme.MUTED_TEXT);
        }
        for (AiDifficulty option : DIFFICULTIES) {
            drawOption(graphics, option.getDisplayName(), option.ordinal(), DIFFICULTY_Y,
                    option == difficulty, difficultyEnabled);
        }

        drawSection(graphics, "战术地图", ControlGroup.MAP, 296);
        for (int row = 0; row < VISIBLE_MAP_COUNT && firstVisibleMap + row < maps.size(); row++) {
            drawMapRow(graphics, row);
        }
    }

    /**
     * 绘制区块标题和键盘定位标记。
     * @param graphics 场景画布
     * @param label 标题
     * @param group 对应控件组
     * @param baseline 标题基线
     */
    private void drawSection(Graphics2D graphics, String label, ControlGroup group, int baseline) {
        boolean focused = focusedGroup == group;
        graphics.setColor(focused ? ArenaTheme.BLUE_PRIMARY : ArenaTheme.PERIMETER);
        graphics.fill(slant(CONTROL_X, baseline - 12, 11, 12, 5));
        drawText(graphics, label, CONTROL_X + 18, baseline, 182, 17, Font.BOLD,
                focused ? PAPER : ArenaTheme.MUTED_TEXT);
    }

    /**
     * 绘制一个斜切选项。
     * @param graphics 场景画布
     * @param label 选项文字
     * @param index 选项索引
     * @param y 选项顶部坐标
     * @param selected 是否选中
     * @param enabled 是否可操作
     */
    private void drawOption(Graphics2D graphics, String label, int index, int y,
            boolean selected, boolean enabled) {
        int x = CONTROL_X + index * OPTION_STEP;
        Path2D shape = slant(x, y, OPTION_WIDTH, OPTION_HEIGHT, 8);
        graphics.setColor(selected && enabled ? CRIMSON : ArenaTheme.HUD_BACKGROUND);
        graphics.fill(shape);
        graphics.setColor(enabled ? ArenaTheme.PERIMETER : ArenaTheme.HUD_BORDER);
        graphics.draw(shape);
        drawText(graphics, label, x + 13, y + 26, OPTION_WIDTH - 26, 14, Font.BOLD,
                enabled ? PAPER : ArenaTheme.MUTED_TEXT);
    }

    /**
     * 绘制列表中的地图名称、序号和标签。
     * @param graphics 场景画布
     * @param row 可见行索引
     */
    private void drawMapRow(Graphics2D graphics, int row) {
        int index = firstVisibleMap + row;
        MapPreviewItem map = maps.get(index);
        boolean selected = selectedMapIndex == index;
        int y = MAP_LIST_Y + row * MAP_ROW_STEP;
        graphics.setColor(selected ? RED : ArenaTheme.HUD_BACKGROUND);
        graphics.fill(slant(CONTROL_X, y, CONTROL_WIDTH, MAP_ROW_HEIGHT, 9));
        graphics.setColor(selected ? ArenaTheme.BLUE_PRIMARY : ArenaTheme.PERIMETER);
        graphics.fill(slant(CONTROL_X + 6, y + 5, 12, MAP_ROW_HEIGHT - 10, 7));
        String number = "%02d".formatted(index + 1);
        drawText(graphics, number, CONTROL_X + 25, y + 30, 47, 15, Font.BOLD,
                selected ? PAPER : ArenaTheme.MUTED_TEXT);
        drawText(graphics, mapTitle(map), CONTROL_X + 77, y + 31, 156, 19, Font.BOLD, PAPER);
        drawText(graphics, map.getTacticalTag(), CONTROL_X + 247, y + 30, 104, 14, Font.BOLD,
                selected ? PAPER : ArenaTheme.BLUE_PRIMARY);
    }

    /**
     * 绘制预览卡、图例及战术说明。
     * @param graphics 场景画布
     * @param map 需要预览的地图
     */
    private void drawPreview(Graphics2D graphics, MapPreviewItem map) {
        graphics.setColor(ArenaTheme.PERIMETER);
        graphics.fill(slant(427, 113, 503, 439, 14));
        graphics.setColor(ArenaTheme.HUD_BACKGROUND);
        graphics.fill(slant(430, 116, 497, 433, 14));
        drawText(graphics, mapTitle(map), MAP_X, 142, 254, 19, Font.BOLD, PAPER);
        drawText(graphics, map.getMapId(), MAP_X + 270, 141, 186, 14, Font.PLAIN, ArenaTheme.MUTED_TEXT);
        drawGrid(graphics, map);
        graphics.setColor(ArenaTheme.GRID_LINE);
        graphics.fillRect(MAP_X, 449, MAP_WIDTH, 31);
        drawLegendItem(graphics, '1', "1 蓝方", MAP_X + 13);
        drawLegendItem(graphics, '2', "2 红方", MAP_X + 119);
        drawLegendItem(graphics, 'E', "E 敌方增援", MAP_X + 225);
        drawLegendItem(graphics, 'P', "P 道具点", MAP_X + 344);
        drawText(graphics, map.getTacticalTag(), MAP_X, 506, MAP_WIDTH, 17, Font.BOLD, ArenaTheme.SPARK_AMBER);
        drawText(graphics, map.getDescription(), MAP_X, 532, MAP_WIDTH, 15, Font.PLAIN, ArenaTheme.HUD_TEXT);
    }

    /**
     * 获取界面独立显示的地图名称。
     * @param map 地图预览数据
     * @return 去掉重复标识前缀后的地图名称
     */
    private String mapTitle(MapPreviewItem map) {
        String title = map.getDisplayName();
        String prefix = map.getMapId() + " ";
        return title.startsWith(prefix) ? title.substring(prefix.length()) : title;
    }

    /**
     * 绘制字符地图的网格、墙面和标记。
     * @param graphics 场景画布
     * @param map 当前地图
     */
    private void drawGrid(Graphics2D graphics, MapPreviewItem map) {
        graphics.setColor(ArenaTheme.PERIMETER);
        graphics.fillRect(MAP_X - 2, MAP_Y - 2, MAP_WIDTH + 4, MAP_HEIGHT + 4);
        graphics.setColor(ArenaTheme.ARENA_BACKGROUND);
        graphics.fillRect(MAP_X, MAP_Y, MAP_WIDTH, MAP_HEIGHT);
        graphics.setColor(ArenaTheme.GRID_LINE);
        for (int x = 1; x < MapPreviewItem.GRID_COLUMNS; x++) {
            int gridX = MAP_X + x * CELL_SIZE;
            graphics.drawLine(gridX, MAP_Y, gridX, MAP_Y + MAP_HEIGHT);
        }
        for (int y = 1; y < MapPreviewItem.GRID_ROWS; y++) {
            int gridY = MAP_Y + y * CELL_SIZE;
            graphics.drawLine(MAP_X, gridY, MAP_X + MAP_WIDTH, gridY);
        }
        double pulse = (Math.sin(animationPhase) + 1.0) / 2.0;
        for (int row = 0; row < MapPreviewItem.GRID_ROWS; row++) {
            String tiles = map.getGridRows().get(row);
            for (int column = 0; column < MapPreviewItem.GRID_COLUMNS; column++) {
                int x = MAP_X + column * CELL_SIZE;
                int y = MAP_Y + row * CELL_SIZE;
                char tile = tiles.charAt(column);
                if (tile == '#') {
                    drawWall(graphics, x, y);
                } else if (tile != '.') {
                    drawMarker(graphics, tile, x + CELL_SIZE / 2, y + CELL_SIZE / 2, pulse);
                }
            }
        }
    }

    /**
     * 用亮边和暗边绘制具有厚度的墙块。
     * @param graphics 场景画布
     * @param x 墙块左侧坐标
     * @param y 墙块顶部坐标
     */
    private void drawWall(Graphics2D graphics, int x, int y) {
        graphics.setColor(ArenaTheme.WALL_BEVEL);
        graphics.fillRect(x + 1, y + 1, CELL_SIZE - 1, CELL_SIZE - 1);
        graphics.setColor(ArenaTheme.WALL_FACE);
        graphics.fillRect(x + 1, y + 1, CELL_SIZE - 4, CELL_SIZE - 4);
        graphics.setColor(ArenaTheme.WALL_HIGHLIGHT);
        graphics.fillRect(x + 1, y + 1, CELL_SIZE - 4, 2);
        graphics.fillRect(x + 1, y + 1, 2, CELL_SIZE - 4);
    }

    /**
     * 绘制出生点或道具点图形。
     * @param graphics 场景画布
     * @param tile 地图标记字符
     * @param x 标记中心横坐标
     * @param y 标记中心纵坐标
     * @param pulse 光晕强度，范围为 0 到 1
     */
    private void drawMarker(Graphics2D graphics, char tile, int x, int y, double pulse) {
        Color color = switch (tile) {
            case '1' -> ArenaTheme.BLUE_PRIMARY;
            case 'P' -> ArenaTheme.SPARK_AMBER;
            default -> ArenaTheme.RED_PRIMARY;
        };
        if (tile == '1' || tile == '2') {
            graphics.setColor(ArenaTheme.withAlpha(color, 45 + (int) (pulse * 65)));
            graphics.fillOval(x - 8, y - 8, 16, 16);
            graphics.setColor(color);
            graphics.fillOval(x - 5, y - 5, 10, 10);
            graphics.setColor(PAPER);
            graphics.fillOval(x - 2, y - 2, 4, 4);
        } else {
            int radius = tile == 'E' ? 4 : 6;
            graphics.setColor(color);
            graphics.fillPolygon(new int[] {x, x + radius, x, x - radius},
                    new int[] {y - radius, y, y + radius, y}, 4);
        }
    }

    /**
     * 绘制单个图例及其文字。
     * @param graphics 场景画布
     * @param tile 地图标记字符
     * @param label 图例文字
     * @param x 图标中心横坐标
     */
    private void drawLegendItem(Graphics2D graphics, char tile, String label, int x) {
        drawMarker(graphics, tile, x, 464, 0.5);
        drawText(graphics, label, x + 14, 470, 87, 14, Font.BOLD, ArenaTheme.HUD_TEXT);
    }

    /**
     * 绘制底部操作栏和键盘提示。
     * @param graphics 场景画布
     */
    private void drawActions(Graphics2D graphics) {
        graphics.setColor(ArenaTheme.HUD_BACKGROUND);
        graphics.fill(slant(-20, 560, 1011, 88, 26));
        graphics.setColor(PAPER);
        graphics.fill(slant(CONTROL_X, ACTION_Y, 198, ACTION_HEIGHT, 13));
        graphics.setColor(CRIMSON);
        graphics.fill(slant(714, ACTION_Y, 211, ACTION_HEIGHT, 13));
        drawText(graphics, "返回菜单 [ESC]", 58, 606, 154, 18, Font.BOLD, INK);
        drawText(graphics, "开始部署 [ENTER]", 735, 606, 167, 18, Font.BOLD, PAPER);
        drawText(graphics, "W / S 或 ↑ / ↓  移动     A / D 或 ← / →  切换",
                265, 605, 420, 14, Font.PLAIN, ArenaTheme.MUTED_TEXT);
    }

    /**
     * 绘制单行文字，超出可用宽度时用省略号收尾。
     * @param graphics 场景画布
     * @param text 要绘制的文字
     * @param x 左侧坐标
     * @param baseline 文字基线
     * @param width 最大文字宽度
     * @param size 字号
     * @param style 字体样式
     * @param color 文字颜色
     */
    private void drawText(Graphics2D graphics, String text, int x, int baseline, int width,
            int size, int style, Color color) {
        graphics.setFont(ArenaTheme.LABEL_FONT.deriveFont(style, (float) size));
        FontMetrics metrics = graphics.getFontMetrics();
        if (metrics.stringWidth(text) > width) {
            int end = text.length();
            do {
                end = text.offsetByCodePoints(end, -1);
            } while (end > 0 && metrics.stringWidth(text.substring(0, end) + "…") > width);
            text = text.substring(0, end) + "…";
        }
        graphics.setColor(color);
        graphics.drawString(text, x, baseline);
    }

    /**
     * 创建绘制与命中检测共用的平行四边形。
     * @param x 外接矩形左侧坐标
     * @param y 外接矩形顶部坐标
     * @param width 外接矩形宽度
     * @param height 外接矩形高度
     * @param cut 水平斜切距离
     * @return 闭合的斜切轮廓
     */
    private static Path2D slant(int x, int y, int width, int height, int cut) {
        Path2D path = new Path2D.Double();
        path.moveTo(x + cut, y);
        path.lineTo(x + width, y);
        path.lineTo(x + width - cut, y + height);
        path.lineTo(x, y + height);
        path.closePath();
        return path;
    }

    /** 注册方向键、WASD 和确认返回键。 */
    private void installKeyboardBindings() {
        bind("moveUp", () -> moveFocus(-1), KeyEvent.VK_W, KeyEvent.VK_UP);
        bind("moveDown", () -> moveFocus(1), KeyEvent.VK_S, KeyEvent.VK_DOWN);
        bind("previousOption", () -> cycleOption(-1), KeyEvent.VK_A, KeyEvent.VK_LEFT);
        bind("nextOption", () -> cycleOption(1), KeyEvent.VK_D, KeyEvent.VK_RIGHT);
        bind("confirmSetup", this::confirm, KeyEvent.VK_ENTER);
        bind("leaveSetup", this::goBack, KeyEvent.VK_ESCAPE);
    }

    /**
     * 将一个动作绑定到一个或多个键。
     * @param name Swing 动作名称
     * @param action 触发时执行的操作
     * @param keyCodes 支持的按键编码
     */
    private void bind(String name, Runnable action, int... keyCodes) {
        for (int keyCode : keyCodes) {
            getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(keyCode, 0), name);
        }
        getActionMap().put(name, new AbstractAction() {
            /**
             * 执行绑定的部署操作。
             * @param event Swing 动作事件
             */
            @Override
            public void actionPerformed(ActionEvent event) {
                action.run();
            }
        });
    }

    /**
     * 在控件组和地图列表行之间上下移动键盘焦点。
     * @param direction 移动方向，向上为 -1，向下为 1
     */
    private void moveFocus(int direction) {
        switch (focusedGroup) {
            case MODE -> {
                if (direction > 0) {
                    focusedGroup = mode.isTwoPlayerLocal() ? ControlGroup.MAP : ControlGroup.DIFFICULTY;
                }
            }
            case DIFFICULTY -> focusedGroup = direction < 0 ? ControlGroup.MODE : ControlGroup.MAP;
            case MAP -> {
                if (direction < 0 && selectedMapIndex == 0) {
                    focusedGroup = mode.isTwoPlayerLocal() ? ControlGroup.MODE : ControlGroup.DIFFICULTY;
                } else {
                    setSelectedMapIndex(selectedMapIndex + direction);
                }
            }
        }
        repaint();
    }

    /**
     * 在当前控件组内循环选择。
     * @param direction 切换方向，上一项为 -1，下一项为 1
     */
    private void cycleOption(int direction) {
        switch (focusedGroup) {
            case MODE -> setMode(MODES[Math.floorMod(mode.ordinal() + direction, MODES.length)]);
            case DIFFICULTY -> setDifficulty(
                    DIFFICULTIES[Math.floorMod(difficulty.ordinal() + direction, DIFFICULTIES.length)]);
            case MAP -> setSelectedMapIndex(Math.floorMod(selectedMapIndex + direction, maps.size()));
        }
    }

    /**
     * 将鼠标坐标换算到逻辑场景并处理选项或按钮。
     * @param event 鼠标事件
     */
    private void handleMouse(MouseEvent event) {
        if (event.getButton() != MouseEvent.BUTTON1 || getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        requestFocusInWindow();
        double x = event.getX() * (double) GameConfig.WINDOW_WIDTH / getWidth();
        double y = event.getY() * (double) GameConfig.WINDOW_HEIGHT / getHeight();
        for (GameMode option : MODES) {
            if (slant(CONTROL_X + option.ordinal() * OPTION_STEP, MODE_Y, OPTION_WIDTH, OPTION_HEIGHT, 8)
                    .contains(x, y)) {
                focusedGroup = ControlGroup.MODE;
                setMode(option);
                return;
            }
        }
        if (!mode.isTwoPlayerLocal()) {
            for (AiDifficulty option : DIFFICULTIES) {
                if (slant(CONTROL_X + option.ordinal() * OPTION_STEP, DIFFICULTY_Y,
                        OPTION_WIDTH, OPTION_HEIGHT, 8).contains(x, y)) {
                    focusedGroup = ControlGroup.DIFFICULTY;
                    setDifficulty(option);
                    return;
                }
            }
        }
        for (int row = 0; row < VISIBLE_MAP_COUNT && firstVisibleMap + row < maps.size(); row++) {
            if (slant(CONTROL_X, MAP_LIST_Y + row * MAP_ROW_STEP, CONTROL_WIDTH, MAP_ROW_HEIGHT, 9)
                    .contains(x, y)) {
                focusedGroup = ControlGroup.MAP;
                setSelectedMapIndex(firstVisibleMap + row);
                return;
            }
        }
        if (slant(CONTROL_X, ACTION_Y, 198, ACTION_HEIGHT, 13).contains(x, y)) {
            goBack();
        } else if (slant(714, ACTION_Y, 211, ACTION_HEIGHT, 13).contains(x, y)) {
            confirm();
        }
    }

    /** 将当前配置交给监听器。 */
    private void confirm() {
        if (listener != null) {
            listener.onConfirm(getSelection());
        }
    }

    /** 通知监听器返回上一级界面。 */
    private void goBack() {
        if (listener != null) {
            listener.onBack();
        }
    }
}
