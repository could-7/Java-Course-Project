package com.tankarena.ui.leaderboard;

/** 接收排行榜界面发出的导航请求。 */
@FunctionalInterface
public interface LeaderboardListener {
    /** 请求离开排行榜并返回主菜单。 */
    void onBackRequested();
}
