package com.tankarena.config;

/**
 * 表示玩家选择的对战模式，供菜单和对局初始化使用。
 */
public enum GameMode {

    /** 一名本地玩家与一名 AI 对战。 */
    PVE_ONE_VS_ONE("1v1 人机对战", false),

    /** 一名本地玩家与多名 AI 对战。 */
    PVE_ONE_VS_MANY("1v多 人机对战", false),

    /** 两名本地玩家共用一个屏幕对战。 */
    PVP_LOCAL("双人同屏对战", true);

    /** 用于界面显示的中文名称。 */
    private final String displayName;

    /** 是否由两名本地玩家同屏对战。 */
    private final boolean twoPlayerLocal;

    /**
     * 保存该枚举值对应的显示名称和本地双人标记。
     *
     * @param displayName 用于界面显示的中文名称
     * @param twoPlayerLocal 是否由两名本地玩家同屏对战
     */
    GameMode(String displayName, boolean twoPlayerLocal) {
        this.displayName = displayName;
        this.twoPlayerLocal = twoPlayerLocal;
    }

    /**
     * 获取当前枚举值的中文显示名称。
     *
     * @return 用于界面显示的中文名称
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * 判断当前模式是否需要两名本地玩家同屏对战。
     *
     * @return 双人同屏模式返回 {@code true}，人机模式返回 {@code false}
     */
    public boolean isTwoPlayerLocal() {
        return twoPlayerLocal;
    }
}
