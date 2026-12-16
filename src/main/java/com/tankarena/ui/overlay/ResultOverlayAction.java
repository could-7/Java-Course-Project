package com.tankarena.ui.overlay;

/** 定义结算覆盖层从左到右排列的操作。 */
public enum ResultOverlayAction {
    PRIMARY_CONTINUE("下一回合", "NEXT"),
    LEADERBOARD("排行榜", "RANKING"),
    RETURN_TO_MENU("返回主菜单", "MENU");

    private final String title;
    private final String tag;

    /**
     * 创建带有中英文标签的结算操作。
     * @param title 中文标题
     * @param tag 英文标签
     */
    ResultOverlayAction(String title, String tag) {
        this.title = title;
        this.tag = tag;
    }

    /**
     * 获取操作的默认中文标题。
     * @return 中文标题
     */
    public String getTitle() {
        return title;
    }

    /**
     * 获取操作的默认英文标签。
     * @return 英文标签
     */
    public String getTag() {
        return tag;
    }
}
