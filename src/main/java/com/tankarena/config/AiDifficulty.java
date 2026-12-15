package com.tankarena.config;

/**
 * 表示玩家选择的人机难度，供对局配置选用。
 */
public enum AiDifficulty {

    /** 简单难度。 */
    EASY("简单"),

    /** 普通难度。 */
    NORMAL("普通"),

    /** 困难难度。 */
    HARD("困难");

    /** 用于界面显示的中文名称。 */
    private final String displayName;

    /**
     * 保存该枚举值对应的显示名称。
     *
     * @param displayName 用于界面显示的中文名称
     */
    AiDifficulty(String displayName) {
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
