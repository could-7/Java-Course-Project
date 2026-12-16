package com.tankarena.ui.menu;

import com.tankarena.config.AiDifficulty;
import com.tankarena.config.GameConfig;
import com.tankarena.config.GameMode;
import com.tankarena.ui.theme.ArenaTheme;
import com.tankarena.ui.vfx.SpringValue;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;

/**
 * 可嵌入 Swing 窗口的矢量菜单，状态也可以由离屏调用方按固定时间步推进。
 * 在可见窗口中通过 Swing 事件线程访问菜单状态。
 */
public final class PersonaMenuPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final MenuAction[] ACTIONS = MenuAction.values();
    private static final GameMode[] MODES = GameMode.values();
    private static final AiDifficulty[] DIFFICULTIES = AiDifficulty.values();
    private static final int LOCAL_MODE_OPTION = GameMode.PVP_LOCAL.ordinal() * DIFFICULTIES.length;
    private static final double TOAST_DURATION = 2.4;
    private static final String[] MAP_NAMES = {
        "01_crossfire 交叉火力", "02_ricochet_hall 跳弹回廊",
        "03_fortress_core 装甲堡垒", "04_twin_pillars 双柱阵地"
    };
    private static final String[] MAP_DESCRIPTIONS = {
        "交叉通道 · 当心横向射界", "狭长廊道 · 借墙面改变弹道",
        "核心堡垒 · 争夺外侧射击点", "双柱掩体 · 绕行寻找射击角度"
    };

    private final SpringValue[] ribbons = new SpringValue[ACTIONS.length];
    private final SpringValue camera = new SpringValue(590, 22);
    private final SpringValue tank = new SpringValue(430, 18);
    private final SpringValue cardWipe = new SpringValue(430, 24);
    private int selectedIndex;
    private int mapIndex;
    private GameMode mode = GameMode.PVE_ONE_VS_ONE;
    private AiDifficulty difficulty = AiDifficulty.NORMAL;
    private MenuListener listener;
    private String statusToast = "";
    private boolean callingCardActive;
    private boolean confirmFlash;
    private double toastTime;
    private double flashTime;
    private double animationTime;

    /** 创建菜单，初始化条带并注册键盘和鼠标操作。 */
    public PersonaMenuPanel() {
        setPreferredSize(new Dimension(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT));
        setFocusable(true);
        getAccessibleContext().setAccessibleName("战术跳弹坦克大战主菜单");
        for (int index = 0; index < ribbons.length; index++) {
            ribbons[index] = new SpringValue(460, 15);
        }
        ribbons[selectedIndex].snapTo(1);
        bind("previous", () -> moveSelection(-1), KeyEvent.VK_W, KeyEvent.VK_UP);
        bind("next", () -> moveSelection(1), KeyEvent.VK_S, KeyEvent.VK_DOWN);
        bind("previousOption", () -> cycleOption(-1), KeyEvent.VK_A, KeyEvent.VK_LEFT);
        bind("nextOption", () -> cycleOption(1), KeyEvent.VK_D, KeyEvent.VK_RIGHT);
        bind("confirm", this::confirmSelection, KeyEvent.VK_ENTER, KeyEvent.VK_SPACE);
        bind("callingCard", this::toggleCallingCard, KeyEvent.VK_E);
        bind("dismiss", this::dismissCallingCard, KeyEvent.VK_ESCAPE);
        MenuMouse mouse = new MenuMouse();
        addMouseMotionListener(mouse);
        addMouseListener(mouse);
    }

    /**
     * 安装入口确认监听器。
     * @param listener 确认事件接收者，传入空值可解除监听
     */
    public void setMenuListener(MenuListener listener) {
        this.listener = listener;
    }

    /**
     * 移动选中条带，超出首尾时循环。
     * @param delta 移动的入口数量，负数向上移动
     */
    public void moveSelection(int delta) {
        if (!callingCardActive) {
            select(wrappedIndex(selectedIndex, delta, ACTIONS.length));
        }
    }

    /**
     * 循环当前入口的地图或模式与难度组合，双人同屏占一个组合。
     * @param delta 移动的配置数量，负数按相反方向循环
     */
    public void cycleOption(int delta) {
        if (callingCardActive || delta == 0) {
            return;
        }
        switch (getSelectedAction()) {
            case SELECT_MODE -> {
                int current = mode.isTwoPlayerLocal() ? LOCAL_MODE_OPTION
                        : mode.ordinal() * DIFFICULTIES.length + difficulty.ordinal();
                int option = wrappedIndex(current, delta, LOCAL_MODE_OPTION + 1);
                if (option == current) {
                    return;
                }
                mode = MODES[option / DIFFICULTIES.length];
                if (!mode.isTwoPlayerLocal()) {
                    difficulty = DIFFICULTIES[option % DIFFICULTIES.length];
                }
            }
            case SELECT_MAP -> {
                int nextMap = wrappedIndex(mapIndex, delta, MAP_NAMES.length);
                if (nextMap == mapIndex) {
                    return;
                }
                mapIndex = nextMap;
            }
            default -> {
                return;
            }
        }
        hitRibbon(false);
    }

    /** 确认当前入口并通知监听器，预告信打开时优先关闭预告信。 */
    public void confirmSelection() {
        if (callingCardActive) {
            dismissCallingCard();
            return;
        }
        MenuAction action = getSelectedAction();
        String confirmation = switch (action) {
            case SELECT_MODE -> "已确认配置 · " + modeLabel();
            case SELECT_MAP -> "已锁定地图 · " + MAP_NAMES[mapIndex];
            default -> "已触发 · " + action.getTitle();
        };
        showStatusToast(confirmation);
        hitRibbon(true);
        if (listener != null) {
            listener.onActionTriggered(action, mode, difficulty, getSelectedMapName());
        }
    }

    /**
     * 在信息卡上方显示短时提示，供宿主提供确认反馈。
     * @param message 显示内容，空值清除提示
     */
    public void showStatusToast(String message) {
        statusToast = message == null ? "" : message;
        toastTime = statusToast.isEmpty() ? 0 : TOAST_DURATION;
        repaint();
    }

    /** 开启预告信，并将扫屏弹簧目标移到画布外侧。 */
    public void triggerCallingCard() {
        if (!callingCardActive) {
            callingCardActive = true;
            if (cardWipe.getValue() < 0.1) {
                cardWipe.snapTo(0.1);
            }
            cardWipe.setTarget(1);
            flashTime = 0;
            repaint();
        }
    }

    /** 关闭预告信并让扫屏弹簧返回起点。 */
    public void dismissCallingCard() {
        if (callingCardActive) {
            callingCardActive = false;
            cardWipe.setTarget(0);
            repaint();
        }
    }

    /**
     * 判断预告信是否处于打开状态。
     * @return 预告信打开时返回真
     */
    public boolean isCallingCardActive() {
        return callingCardActive;
    }

    /**
     * 获取当前选中的菜单入口。
     * @return 当前入口
     */
    public MenuAction getSelectedAction() {
        return ACTIONS[selectedIndex];
    }

    /**
     * 获取当前对战模式。
     * @return 选择的模式
     */
    public GameMode getSelectedMode() {
        return mode;
    }

    /**
     * 获取保存的人机难度，双人模式也会保留上一项难度。
     * @return 当前保存的难度
     */
    public AiDifficulty getSelectedDifficulty() {
        return difficulty;
    }

    /**
     * 获取当前地图的标识和中文名称。
     * @return 地图的完整显示名称
     */
    public String getSelectedMapName() {
        return MAP_NAMES[mapIndex];
    }

    /**
     * 获取信息卡中正在显示的确认提示。
     * @return 提示文字，没有提示时返回空字符串
     */
    public String getStatusToast() {
        return statusToast;
    }

    /**
     * 推进所有弹簧、连续动画和限时反馈。
     * @param dt 经过的秒数，非正或非有限的值会被忽略
     */
    public void stepSimulation(double dt) {
        if (!Double.isFinite(dt) || dt <= 0) {
            return;
        }
        // 超长间隔中按一秒结算动画，避免恢复窗口时发生过大的单步跳变。
        double springStep = Math.min(dt, 1);
        for (SpringValue ribbon : ribbons) {
            ribbon.update(springStep);
        }
        camera.update(springStep);
        tank.update(springStep);
        cardWipe.update(springStep);
        animationTime += springStep;
        flashTime = Math.max(0, flashTime - dt);
        toastTime = Math.max(0, toastTime - dt);
        if (toastTime == 0) {
            statusToast = "";
        }
    }

    /**
     * 绘制固定尺寸的菜单画面，可用于屏幕、离屏图片和四格导出。
     * @param graphics 原点对应画布左上角的 Java2D 画笔
     */
    public void renderTo(Graphics2D graphics) {
        Graphics2D canvas = (Graphics2D) graphics.create();
        try {
            canvas.clipRect(0, 0, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
            ArenaTheme.applyHighQualityHints(canvas);
            MenuArtwork.paintBackground(canvas);
            paintMenu(canvas);
            if (flashTime > 0) {
                MenuArtwork.paintFlash(canvas, confirmFlash);
            }
            CallingCardArtwork.paint(canvas, cardWipe.getValue(), animationTime);
        } finally {
            canvas.dispose();
        }
    }

    /**
     * 使用离屏渲染同一入口绘制当前 Swing 组件。
     * @param graphics Swing 提供的画笔
     */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D canvas = (Graphics2D) graphics.create();
        try {
            canvas.scale(getWidth() / (double) GameConfig.WINDOW_WIDTH,
                    getHeight() / (double) GameConfig.WINDOW_HEIGHT);
            renderTo(canvas);
        } finally {
            canvas.dispose();
        }
    }

    /**
     * 计算循环索引，先缩小移动量以防整数溢出。
     * @param current 当前索引
     * @param delta 移动量
     * @param count 选项数量
     * @return 回绕后的索引
     */
    private static int wrappedIndex(int current, int delta, int count) {
        return (current + Math.floorMod(delta, count)) % count;
    }

    /**
     * 注册同一个操作的一个或多个窗口级按键。
     * @param name Swing 操作名称
     * @param operation 按键触发的操作
     * @param keyCodes Swing 按键编号
     */
    private void bind(String name, Runnable operation, int... keyCodes) {
        getActionMap().put(name, new MenuKeyAction(operation));
        for (int keyCode : keyCodes) {
            getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(keyCode, 0), name);
        }
    }

    /** 在打开和关闭预告信之间切换。 */
    private void toggleCallingCard() {
        if (callingCardActive) {
            dismissCallingCard();
        } else {
            triggerCallingCard();
        }
    }

    /**
     * 更新条带选择，将旧条带的弹簧目标拉回原位。
     * @param index 新入口索引
     */
    private void select(int index) {
        if (index != selectedIndex) {
            ribbons[selectedIndex].setTarget(0);
            selectedIndex = index;
            ribbons[selectedIndex].setTarget(1);
            hitRibbon(false);
        }
    }

    /**
     * 向条带、相机和坦克施加瞬时速度，并设置闪光的持续帧数。
     * @param strong 是否为确认入口时的较强冲击
     */
    private void hitRibbon(boolean strong) {
        SpringValue ribbon = ribbons[selectedIndex];
        // 设定冲击后的速度下限，快速输入时也不会反复叠加过量冲量。
        ribbon.impulse(Math.max(0, (strong ? 16 : 13) - ribbon.getVelocity()));
        camera.snapTo(0);
        camera.impulse(strong ? 182 : 95);
        tank.snapTo(0);
        tank.impulse(strong ? 235 : 143);
        confirmFlash = strong;
        flashTime = GameConfig.FIXED_TIME_STEP * (strong ? 2 : 1);
        repaint();
    }

    /**
     * 绘制受到相机冲击影响的主视觉和菜单前景。
     * @param graphics 目标画布
     */
    private void paintMenu(Graphics2D graphics) {
        Graphics2D foreground = (Graphics2D) graphics.create();
        try {
            foreground.translate(camera.getValue(), -camera.getValue() * 0.45);
            TankKeyVisual.paint(foreground, animationTime, tank.getValue());
            MenuArtwork.paintHeader(foreground, animationTime);
            for (int index = 0; index < ACTIONS.length; index++) {
                if (index != selectedIndex) {
                    paintRibbon(foreground, index);
                }
            }
            paintRibbon(foreground, selectedIndex);
            MenuArtwork.paintInfo(foreground, getSelectedAction(), description(), statusToast, toastTime);
        } finally {
            foreground.dispose();
        }
    }

    /**
     * 绘制一条选项及其动画位移。
     * @param graphics 前景画布
     * @param index 选项索引
     */
    private void paintRibbon(Graphics2D graphics, int index) {
        Graphics2D strip = (Graphics2D) graphics.create();
        try {
            strip.transform(MenuArtwork.ribbonTransform(index, ribbons[index].getValue()));
            MenuArtwork.paintRibbon(strip, ACTIONS[index], index == selectedIndex, optionLabel(index), animationTime);
        } finally {
            strip.dispose();
        }
    }

    /**
     * 获取选中条带需要显示的配置文字。
     * @param index 条带索引
     * @return 配置文字，没有配置时返回空字符串
     */
    private String optionLabel(int index) {
        if (index != selectedIndex) {
            return "";
        }
        return switch (ACTIONS[index]) {
            case SELECT_MODE -> modeLabel();
            case SELECT_MAP -> getSelectedMapName();
            default -> "";
        };
    }

    /**
     * 获取模式和适用难度的简洁显示名称。
     * @return 当前模式配置文字
     */
    private String modeLabel() {
        return mode.isTwoPlayerLocal() ? "双人同屏" : mode.getDisplayName() + " / " + difficulty.getDisplayName();
    }

    /**
     * 获取当前菜单入口的战术说明文字。
     * @return 信息卡中的说明
     */
    private String description() {
        return switch (getSelectedAction()) {
            case START_BATTLE -> modeLabel() + " · " + getSelectedMapName();
            case SELECT_MODE -> switch (mode) {
                case PVE_ONE_VS_ONE -> "单车对抗 · AI 难度 " + difficulty.getDisplayName();
                case PVE_ONE_VS_MANY -> "单车迎战多辆坦克 · AI 难度 " + difficulty.getDisplayName();
                case PVP_LOCAL -> "两名玩家各操控一辆坦克，同屏对战";
            };
            case SELECT_MAP -> MAP_DESCRIPTIONS[mapIndex];
            case LEADERBOARD -> "查看本地对战成绩与排行";
            case CONTROLS -> "WASD / 方向键移动 · J / Enter 开火";
            case EXIT -> "结束本次战术演练";
        };
    }

    /**
     * 用与绘制相同的纸面轮廓判断鼠标命中的入口。
     * @param x 去掉相机位移的横坐标
     * @param y 去掉相机位移的纵坐标
     * @return 命中的入口索引，没有命中时返回 -1
     */
    private int hitRibbonIndex(double x, double y) {
        if (hitsRibbon(selectedIndex, x, y)) {
            return selectedIndex;
        }
        for (int index = ACTIONS.length - 1; index >= 0; index--) {
            if (index != selectedIndex && hitsRibbon(index, x, y)) {
                return index;
            }
        }
        return -1;
    }

    /**
     * 将指定条带变换到画布坐标后检测命中。
     * @param index 条带索引
     * @param x 去掉相机位移的横坐标
     * @param y 去掉相机位移的纵坐标
     * @return 坐标位于条带内时返回真
     */
    private boolean hitsRibbon(int index, double x, double y) {
        AffineTransform transform = MenuArtwork.ribbonTransform(index, ribbons[index].getValue());
        return transform.createTransformedShape(MenuArtwork.ribbonShape(!optionLabel(index).isEmpty(),
                index == selectedIndex)).contains(x, y);
    }

    /** 适配 Swing 的按键事件并请求重绘。 */
    private static final class MenuKeyAction extends AbstractAction {
        private static final long serialVersionUID = 1L;
        private final Runnable operation;

        /**
         * 保存按键需要执行的操作。
         * @param operation 键盘操作
         */
        MenuKeyAction(Runnable operation) {
            this.operation = operation;
        }

        /**
         * 执行绑定的菜单操作。
         * @param event Swing 按键事件
         */
        @Override
        public void actionPerformed(ActionEvent event) {
            operation.run();
        }
    }

    /** 将鼠标移动和点击映射到菜单或预告信操作。 */
    private final class MenuMouse extends MouseAdapter {
        /** 创建鼠标事件适配器。 */
        MenuMouse() {
        }

        /**
         * 鼠标移动到条带上时更新选择。
         * @param event 鼠标移动事件
         */
        @Override
        public void mouseMoved(MouseEvent event) {
            if (callingCardActive || getWidth() == 0 || getHeight() == 0) {
                return;
            }
            int index = hitRibbonIndex(canvasX(event), canvasY(event));
            if (index >= 0) {
                select(index);
            }
        }

        /**
         * 左键点击确认条带、开启预告信或关闭预告信。
         * @param event 鼠标点击事件
         */
        @Override
        public void mouseClicked(MouseEvent event) {
            if (event.getButton() != MouseEvent.BUTTON1 || getWidth() == 0 || getHeight() == 0) {
                return;
            }
            requestFocusInWindow();
            if (callingCardActive) {
                dismissCallingCard();
                return;
            }
            double x = canvasX(event);
            double y = canvasY(event);
            if (MenuArtwork.hitsCardBadge(x, y)) {
                triggerCallingCard();
                return;
            }
            int index = hitRibbonIndex(x, y);
            if (index >= 0) {
                select(index);
                confirmSelection();
            }
        }

        /**
         * 将鼠标横坐标还原到受到相机位移前的画布坐标。
         * @param event 鼠标事件
         * @return 画布横坐标
         */
        private double canvasX(MouseEvent event) {
            return event.getX() * (double) GameConfig.WINDOW_WIDTH / getWidth() - camera.getValue();
        }

        /**
         * 将鼠标纵坐标还原到受到相机位移前的画布坐标。
         * @param event 鼠标事件
         * @return 画布纵坐标
         */
        private double canvasY(MouseEvent event) {
            return event.getY() * (double) GameConfig.WINDOW_HEIGHT / getHeight() + camera.getValue() * 0.45;
        }
    }
}
