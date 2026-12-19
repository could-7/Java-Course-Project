package com.tankarena.ui.overlay;

import com.tankarena.config.Team;

/**
 * 保存回合或整场比赛结算时的显示数据。
 * @param matchOver 整场比赛是否结束
 * @param winner 对应阶段的胜方，平局时为空
 * @param blueRoundsWon 蓝方获胜回合数
 * @param redRoundsWon 红方获胜回合数
 * @param modeLabel 对战模式名称
 * @param mapName 地图名称
 * @param durationSeconds 对应阶段的耗时，单位为秒
 * @param blueHits 蓝方命中次数
 * @param redHits 红方命中次数
 * @param headline 结算主标题
 * @param subtitle 结算副标题，可以为空
 * @param selectedIndex 当前选项索引，从零开始
 */
public record ResultOverlayState(boolean matchOver, Team winner, int blueRoundsWon, int redRoundsWon,
                                 String modeLabel, String mapName, double durationSeconds, int blueHits,
                                 int redHits, String headline, String subtitle, int selectedIndex) {
    /**
     * 创建结算快照，补全缺失标签并限制选项索引。
     * @param matchOver 整场比赛是否结束
     * @param winner 对应阶段的胜方，平局时为空
     * @param blueRoundsWon 蓝方获胜回合数
     * @param redRoundsWon 红方获胜回合数
     * @param modeLabel 对战模式名称
     * @param mapName 地图名称
     * @param durationSeconds 对应阶段的耗时，单位为秒
     * @param blueHits 蓝方命中次数
     * @param redHits 红方命中次数
     * @param headline 结算主标题
     * @param subtitle 结算副标题，可以为空
     * @param selectedIndex 当前选项索引，从零开始
     */
    public ResultOverlayState {
        modeLabel = OverlayArt.label(modeLabel, "未知模式");
        mapName = OverlayArt.label(mapName, "未知地图");
        String winnerLabel = winner == null ? "平局" : winner.getDisplayName() + "获胜";
        headline = OverlayArt.label(headline, winnerLabel);
        subtitle = OverlayArt.label(subtitle, "");
        selectedIndex = OverlayArt.selection(selectedIndex, ResultOverlayAction.values().length);
    }
}
