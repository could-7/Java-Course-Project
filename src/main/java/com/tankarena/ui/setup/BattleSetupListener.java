package com.tankarena.ui.setup;

/** 接收部署界面的确认和返回操作。 */
public interface BattleSetupListener {
    /**
     * 确认当前对战配置。
     * @param selection 确认时的配置快照
     */
    void onConfirm(BattleSetupSelection selection);

    /** 返回上一级界面。 */
    void onBack();
}
