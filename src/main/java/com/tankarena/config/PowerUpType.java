package com.tankarena.config;

/**
 * 表示对局中可拾取的道具种类，供生成和展示道具时使用。
 */
public enum PowerUpType {

    /** 提供护盾效果。 */
    SHIELD("护盾"),

    /** 提供移动速度提升效果。 */
    SPEED_BOOST("加速"),

    /** 提供三发散射效果。 */
    TRIPLE_SHOT("散射");

    /** 用于界面显示的中文名称。 */
    private final String displayName;

    /**
     * 保存该枚举值对应的显示名称。
     *
     * @param displayName 用于界面显示的中文名称
     */
    PowerUpType(String displayName) {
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
