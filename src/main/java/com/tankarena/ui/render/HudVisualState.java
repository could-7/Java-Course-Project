package com.tankarena.ui.render;

/**
 * 战况栏显示的比赛信息快照。
 * @param modeName 对局模式名
 * @param roundLabel 回合标签
 * @param blueHealth 蓝方当前生命
 * @param blueMaxHealth 蓝方最大生命
 * @param blueShield 蓝方剩余护盾
 * @param blueWins 蓝方胜场数
 * @param redHealth 红方当前生命
 * @param redMaxHealth 红方最大生命
 * @param redShield 红方剩余护盾
 * @param redWins 红方胜场数
 * @param elapsedSeconds 累计时间，单位为秒
 * @param statusBanner 可选的状态提示
 * @param paused 是否处于暂停状态
 */
public record HudVisualState(
        String modeName,
        String roundLabel,
        int blueHealth,
        int blueMaxHealth,
        int blueShield,
        int blueWins,
        int redHealth,
        int redMaxHealth,
        int redShield,
        int redWins,
        double elapsedSeconds,
        String statusBanner,
        boolean paused
) {
}
