package com.tankarena;

import com.tankarena.config.AiDifficulty;
import com.tankarena.config.GameConfig;
import com.tankarena.config.GameMode;
import com.tankarena.config.PowerUpType;

/**
 * 成员 B 负责的 AI、地图加载与对局流程模块单元测试套件。
 * 当前验证公共配置与对局规则契约，后续由成员 B 在此扩展地图解析、AI 策略与三局两胜测试。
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
}
