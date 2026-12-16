package com.tankarena;

import com.tankarena.config.AiDifficulty;
import com.tankarena.config.GameConfig;
import com.tankarena.config.GameMode;
import com.tankarena.config.GameState;
import com.tankarena.config.PowerUpType;
import com.tankarena.config.Team;
import com.tankarena.event.GameEvent;
import com.tankarena.event.GameEventBus;
import com.tankarena.event.GameEventType;
import com.tankarena.math.RectBounds;
import com.tankarena.math.Vector2D;
import com.tankarena.ui.menu.MenuAction;
import com.tankarena.ui.menu.PersonaMenuPanel;
import com.tankarena.ui.render.ArenaRenderSnapshot;
import com.tankarena.ui.render.ArenaSceneRenderer;
import com.tankarena.ui.render.BulletVisualState;
import com.tankarena.ui.render.HudVisualState;
import com.tankarena.ui.render.PowerUpVisualState;
import com.tankarena.ui.render.TankVisualState;
import com.tankarena.ui.theme.ArenaTheme;
import com.tankarena.ui.vfx.SpringValue;
import com.tankarena.ui.vfx.VisualEffectManager;

import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * 成员 C 负责的界面、音效与本地排行榜存储模块单元测试套件。
 * 验证窗口布局、游戏状态、事件特效和离屏场景渲染。
 */
public final class UiStorageTests {

    /**
     * 私有构造方法，禁止外部实例化测试工具类。
     */
    private UiStorageTests() {
    }

    /**
     * 执行成员 C 模块的全部断言测试用例。
     */
    public static void runAll() {
        testUiLayoutAndStateContracts();
        testSpringValue();
        testEventEffects();
        testSceneRendering();
        testMenuNavigationAndOptions();
        testMenuConfirmation();
        testMenuInputBindings();
        testCallingCardRendering();
        System.out.println("[PASS] UiStorageTests 全部断言通过");
    }

    /**
     * 验证窗口尺寸、HUD 高度、界面流程状态枚举以及结算事件元数据契约。
     */
    private static void testUiLayoutAndStateContracts() {
        assert GameConfig.WINDOW_WIDTH == 960 : "主窗口宽度应为 960";
        assert GameConfig.HUD_HEIGHT == 48 : "底部 HUD 高度应为 48";
        assert GameConfig.WINDOW_HEIGHT == 648 : "主窗口总高度应为 648";
        assert GameState.values().length == 5 : "游戏状态机应包含 5 个核心状态";

        GameEvent matchEnded = GameEvent.matchEnded(Team.BLUE, "蓝方以 2:0 获胜");
        assert matchEnded.getType() == GameEventType.MATCH_ENDED : "对局结束事件类型不匹配";
        assert matchEnded.getTeam() == Team.BLUE : "获胜阵营应为蓝方";
        assert matchEnded.getDetail() != null && !matchEnded.getDetail().isEmpty() : "结算事件应保留描述文本";
    }

    /** 验证弹簧收敛、响应冲量，以及重置时消除残余速度。 */
    private static void testSpringValue() {
        SpringValue spring = new SpringValue(280, 22);
        spring.setTarget(8);
        for (int frame = 0; frame < 120; frame++) {
            spring.update(GameConfig.FIXED_TIME_STEP);
        }
        assert Math.abs(spring.getValue() - 8) < 0.001 : "弹簧应收敛到设定目标";
        spring.impulse(84);
        assert spring.getVelocity() > 80 : "冲量应直接改变速度";
        spring.update(GameConfig.FIXED_TIME_STEP);
        assert spring.getValue() > 8.5 : "冲量应产生可见位移";
        spring.snapTo(0);
        spring.update(GameConfig.FIXED_TIME_STEP);
        assert spring.getValue() == 0 && spring.getVelocity() == 0 : "重置应将弹簧停稳";
    }

