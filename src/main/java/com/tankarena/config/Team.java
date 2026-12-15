package com.tankarena.config;

/**
 * 对战阵营枚举，用于标识蓝方与红方。
 */
public enum Team {

    /**
     * 蓝方阵营。
     */
    BLUE("蓝方"),

    /**
     * 红方阵营。
     */
    RED("红方");

    /**
     * 阵营的中文展示名。
     */
    private final String displayName;

    /**
     * 构造阵营枚举实例。
     *
     * @param displayName 阵营的中文展示名
     */
    Team(String displayName) {
        this.displayName = displayName;
    }

    /**
     * 获取当前阵营的中文展示名。
     *
     * @return 阵营的中文展示名
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * 获取当前阵营对应的敌对阵营。
     *
     * @return 当前为蓝方时返回红方，当前为红方时返回蓝方
     */
    public Team opposite() {
        return this == BLUE ? RED : BLUE;
    }
}
