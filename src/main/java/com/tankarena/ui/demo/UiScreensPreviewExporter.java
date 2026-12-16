package com.tankarena.ui.demo;

import com.tankarena.config.AiDifficulty;
import com.tankarena.config.GameConfig;
import com.tankarena.config.GameMode;
import com.tankarena.config.Team;
import com.tankarena.storage.ScoreRecord;
import com.tankarena.ui.leaderboard.LeaderboardPanel;
import com.tankarena.ui.manual.ControlsManualPanel;
import com.tankarena.ui.menu.PersonaMenuPanel;
import com.tankarena.ui.overlay.PauseOverlayRenderer;
import com.tankarena.ui.overlay.PauseOverlayState;
import com.tankarena.ui.overlay.ResultOverlayRenderer;
import com.tankarena.ui.overlay.ResultOverlayState;
import com.tankarena.ui.render.ArenaSceneRenderer;
import com.tankarena.ui.setup.BattleSetupPanel;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;

/** 离屏导出新增界面与覆盖层的 960×648 预览图，供人工视觉验收使用。 */
public final class UiScreensPreviewExporter {

    /** 禁止实例化预览导出工具类。 */
    private UiScreensPreviewExporter() {
    }

    /**
     * 将六个界面场景渲染为 960×648 PNG 文件并输出到指定目录。
     *
     * @param args 命令行参数，第一个参数为输出目录路径
     */
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("用法：UiScreensPreviewExporter <output-dir>");
            System.exit(1);
        }
        try {
            Path outputDir = Path.of(args[0]).toAbsolutePath().normalize();
            exportAll(outputDir);
            System.out.println("已导出 6 张预览图至：" + outputDir);
        } catch (IOException | InvalidPathException exception) {
            System.err.println("导出预览图失败：" + exception.getMessage());
            System.exit(1);
        }
    }

    /**
     * 生成全部六个界面的离屏 PNG 文件。
     *
     * @param outputDir 输出目录
     * @throws IOException 创建目录或写入图像失败时抛出
     */
    public static void exportAll(Path outputDir) throws IOException {
        Files.createDirectories(outputDir);

        ShowcaseTimeline timeline = new ShowcaseTimeline();
        for (int index = 0; index < 8; index++) {
            timeline.step();
        }
        ArenaSceneRenderer sceneRenderer = new ArenaSceneRenderer();

        exportMainMenu(outputDir.resolve("00_main_menu.png"));
        exportPauseOverlay(outputDir.resolve("01_pause_overlay.png"), sceneRenderer, timeline);
        exportRoundOverOverlay(outputDir.resolve("02_round_over_overlay.png"), sceneRenderer, timeline);
        exportMatchOverOverlay(outputDir.resolve("03_match_over_overlay.png"), sceneRenderer, timeline);
        exportLeaderboard(outputDir.resolve("04_leaderboard_panel.png"));
        exportManual(outputDir.resolve("05_controls_manual_panel.png"));
        exportBattleSetup(outputDir.resolve("06_battle_setup_panel.png"));
    }

    /**
     * 导出主菜单预览图（展示 Gemini 四角星徽彩蛋）。
     *
     * @param target 目标 PNG 路径
     * @throws IOException 写入 PNG 失败时抛出
     */
    private static void exportMainMenu(Path target) throws IOException {
        PersonaMenuPanel menu = new PersonaMenuPanel();
        menu.setSize(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
        menu.stepSimulation(0.6);
        BufferedImage image = createCanvas();
        Graphics2D graphics = image.createGraphics();
        try {
            menu.renderTo(graphics);
        } finally {
            graphics.dispose();
        }
        writePng(image, target);
    }

    /**
     * 导出暂停覆盖层预览图。
     *
     * @param target 目标 PNG 路径
     * @param sceneRenderer 战场渲染器
     * @param timeline 演示战场时间线
     * @throws IOException 写入 PNG 失败时抛出
     */
    private static void exportPauseOverlay(Path target, ArenaSceneRenderer sceneRenderer,
                                           ShowcaseTimeline timeline) throws IOException {
        BufferedImage image = createCanvas();
        Graphics2D graphics = image.createGraphics();
        try {
            sceneRenderer.render(graphics, timeline.snapshot(), timeline.effects());
            PauseOverlayRenderer overlay = new PauseOverlayRenderer();
            PauseOverlayState state = new PauseOverlayState(
                    "1v1 人机对战 · 普通",
                    "01_crossfire 交叉火力",
                    "第 2 / 3 回合",
                    1,
                    0,
                    47.0,
                    0);
            overlay.render(graphics, state, 0.75);
        } finally {
            graphics.dispose();
        }
        writePng(image, target);
    }

    /**
     * 导出单局回合结算覆盖层预览图。
     *
     * @param target 目标 PNG 路径
     * @param sceneRenderer 战场渲染器
     * @param timeline 演示战场时间线
     * @throws IOException 写入 PNG 失败时抛出
     */
    private static void exportRoundOverOverlay(Path target, ArenaSceneRenderer sceneRenderer,
                                               ShowcaseTimeline timeline) throws IOException {
        BufferedImage image = createCanvas();
        Graphics2D graphics = image.createGraphics();
        try {
            sceneRenderer.render(graphics, timeline.snapshot(), timeline.effects());
            ResultOverlayRenderer overlay = new ResultOverlayRenderer();
            ResultOverlayState state = new ResultOverlayState(
                    false,
                    Team.BLUE,
                    1,
                    0,
                    "1v1 人机对战",
                    "01_crossfire 交叉火力",
                    38.4,
                    5,
                    2,
                    "第 1 回合 · 蓝方获胜",
                    "精确跳弹命中敌方主炮，率先拿下一分",
                    0);
            overlay.render(graphics, state, 0.5);
        } finally {
            graphics.dispose();
        }
        writePng(image, target);
    }

    /**
     * 导出整场比赛胜利结算覆盖层预览图。
     *
     * @param target 目标 PNG 路径
     * @param sceneRenderer 战场渲染器
     * @param timeline 演示战场时间线
     * @throws IOException 写入 PNG 失败时抛出
     */
    private static void exportMatchOverOverlay(Path target, ArenaSceneRenderer sceneRenderer,
                                               ShowcaseTimeline timeline) throws IOException {
        BufferedImage image = createCanvas();
        Graphics2D graphics = image.createGraphics();
        try {
            sceneRenderer.render(graphics, timeline.snapshot(), timeline.effects());
            ResultOverlayRenderer overlay = new ResultOverlayRenderer();
            ResultOverlayState state = new ResultOverlayState(
                    true,
                    Team.BLUE,
                    2,
                    1,
                    "1v多 人机对战 · 困难",
                    "03_fortress_core 装甲堡垒",
                    112.7,
                    14,
                    9,
                    "蓝方赢得整场胜利",
                    "三局两胜制胜局 · 战术压制达成",
                    0);
            overlay.render(graphics, state, 1.1);
        } finally {
            graphics.dispose();
        }
        writePng(image, target);
    }

    /**
     * 导出战绩排行榜面板预览图。
     *
     * @param target 目标 PNG 路径
     * @throws IOException 写入 PNG 失败时抛出
     */
    private static void exportLeaderboard(Path target) throws IOException {
        LeaderboardPanel panel = new LeaderboardPanel();
        panel.setSize(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
        panel.setRecords(List.of(
                new ScoreRecord("Command-01", GameMode.PVE_ONE_VS_ONE, AiDifficulty.HARD,
                        "02_ricochet_hall 跳弹回廊", Team.BLUE, 2, 0, 54.3, "12-16 20:15"),
                new ScoreRecord("Phantom-Ace", GameMode.PVE_ONE_VS_MANY, AiDifficulty.NORMAL,
                        "03_fortress_core 装甲堡垒", Team.BLUE, 2, 0, 79.8, "12-16 19:50"),
                new ScoreRecord("Vanguard-P2", GameMode.PVP_LOCAL, null,
                        "01_crossfire 交叉火力", Team.RED, 1, 2, 68.5, "12-16 19:22"),
                new ScoreRecord("Steel-Fox", GameMode.PVE_ONE_VS_ONE, AiDifficulty.NORMAL,
                        "04_twin_pillars 双柱阵地", Team.BLUE, 2, 1, 95.2, "12-16 18:40"),
                new ScoreRecord("Rookie-07", GameMode.PVE_ONE_VS_ONE, AiDifficulty.EASY,
                        "01_crossfire 交叉火力", Team.BLUE, 2, 1, 118.0, "12-16 17:10")
        ));
        BufferedImage image = createCanvas();
        Graphics2D graphics = image.createGraphics();
        try {
            panel.renderScene(graphics);
        } finally {
            graphics.dispose();
        }
        writePng(image, target);
    }

    /**
     * 导出操作说明与规则图鉴面板预览图。
     *
     * @param target 目标 PNG 路径
     * @throws IOException 写入 PNG 失败时抛出
     */
    private static void exportManual(Path target) throws IOException {
        ControlsManualPanel panel = new ControlsManualPanel();
        panel.setSize(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
        panel.stepAnimation(0.95);
        BufferedImage image = createCanvas();
        Graphics2D graphics = image.createGraphics();
        try {
            panel.renderScene(graphics);
        } finally {
            graphics.dispose();
        }
        writePng(image, target);
    }

    /**
     * 导出战前战术部署与地图预览面板预览图。
     *
     * @param target 目标 PNG 路径
     * @throws IOException 写入 PNG 失败时抛出
     */
    private static void exportBattleSetup(Path target) throws IOException {
        BattleSetupPanel panel = new BattleSetupPanel();
        panel.setSize(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
        panel.setMode(GameMode.PVE_ONE_VS_MANY);
        panel.setDifficulty(AiDifficulty.HARD);
        panel.setSelectedMapIndex(1);
        panel.stepAnimation(0.45);
        BufferedImage image = createCanvas();
        Graphics2D graphics = image.createGraphics();
        try {
            panel.renderScene(graphics);
        } finally {
            graphics.dispose();
        }
        writePng(image, target);
    }

    /**
     * 创建标准逻辑分辨率的离屏画布。
     *
     * @return 960×648 RGB 离屏图像
     */
    private static BufferedImage createCanvas() {
        return new BufferedImage(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT, BufferedImage.TYPE_INT_RGB);
    }

    /**
     * 将离屏图像保存为 PNG 文件。
     *
     * @param image 已绘制完成的图像
     * @param target 目标 PNG 文件路径
     * @throws IOException 当前环境无 PNG 编码器或写入失败时抛出
     */
    private static void writePng(BufferedImage image, Path target) throws IOException {
        if (!ImageIO.write(image, "png", target.toFile())) {
            throw new IOException("当前环境没有可用的 PNG 编码器");
        }
    }
}
