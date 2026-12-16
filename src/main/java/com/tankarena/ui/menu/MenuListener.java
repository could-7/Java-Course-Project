package com.tankarena.ui.menu;

import com.tankarena.config.AiDifficulty;
import com.tankarena.config.GameMode;

/** 接收主菜单的确认事件及选定的对战配置。 */
@FunctionalInterface
public interface MenuListener {
    /**
     * 在用户确认一个菜单入口时执行相应操作。
     * @param action 确认的菜单入口
     * @param mode 当前对战模式
     * @param difficulty 当前保存的人机难度
     * @param mapName 当前地图的完整显示名称
     */
    void onActionTriggered(MenuAction action, GameMode mode, AiDifficulty difficulty, String mapName);
}
