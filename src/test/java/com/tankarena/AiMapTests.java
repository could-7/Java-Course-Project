package com.tankarena;

import com.tankarena.ai.AiController;
import com.tankarena.ai.EasyAiStrategy;
import com.tankarena.ai.HardAiStrategy;
import com.tankarena.ai.NormalAiStrategy;
import com.tankarena.config.AiDifficulty;
import com.tankarena.config.GameConfig;
import com.tankarena.config.GameMode;
import com.tankarena.config.GameState;
import com.tankarena.config.PowerUpType;
import com.tankarena.config.Team;
import com.tankarena.controller.ControlCommand;
import com.tankarena.engine.GameWorld;
import com.tankarena.event.GameEvent;
import com.tankarena.event.GameEventBus;
import com.tankarena.event.GameEventType;
import com.tankarena.map.ArenaMap;
import com.tankarena.map.MapLoader;
import com.tankarena.map.MapParseException;
import com.tankarena.map.TextMapLoader;
import com.tankarena.match.MatchRule;
import com.tankarena.match.MatchSession;
import com.tankarena.match.PowerUpSpawnRequest;
import com.tankarena.match.PowerUpSpawner;
import com.tankarena.math.Vector2D;
import com.tankarena.model.Tank;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * 成员 B 负责的 AI、地图加载与对局流程模块单元测试套件。
 * 覆盖公共配置契约、4 张外部文本战术地图解析、双阶段加载与容错回退、非法格式异常校验。
 */
public final class AiMapTests {

    /**
     * 私有构造方法，禁止外部实例化测试工具类。
     */
    private AiMapTests() {
    }

    /**
     * 执行成员 B 模块的全部断言测试用例。
     */
    public static void runAll() {
        testAiAndMatchConfigContracts();
        testLoadAllOfficialMaps();
        testDualStageAndCustomMapLoading();
        testMapFormatValidationErrors();
        testMatchSessionBestOfThreeLifecycle();
        testPowerUpSpawnerScheduling();
        testAiStrategiesAndRicochetAiming();
        System.out.println("[PASS] AiMapTests 全部断言通过");
    }

    /**
     * 验证 AI 难度、对战模式、道具种类以及地图网格与三局两胜基础契约。
     */
    private static void testAiAndMatchConfigContracts() {
        assert AiDifficulty.values().length == 3 : "人机难度应包含简单、普通、困难 3 档";
        assert !GameMode.PVE_ONE_VS_ONE.isTwoPlayerLocal() : "1v1 人机模式不应为本地双人模式";
        assert !GameMode.PVE_ONE_VS_MANY.isTwoPlayerLocal() : "1v多 人机模式不应为本地双人模式";
        assert GameMode.PVP_LOCAL.isTwoPlayerLocal() : "双人同屏模式应标记为本地双人";
        assert PowerUpType.values().length == 3 : "战场道具应包含护盾、加速、散射 3 种";
        assert GameConfig.GRID_COLUMNS == 24 && GameConfig.GRID_ROWS == 15 : "标准文本地图尺寸应为 24x15";
        assert GameConfig.ROUNDS_TO_WIN == 2 : "三局两胜所需胜场应为 2";
    }

