package com.tankarena.ui;

/**
 * 【补齐说明】本类（接口）由 AI 助手按 M1 联调需求补齐，供战斗画布向主窗口发出导航请求，
 * 使战斗画面不需要直接持有或依赖主窗口具体类型。
 */
public interface BattleNavigationListener {

    /**
     * 请求结束当前对局并返回主菜单。
     */
    void onReturnToMenuRequested();

    /**
     * 请求打开战绩排行榜界面。
     */
    void onLeaderboardRequested();

    /**
     * 请求打开操作说明界面。
     */
    void onControlsRequested();
}
