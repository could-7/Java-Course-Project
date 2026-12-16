package com.tankarena.ui.menu;

/** 按显示顺序定义主菜单的六个入口。 */
public enum MenuAction {
    /** 开始一场对战。 */
    START_BATTLE("开始对战", "BATTLE"),
    /** 选择对战模式和人机难度。 */
    SELECT_MODE("模式与难度", "MODE & AI"),
    /** 选择战术地图。 */
    SELECT_MAP("战术地图", "MAPS"),
    /** 查看战绩排行。 */
    LEADERBOARD("战绩排行榜", "RANKING"),
    /** 查看操作和规则。 */
    CONTROLS("操作与规则", "MANUAL"),
    /** 触发退出操作。 */
    EXIT("退出游戏", "EXIT");

    /** 绘制在菜单条带上的中文标题。 */
    private final String title;
    /** 绘制在菜单条带上的英文标签。 */
    private final String tag;

    /**
     * 保存入口的中文标题和英文标签。
     * @param title 中文标题
     * @param tag 英文标签
     */
    MenuAction(String title, String tag) {
        this.title = title;
        this.tag = tag;
    }

    /**
     * 获取入口的中文标题。
     * @return 中文标题
     */
    public String getTitle() {
        return title;
    }

    /**
     * 获取入口的英文标签。
     * @return 英文标签
     */
    public String getTag() {
        return tag;
    }
}