    /**
     * 验证 4 张标准外部战术地图均可正确解析，且尺寸、墙体查询与出生点准确无误。
     */
    private static void testLoadAllOfficialMaps() {
        Path externalDir = resolveProjectMapsDirectory();
        MapLoader loader = new TextMapLoader(externalDir);
        List<String> expectedIds = List.of(
                "01_crossfire", "02_ricochet_hall", "03_fortress_core", "04_twin_pillars"
        );

        List<String> availableIds = loader.listAvailableMapIds();
        for (String expectedId : expectedIds) {
            assert availableIds.contains(expectedId) : "可用地图列表应包含 " + expectedId;
            ArenaMap map;
            try {
                map = loader.loadById(expectedId);
            } catch (MapParseException ex) {
                throw new AssertionError("加载官方地图失败: " + expectedId + " -> " + ex.getMessage(), ex);
            }

            assert map.getColumns() == GameConfig.GRID_COLUMNS : "地图列数应为 24";
            assert map.getRows() == GameConfig.GRID_ROWS : "地图行数应为 15";
            assert map.getPixelWidth() == GameConfig.ARENA_WIDTH : "地图像素宽度应为 960";
            assert map.getPixelHeight() == GameConfig.ARENA_HEIGHT : "地图像素高度应为 600";
            assert map.isWallAtTile(0, 0) : "左上角外圈必须是墙体";
            assert map.isWallAtTile(23, 14) : "右下角外圈必须是墙体";
            assert map.isWallAtTile(-1, 5) : "越界网格应视为墙体";
            assert map.isWallAtPosition(Vector2D.of(10.0, 10.0)) : "外圈墙体像素位置应判定为墙体";
            assert !map.isWallAtPosition(map.getPlayerOneSpawn()) : "玩家 1 出生点不能位于墙体内";
            assert !map.isWallAtPosition(map.getPlayerTwoSpawn()) : "玩家 2 出生点不能位于墙体内";
            assert map.getExtraEnemySpawns().size() == 2 : expectedId + " 应包含 2 个额外敌方出生点 E";
            assert map.getPowerUpSpawns().size() == 2 : expectedId + " 应包含 2 个道具推荐刷新点 P";
            assert map.getWallBounds().size() >= 74 : "地图至少应包含外圈 74 块封边墙体";
        }
    }

    /**
     * 验证外部自定义地图加载、空格归一化、无 P 点时自动回退空地以及损坏文件安全兜底。
     */
    private static void testDualStageAndCustomMapLoading() {
        Path tempDir = null;
        try {
            tempDir = Files.createTempDirectory("tankarena-map-test-");
            List<String> customLines = new ArrayList<>();
            customLines.add("\uFEFF########################");
            for (int row = 1; row < 14; row++) {
                if (row == 7) {
                    customLines.add("# 1                  2 #");
                } else {
                    customLines.add("#                      #");
                }
            }
            customLines.add("########################");

            Path customFile = tempDir.resolve("99_custom_arena.txt");
            Files.write(customFile, customLines, StandardCharsets.UTF_8);

            Path brokenFile = tempDir.resolve("98_broken.txt");
            Files.writeString(brokenFile, "INVALID_MAP_DATA", StandardCharsets.UTF_8);

            TextMapLoader loader = new TextMapLoader(tempDir);
            assert loader.listAvailableMapIds().contains("99_custom_arena") : "应扫描到外部新增自定义地图";

            ArenaMap customMap = loader.loadById("99_custom_arena");
            assert customMap.getPowerUpSpawns().isEmpty() : "未配置 P 时显式道具点列表应为空";
            assert !customMap.getEffectivePowerUpSpawns().isEmpty() : "未配置 P 时应回退为可通行空地列表";
            assert customMap.getPlayerOneSpawn().equals(ArenaMap.tileCenter(2, 7, GameConfig.TILE_SIZE))
                    : "玩家 1 出生点坐标计算错误";

            // 损坏地图通过 loadOrDefault 应安全回退至默认地图 01_crossfire 而不抛异常。
            ArenaMap fallbackMap = loader.loadOrDefault("98_broken");
            assert "01_crossfire".equals(fallbackMap.getMapId()) : "损坏地图应回退至 01_crossfire";

            // 不存在的地图通过 loadById 应抛出 MapParseException。
            boolean caughtMissing = false;
            try {
                loader.loadById("non_existent_map");
            } catch (MapParseException expected) {
                caughtMissing = true;
            }
            assert caughtMissing : "加载不存在的地图应抛出 MapParseException";
        } catch (IOException | MapParseException ex) {
            throw new AssertionError("双阶段与自定义地图测试出现意外异常: " + ex.getMessage(), ex);
        } finally {
            if (tempDir != null) {
                deleteDirectoryQuietly(tempDir);
            }
        }
    }