    /** 逐一验证六类特效可通过真实事件总线生成并清理。 */
    private static void testEventEffects() {
        GameEventBus eventBus = new GameEventBus();
        VisualEffectManager effects = new VisualEffectManager();
        eventBus.subscribe(effects);
        Vector2D position = Vector2D.of(350, 220);
        List<GameEvent> events = List.of(
                GameEvent.bulletFired(position, Team.BLUE, "blue"),
                GameEvent.bulletBounced(position, Team.BLUE, "bullet"),
                GameEvent.tankHit(position, Team.RED, "bullet", "red"),
                GameEvent.tankDestroyed(position, Team.RED, "bullet", "red"),
                GameEvent.powerUpSpawned(position, PowerUpType.SHIELD),
                GameEvent.powerUpPicked(position, Team.BLUE, "blue", PowerUpType.TRIPLE_SHOT));
        for (GameEvent event : events) {
            eventBus.publish(event);
            assert effects.getActiveEffectCount() > 0 : "应生成事件特效 " + event.getType();
            effects.update(GameConfig.FIXED_TIME_STEP);
            if (event.getType() == GameEventType.BULLET_BOUNCED
                    || event.getType() == GameEventType.TANK_HIT
                    || event.getType() == GameEventType.TANK_DESTROYED) {
                assert Math.abs(effects.getShakeOffset().getX()) > 0.1 : "碰撞应产生横向抖动";
                assert Math.abs(effects.getShakeOffset().getY()) > 0.1 : "碰撞应产生纵向抖动";
            }
            for (int frame = 0; frame < 240; frame++) {
                effects.update(GameConfig.FIXED_TIME_STEP);
            }
            assert effects.getActiveEffectCount() == 0 : "特效到期后应被移除 " + event.getType();
            assert effects.getShakeOffset().equals(Vector2D.of(0, 0)) : "相机应回到原点";
        }
        eventBus.publish(GameEvent.tankDestroyed(position, Team.RED, "bullet", "red"));
        effects.update(GameConfig.FIXED_TIME_STEP);
        effects.clear();
        assert effects.getActiveEffectCount() == 0 : "清空应立即移除特效";
        assert effects.getShakeOffset().equals(Vector2D.of(0, 0)) : "清空应立即重置相机";
    }

    /** 验证快照列表防御性复制、完整离屏绘制及白闪不影响战况栏。 */
    private static void testSceneRendering() {
        List<Vector2D> trail = new ArrayList<>(List.of(Vector2D.of(240, 150), Vector2D.of(270, 180)));
        BulletVisualState bullet = new BulletVisualState("bullet", Team.BLUE, Vector2D.of(310, 180),
                Vector2D.of(1, 0), trail, 3);
        trail.clear();
        assert bullet.trailPoints().size() == 2 : "轨迹应保留不可变的副本";

        List<RectBounds> walls = new ArrayList<>(List.of(new RectBounds(120, 120, 40, 40)));
        TankVisualState tank = new TankVisualState("blue", Team.BLUE, Vector2D.of(220, 280),
                0.5, 0.8, 3, 3, 1, true, 2, 2.5, 0, 3, null, true);
        List<PowerUpVisualState> powerUps = List.of(
                new PowerUpVisualState("shield", PowerUpType.SHIELD, Vector2D.of(470, 300), 0),
                new PowerUpVisualState("speed", PowerUpType.SPEED_BOOST, Vector2D.of(523, 300), 1),
                new PowerUpVisualState("triple", PowerUpType.TRIPLE_SHOT, Vector2D.of(576, 300), 2));
        HudVisualState hud = new HudVisualState("人机对战", "第 1 回合",
                3, 3, 1, 0, 2, 3, 0, 1, 65.2, null, false);
        ArenaRenderSnapshot snapshot = new ArenaRenderSnapshot(walls, List.of(tank),
                List.of(bullet), powerUps, hud, 0.5);
        walls.clear();
        assert snapshot.walls().size() == 1 : "墙体列表应保留不可变的副本";

        BufferedImage image = new BufferedImage(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT,
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            ArenaSceneRenderer renderer = new ArenaSceneRenderer();
            VisualEffectManager effects = new VisualEffectManager();
            renderer.render(graphics, snapshot, effects);
            assert image.getRGB(140, 140) == ArenaTheme.WALL_FACE.getRGB() : "应绘制墙体正面";
            assert image.getRGB(310, 180) == ArenaTheme.BULLET_CORE.getRGB() : "应绘制白色弹头";
            assert (image.getRGB(20, 80) >>> 24) == 255 : "应绘制不透明背景";
            int arenaPixel = image.getRGB(20, 80);
            int hudPixel = image.getRGB(894, 645);
            assert hudPixel == ArenaTheme.HUD_BACKGROUND.getRGB() : "应绘制战况栏";

            effects.onEvent(GameEvent.tankDestroyed(Vector2D.of(380, 390), Team.RED, "bullet", "red"));
            renderer.render(graphics, snapshot, effects);
            assert image.getRGB(20, 80) != arenaPixel : "击毁时应叠加全场白闪";
            assert image.getRGB(894, 645) == hudPixel : "白闪不应盖到战况栏";

            effects.update(2 * GameConfig.FIXED_TIME_STEP);
            BufferedImage overlay = new BufferedImage(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT,
                    BufferedImage.TYPE_INT_ARGB);
            Graphics2D overlayGraphics = overlay.createGraphics();
            try {
                effects.renderPostOverlay(overlayGraphics);
                assert overlay.getRGB(20, 80) == 0 : "两帧后应移除击毁白闪";
            } finally {
                overlayGraphics.dispose();
            }
        } finally {
            graphics.dispose();
        }
    }

