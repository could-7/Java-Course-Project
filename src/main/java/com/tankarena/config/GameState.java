package com.tankarena.config;

/**
 * 表示游戏当前所处的流程阶段，供界面和对局流程判断。
 */
public enum GameState {

    /** 正在显示主菜单。 */
    MENU("主菜单"),

    /** 当前小局正在进行。 */
    PLAYING("战斗中"),

    /** 当前小局已暂停，可以继续。 */
    PAUSED("已暂停"),

    /** 当前小局已结束，可以结算本局成绩。 */
    ROUND_OVER("小局结束"),

    /** 整场比赛已结束，可以展示最终结果。 */
    MATCH_OVER("整场结束");

    /** 用于界面显示的中文名称。 */
    private final String displayName;

    /**
     * 保存该枚举值对应的显示名称。
     *
     * @param displayName 用于界面显示的中文名称
     */
    GameState(String displayName) {
        this.displayName = displayName;
    }

    /**
     * 获取当前枚举值的中文显示名称。
     *
     * @return 用于界面显示的中文名称
     */
    public String getDisplayName() {
        return displayName;
    }
}