    /**
     * 验证非法行数、列数、非法字符、外圈缺口、缺少/重复出生点及路径穿越均能抛出 {@link MapParseException}。
     */
    private static void testMapFormatValidationErrors() {
        List<String> validBase = createValidBaseLines();

        // 1. 行数不足
        assertParseFails("short_rows", validBase.subList(0, 14), "行数不足 15 行应抛出异常");

        // 2. 某行列数不对
        List<String> badWidth = new ArrayList<>(validBase);
        badWidth.set(3, "#....#");
        assertParseFails("bad_width", badWidth, "列数不足 24 列应抛出异常");

        // 3. 包含非法字符
        List<String> badChar = new ArrayList<>(validBase);
        badChar.set(2, "#..X...................#");
        assertParseFails("bad_char", badChar, "包含非法字符 X 应抛出异常");

        // 4. 外圈未封墙
        List<String> openBorder = new ArrayList<>(validBase);
        openBorder.set(0, "###########.############");
        assertParseFails("open_border", openBorder, "外圈存在非墙体字符应抛出异常");

        // 5. 缺少玩家 1 出生点
        List<String> missingP1 = new ArrayList<>(validBase);
        missingP1.set(7, "#....................2.#");
        assertParseFails("missing_p1", missingP1, "缺少玩家 1 出生点应抛出异常");

        // 6. 重复玩家 2 出生点
        List<String> duplicateP2 = new ArrayList<>(validBase);
        duplicateP2.set(6, "#...................2..#");
        assertParseFails("duplicate_p2", duplicateP2, "存在多个玩家 2 出生点应抛出异常");

        // 7. 路径穿越标识拦截
        TextMapLoader loader = new TextMapLoader(resolveProjectMapsDirectory());
        boolean caughtTraversal = false;
        try {
            loader.loadById("../secret");
        } catch (MapParseException expected) {
            caughtTraversal = true;
        }
        assert caughtTraversal : "包含路径穿越字符的地图标识应被拦截";
    }

    /**
     * 验证三局两胜对局状态机流转、暂停不计时、自动胜负判定与领域事件广播。
     */
    private static void testMatchSessionBestOfThreeLifecycle() {
        ArenaMap map = new TextMapLoader(resolveProjectMapsDirectory()).loadOrDefault("01_crossfire");
        GameEventBus bus = new GameEventBus();
        List<GameEvent> roundEvents = new ArrayList<>();
        List<GameEvent> matchEvents = new ArrayList<>();
        bus.subscribe(GameEventType.ROUND_ENDED, roundEvents::add);
        bus.subscribe(GameEventType.MATCH_ENDED, matchEvents::add);

        MatchRule rule = MatchRule.oneVsOne(AiDifficulty.NORMAL);
        MatchSession session = new MatchSession(rule, map, bus);
        assert session.getState() == GameState.MENU : "新会话初始状态应为 MENU";

        session.startMatch();
        assert session.getState() == GameState.PLAYING && session.getRoundNumber() == 1 : "开赛后应进入第 1 回合";

        session.tick(1.5);
        assert session.pause() && session.getState() == GameState.PAUSED : "战斗中应可切换为 PAUSED";
        session.tick(5.0);
        assert Math.abs(session.getRoundElapsedSeconds() - 1.5) < 1e-6 : "暂停期间不应累加回合计时";
        assert session.resume() && session.getState() == GameState.PLAYING : "暂停后应可恢复 PLAYING";

        // 第 1 回合：红方被击毁，蓝方 1:0 领先。
        Tank blueTank = new Tank("blue-1", Team.BLUE, map.getPlayerOneSpawn());
        Tank redTank = new Tank("red-1", Team.RED, map.getPlayerTwoSpawn());
        assert !session.evaluateRoundOutcome(List.of(blueTank, redTank)) : "双方均存活时不应结束回合";
        redTank.destroy();
        assert session.evaluateRoundOutcome(List.of(blueTank, redTank)) : "仅剩蓝方存活时应结束回合";
        assert session.getState() == GameState.ROUND_OVER : "未达 2 胜时应进入 ROUND_OVER";
        assert session.getBlueWins() == 1 && session.getRedWins() == 0 : "比分应为 1:0";
        assert roundEvents.size() == 1 && matchEvents.isEmpty() : "第 1 回合结束应发布 ROUND_ENDED 而非 MATCH_ENDED";

        // 第 2 回合：双方同归于尽（平局），比分保持 1:0。
        session.startNextRound();
        assert session.getRoundNumber() == 2 && session.getRoundElapsedSeconds() == 0.0 : "新回合应重置回合计时";
        session.finishRound(null);
        assert session.getState() == GameState.ROUND_OVER : "平局不应结束整场对局";
        assert session.getBlueWins() == 1 && session.getRedWins() == 0 : "平局不应增加任何一方胜场";

        // 第 3 回合：蓝方再胜，达到 2:0，进入 MATCH_OVER 并广播 MATCH_ENDED。
        session.startNextRound();
        session.tick(65.25);
        session.finishRound(Team.BLUE);
        assert session.getState() == GameState.MATCH_OVER : "先达 2 胜应进入 MATCH_OVER";
        assert session.getMatchWinner() == Team.BLUE : "最终胜者应为蓝方";
        assert matchEvents.size() == 1 && matchEvents.get(0).getTeam() == Team.BLUE : "应广播蓝方获胜的 MATCH_ENDED";
        assert "01:05.25".equals(MatchSession.formatElapsedTime(65.25)) : "HUD 计时格式化不正确";
    }

