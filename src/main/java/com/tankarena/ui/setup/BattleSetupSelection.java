package com.tankarena.ui.setup;

import com.tankarena.config.AiDifficulty;
import com.tankarena.config.GameMode;

import java.util.Objects;

/** 保存确认时的模式、难度与地图。 */
public final class BattleSetupSelection {
    private final GameMode mode;
    private final AiDifficulty difficulty;
    private final MapPreviewItem map;

    /**
     * 创建不可变的对战配置。
     * @param mode 对战模式
     * @param difficulty 人机难度
     * @param map 所选地图
     * @throws NullPointerException 任一参数为空
     */
    public BattleSetupSelection(GameMode mode, AiDifficulty difficulty, MapPreviewItem map) {
        this.mode = Objects.requireNonNull(mode, "mode");
        this.difficulty = Objects.requireNonNull(difficulty, "difficulty");
        this.map = Objects.requireNonNull(map, "map");
    }

    /**
     * 获取对战模式。
     * @return 对战模式
     */
    public GameMode getMode() {
        return mode;
    }

    /**
     * 获取人机难度。
     * @return 人机难度
     */
    public AiDifficulty getDifficulty() {
        return difficulty;
    }

    /**
     * 获取所选地图。
     * @return 所选地图
     */
    public MapPreviewItem getMap() {
        return map;
    }
}