    /** 验证选单首尾回绕以及对战配置和地图的双向循环。 */
    private static void testMenuNavigationAndOptions() {
        PersonaMenuPanel menu = new PersonaMenuPanel();
        assert menu.getPreferredSize().width == GameConfig.WINDOW_WIDTH : "菜单宽度应与窗口一致";
        assert menu.getPreferredSize().height == GameConfig.WINDOW_HEIGHT : "菜单高度应与窗口一致";
        assert menu.isFocusable() : "菜单应能接收键盘焦点";
        assert menu.getSelectedAction() == MenuAction.START_BATTLE : "默认应选中开始对战";
        menu.moveSelection(-1);
        assert menu.getSelectedAction() == MenuAction.EXIT : "向上越过首项应回绕到退出游戏";
        menu.moveSelection(1);
        assert menu.getSelectedAction() == MenuAction.START_BATTLE : "向下越过末项应回绕到开始对战";

        menu.moveSelection(1);
        assert menu.getSelectedAction() == MenuAction.SELECT_MODE : "第二项应为模式与难度";
        menu.cycleOption(1);
        assert menu.getSelectedDifficulty() == AiDifficulty.HARD : "首次切换应增加人机难度";
        menu.cycleOption(1);
        assert menu.getSelectedMode() == GameMode.PVE_ONE_VS_MANY : "达到最高难度后应进入下一模式";
        assert menu.getSelectedDifficulty() == AiDifficulty.EASY : "下一人机模式应从简单开始";
        menu.cycleOption(3);
        assert menu.getSelectedMode() == GameMode.PVP_LOCAL : "人机组合之后应进入双人同屏";
        menu.cycleOption(1);
        assert menu.getSelectedMode() == GameMode.PVE_ONE_VS_ONE : "双人同屏之后应回绕到首个人机模式";
        assert menu.getSelectedDifficulty() == AiDifficulty.EASY : "回绕后应选择首个难度";
        menu.cycleOption(-1);
        assert menu.getSelectedMode() == GameMode.PVP_LOCAL : "反向循环也应跨过模式边界";

        menu.moveSelection(1);
        assert menu.getSelectedAction() == MenuAction.SELECT_MAP : "第三项应为战术地图";
        menu.cycleOption(1);
        assert menu.getSelectedMapName().equals("02_ricochet_hall 跳弹回廊") : "向后切换应选中跳弹回廊";
        menu.cycleOption(-2);
        assert menu.getSelectedMapName().equals("04_twin_pillars 双柱阵地") : "地图应支持反向回绕";
        menu.cycleOption(1);
        assert menu.getSelectedMapName().equals("01_crossfire 交叉火力") : "末尾地图应回绕到第一张";
    }

    /** 验证确认事件携带当前配置，且预告信关闭操作不会确认菜单入口。 */
    private static void testMenuConfirmation() {
        PersonaMenuPanel menu = new PersonaMenuPanel();
        menu.moveSelection(1);
        menu.cycleOption(2);
        menu.moveSelection(1);
        menu.cycleOption(1);
        List<MenuAction> received = new ArrayList<>();
        menu.setMenuListener((action, mode, difficulty, mapName) -> {
            received.add(action);
            assert mode == GameMode.PVE_ONE_VS_MANY : "回调应收到选定模式";
            assert difficulty == AiDifficulty.EASY : "回调应收到选定人机难度";
            assert mapName.equals("02_ricochet_hall 跳弹回廊") : "回调应收到选定地图";
        });
        menu.confirmSelection();
        assert received.equals(List.of(MenuAction.SELECT_MAP)) : "确认应发送一次当前入口事件";
        assert menu.getStatusToast().contains(menu.getSelectedMapName()) : "确认提示应显示选中的地图";
        menu.triggerCallingCard();
        menu.moveSelection(1);
        assert menu.getSelectedAction() == MenuAction.SELECT_MAP : "预告信打开时应保留选中入口";
        menu.confirmSelection();
        assert !menu.isCallingCardActive() : "模态预告信应接受确认键关闭";
        assert received.size() == 1 : "关闭预告信不应发送菜单确认事件";
        menu.stepSimulation(3.0);
        assert menu.getStatusToast().isEmpty() : "确认提示应在限时结束后清除";
    }