    /**
     * 验证道具刷新调度器的冷却计时、上限暂停、占据点避让与重置行为。
     */
    private static void testPowerUpSpawnerScheduling() {
        ArenaMap map = new TextMapLoader(resolveProjectMapsDirectory()).loadOrDefault("01_crossfire");
        PowerUpSpawner spawner = new PowerUpSpawner(map, 4.0, 2, new Random(42L));

        assert spawner.update(2.0, 0, List.of()).isEmpty() : "冷却未满时不应刷新道具";
        assert Math.abs(spawner.getRemainingCooldownSeconds() - 2.0) < 1e-6 : "剩余冷却时间应为 2.0 秒";

        // 达到上限时即使推进时间也不应刷新。
        assert spawner.update(5.0, 2, List.of()).isEmpty() : "场上道具已达上限时不应刷新";

        // 所有推荐刷新点均被占据时应延迟刷新，空出后立即刷新。
        List<Vector2D> allOccupied = map.getPowerUpSpawns();
        assert spawner.update(2.0, 0, allOccupied).isEmpty() : "全部刷新点被占据时不应重叠刷新";

        Optional<PowerUpSpawnRequest> spawned = spawner.update(0.1, 0, List.of(allOccupied.get(0)));
        assert spawned.isPresent() : "存在空闲刷新点时应成功生成刷新请求";
        assert spawned.get().getPosition().equals(allOccupied.get(1)) : "应避开被占据点并选择另一个空闲刷新点";
        assert Math.abs(spawner.getRemainingCooldownSeconds() - 4.0) < 1e-6 : "刷新成功后冷却应重置为完整间隔";
    }

