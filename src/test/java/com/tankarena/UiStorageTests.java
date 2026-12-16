package com.tankarena;

import com.tankarena.config.GameConfig;
import com.tankarena.config.GameState;
import com.tankarena.config.Team;
import com.tankarena.event.GameEvent;
import com.tankarena.event.GameEventType;

/**
 * 成员 C 负责的界面、音效与本地排行榜存储模块单元测试套件。
 * 当前验证窗口布局、游戏状态与事件展示元数据契约，后续由成员 C 在此扩展音效与存档读写测试。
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
}