    /** 验证窗口按键和缩放后的鼠标命中区域可以操作菜单和预告信。 */
    private static void testMenuInputBindings() {
        PersonaMenuPanel menu = new PersonaMenuPanel();
        menu.setSize(GameConfig.WINDOW_WIDTH / 2, GameConfig.WINDOW_HEIGHT / 2);
        invokeMenuKey(menu, KeyEvent.VK_S);
        invokeMenuKey(menu, KeyEvent.VK_D);
        assert menu.getSelectedAction() == MenuAction.SELECT_MODE : "S 键应向下选择";
        assert menu.getSelectedDifficulty() == AiDifficulty.HARD : "D 键应切换当前难度";
        invokeMenuKey(menu, KeyEvent.VK_E);
        assert menu.isCallingCardActive() : "E 键应打开预告信";
        invokeMenuKey(menu, KeyEvent.VK_ESCAPE);
        assert !menu.isCallingCardActive() : "ESC 键应关闭预告信";

        menu.dispatchEvent(new MouseEvent(menu, MouseEvent.MOUSE_MOVED, 0, 0, 70, 170, 0, false));
        assert menu.getSelectedAction() == MenuAction.SELECT_MAP : "鼠标应命中缩放后的地图条带";
        menu.dispatchEvent(new MouseEvent(menu, MouseEvent.MOUSE_CLICKED, 0, 0, 70, 170, 1, false,
                MouseEvent.BUTTON1));
        assert menu.getStatusToast().contains(menu.getSelectedMapName()) : "点击条带应确认当前选项";
        menu.dispatchEvent(new MouseEvent(menu, MouseEvent.MOUSE_CLICKED, 0, 0, 387, 31, 1, false,
                MouseEvent.BUTTON1));
        assert menu.isCallingCardActive() : "点击右上五角星应打开预告信";
        menu.dispatchEvent(new MouseEvent(menu, MouseEvent.MOUSE_CLICKED, 0, 0, 200, 200, 1, false,
                MouseEvent.BUTTON1));
        assert !menu.isCallingCardActive() : "点击卡片画布应关闭预告信";
    }

    /**
     * 在离屏测试中调用一个已注册的 Swing 窗口按键。
     * @param menu 菜单组件
     * @param keyCode 按键编号
     */
    private static void invokeMenuKey(PersonaMenuPanel menu, int keyCode) {
        Object key = menu.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(KeyStroke.getKeyStroke(keyCode, 0));
        assert key != null : "窗口按键应有绑定";
        menu.getActionMap().get(key).actionPerformed(new ActionEvent(menu, ActionEvent.ACTION_PERFORMED, "test"));
    }

    /** 验证预告信扫屏动画、完整离屏绘制以及关闭后恢复菜单画面。 */
    private static void testCallingCardRendering() {
        PersonaMenuPanel menu = new PersonaMenuPanel();
        PersonaMenuPanel normal = new PersonaMenuPanel();
        BufferedImage initialMenu = renderMenu(menu);
        assert initialMenu.getRGB(20, 20) != initialMenu.getRGB(530, 72) : "菜单应包含不同颜色的图层";
        menu.triggerCallingCard();
        assert menu.isCallingCardActive() : "触发后应进入预告信状态";
        BufferedImage openingCard = renderMenu(menu);
        for (int frame = 0; frame < 36; frame++) {
            menu.stepSimulation(GameConfig.FIXED_TIME_STEP);
            normal.stepSimulation(GameConfig.FIXED_TIME_STEP);
        }
        BufferedImage fullCard = renderMenu(menu);
        assert countMenuPixelChanges(openingCard, fullCard) > 4000 : "时间步应推进预告信扫屏";
        assert countMenuPixelChanges(renderMenu(normal), fullCard) > 4000 : "完整预告信应明显区别于菜单";

        menu.dismissCallingCard();
        assert !menu.isCallingCardActive() : "关闭后应离开预告信状态";
        for (int frame = 0; frame < 90; frame++) {
            menu.stepSimulation(GameConfig.FIXED_TIME_STEP);
            normal.stepSimulation(GameConfig.FIXED_TIME_STEP);
        }
        assert countMenuPixelChanges(renderMenu(normal), renderMenu(menu)) == 0 : "扫屏收回后应恢复菜单画面";
    }

    /**
     * 将菜单绘制到透明离屏画布并检查采样点已被填充。
     * @param menu 待绘制菜单
     * @return 绘制后的图像
     */
    private static BufferedImage renderMenu(PersonaMenuPanel menu) {
        BufferedImage image = new BufferedImage(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT,
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            menu.renderTo(graphics);
        } finally {
            graphics.dispose();
        }
        for (int y = 0; y < image.getHeight(); y += 8) {
            for (int x = 0; x < image.getWidth(); x += 8) {
                assert image.getRGB(x, y) >>> 24 == 255 : "菜单应覆盖整个离屏画布";
            }
        }
        return image;
    }

    /**
     * 在两个菜单画面中以相同网格采样并统计变化。
     * @param first 第一张菜单画面
     * @param second 第二张菜单画面
     * @return 颜色不相同的采样点数量
     */
    private static int countMenuPixelChanges(BufferedImage first, BufferedImage second) {
        int differences = 0;
        for (int y = 0; y < first.getHeight(); y += 8) {
            for (int x = 0; x < first.getWidth(); x += 8) {
                if (first.getRGB(x, y) != second.getRGB(x, y)) {
                    differences++;
                }
            }
        }
        return differences;
    }
}