    /**
     * 验证简单/普通/困难三档 AI 策略、运行时策略切换及困难 AI 隔墙一次反弹跳弹预判。
     */
    private static void testAiStrategiesAndRicochetAiming() {
        // 构造一张仅中央有一堵短竖墙隔开两辆坦克的测试地图，验证直线视野被挡时困难 AI 能打上下墙跳弹。
        List<String> lines = new ArrayList<>(15);
        lines.add("########################");
        for (int row = 1; row < 14; row++) {
            if (row >= 5 && row <= 9) {
                lines.add("#...........#..........#");
            } else if (row == 2) {
                lines.add("#.1..................2.#");
            } else {
                lines.add("#......................#");
            }
        }
        lines.add("########################");

        ArenaMap map;
        try {
            map = TextMapLoader.parseLines("ai_test_map", "AI 测试地图", lines);
        } catch (MapParseException ex) {
            throw new AssertionError("构造 AI 测试地图失败: " + ex.getMessage(), ex);
        }

        // 1. 清晰直线视野下：简单 AI 与普通 AI 均能开火。
        GameWorld openWorld = new GameWorld();
        Tank blueOpen = new Tank("p1", Team.BLUE, Vector2D.of(120.0, 100.0));
        Tank redOpen = new Tank("ai-1", Team.RED, Vector2D.of(480.0, 100.0));
        openWorld.addTank(blueOpen);
        openWorld.addTank(redOpen);

        AiController controller = new AiController(new EasyAiStrategy(map, new Random(7L)));
        ControlCommand easyCmd = controller.decide(redOpen, openWorld, GameConfig.FIXED_TIME_STEP);
        assert easyCmd.isFiring() : "简单 AI 在直线无遮挡且对齐八方向时应开火";

        controller.setStrategy(new NormalAiStrategy(map));
        ControlCommand normalCmd = controller.decide(redOpen, openWorld, GameConfig.FIXED_TIME_STEP);
        assert normalCmd.isFiring() && normalCmd.hasExplicitAimAngle() : "普通 AI 在清晰视线内应精准瞄准开火";
        assert normalCmd.getMoveDirection().isMoving() : "普通 AI 应向敌方机动";

        // 2. 中央竖墙阻挡直线视野时：普通 AI 不开火，困难 AI 通过上墙 1 次反弹找到跳弹角并开火。
        GameWorld blockedWorld = new GameWorld();
        Tank blueBehindWall = new Tank("p1", Team.BLUE, Vector2D.of(340.0, 260.0));
        Tank redBehindWall = new Tank("ai-hard", Team.RED, Vector2D.of(640.0, 260.0));
        blockedWorld.addTank(blueBehindWall);
        blockedWorld.addTank(redBehindWall);

        ControlCommand normalBlocked = new NormalAiStrategy(map).computeCommand(
                redBehindWall, blockedWorld, GameConfig.FIXED_TIME_STEP
        );
        assert !normalBlocked.isFiring() : "直线视野被墙遮挡时普通 AI 不应盲目开火";

        AiController hardController = AiController.forDifficulty(AiDifficulty.HARD, map);
        assert hardController.getStrategy() instanceof HardAiStrategy : "工厂方法应为 HARD 创建 HardAiStrategy";
        ControlCommand hardRicochet = hardController.decide(redBehindWall, blockedWorld, GameConfig.FIXED_TIME_STEP);
        assert hardRicochet.isFiring() && hardRicochet.hasExplicitAimAngle()
                : "困难 AI 在直线视野被遮挡时应通过 1 次反弹射线找到跳弹角并开火";

        // 3. 校验 AiController 拦截非法时间步长。
        for (double invalidDt : new double[]{-0.1, Double.NaN, Double.POSITIVE_INFINITY}) {
            boolean caught = false;
            try {
                hardController.decide(redBehindWall, blockedWorld, invalidDt);
            } catch (IllegalArgumentException expected) {
                caught = true;
            }
            assert caught : "AiController 应拦截非法时间步长: " + invalidDt;
        }
    }

    /**
     * 构造一份最小合法的 24×15 基准地图行列表供异常用例篡改测试。
     *
     * @return 合法的 15 行地图文本
     */
    private static List<String> createValidBaseLines() {
        List<String> lines = new ArrayList<>(15);
        lines.add("########################");
        for (int row = 1; row < 14; row++) {
            if (row == 7) {
                lines.add("#.1..................2.#");
            } else {
                lines.add("#......................#");
            }
        }
        lines.add("########################");
        return lines;
    }

    /**
     * 断言解析给定非法地图行时必须抛出 {@link MapParseException}。
     *
     * @param mapId 测试地图标识
     * @param lines 待解析的非法地图行
     * @param failureMessage 断言失败时的提示信息
     */
    private static void assertParseFails(String mapId, List<String> lines, String failureMessage) {
        boolean thrown = false;
        try {
            TextMapLoader.parseLines(mapId, mapId, lines);
        } catch (MapParseException expected) {
            thrown = true;
        }
        assert thrown : failureMessage;
    }

    /**
     * 定位当前项目的 {@code resources/maps} 目录，兼容从仓库根目录或父目录启动测试。
     *
     * @return 解析得到的外部地图目录路径
     */
    private static Path resolveProjectMapsDirectory() {
        Path direct = TextMapLoader.DEFAULT_EXTERNAL_DIR;
        if (Files.isDirectory(direct)) {
            return direct;
        }
        Path nested = Path.of("Java-Course-Project", "resources", "maps");
        if (Files.isDirectory(nested)) {
            return nested;
        }
        return direct;
    }

    /**
     * 静默清理测试过程中创建的临时目录及文件。
     *
     * @param directory 待清理的临时目录
     */
    private static void deleteDirectoryQuietly(Path directory) {
        try (var stream = Files.walk(directory)) {
            List<Path> paths = stream.sorted((a, b) -> b.compareTo(a)).toList();
            for (Path path : paths) {
                Files.deleteIfExists(path);
            }
        } catch (IOException ignored) {
            // 临时目录清理失败不影响测试断言结论。
        }
    }
}
