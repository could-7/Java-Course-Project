package com.tankarena.ui.overlay;

/** 定义暂停覆盖层从上到下排列的操作。 */
public enum PauseOverlayAction {
    RESUME("继续游戏", "RESUME"),
    RESTART_ROUND("重开回合", "RESTART"),
    CONTROLS("操作说明", "MANUAL"),
    RETURN_TO_MENU("返回主菜单", "MENU");

    private final String title;
    private final String tag;

    /**
     * 创建带有中英文标签的暂停操作。
     * @param title 中文标题
     * @param tag 英文标签
     */
    PauseOverlayAction(String title, String tag) {
        this.title = title;
        this.tag = tag;
    }

    /**
     * 获取操作的中文标题。
     * @return 中文标题
     */
    public String getTitle() {
        return title;
    }

    /**
     * 获取操作的英文标签。
     * @return 英文标签
     */
    public String getTag() {
        return tag;
    }
}
