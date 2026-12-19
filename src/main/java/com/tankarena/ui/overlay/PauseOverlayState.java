package com.tankarena.ui.overlay;

/**
 * 保存暂停覆盖层绘制所需的比赛快照。
 * @param modeLabel 对战模式名称
 * @param mapName 地图名称
 * @param roundLabel 当前回合标签
 * @param blueScore 蓝方比分
 * @param redScore 红方比分
 * @param elapsedSeconds 已用比赛时间，单位为秒
 * @param selectedIndex 当前选项索引，从零开始
 */
public record PauseOverlayState(String modeLabel, String mapName, String roundLabel,
                                int blueScore, int redScore, double elapsedSeconds, int selectedIndex) {
    /**
     * 创建比赛快照，补全空白标签并限制选项索引。
     * @param modeLabel 对战模式名称
     * @param mapName 地图名称
     * @param roundLabel 当前回合标签
     * @param blueScore 蓝方比分
     * @param redScore 红方比分
     * @param elapsedSeconds 已用比赛时间，单位为秒
     * @param selectedIndex 当前选项索引，从零开始
     */
    public PauseOverlayState {
        modeLabel = OverlayArt.label(modeLabel, "未知模式");
        mapName = OverlayArt.label(mapName, "未知地图");
        roundLabel = OverlayArt.label(roundLabel, "—");
        selectedIndex = OverlayArt.selection(selectedIndex, PauseOverlayAction.values().length);
    }
}
