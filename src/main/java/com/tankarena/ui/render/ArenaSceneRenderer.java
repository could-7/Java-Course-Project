package com.tankarena.ui.render;

import com.tankarena.config.GameConfig;
import com.tankarena.math.RectBounds;
import com.tankarena.math.Vector2D;
import com.tankarena.ui.theme.ArenaTheme;
import com.tankarena.ui.vfx.VisualEffectManager;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;

/** 按世界背景、实体、特效、白闪与战况栏的顺序组成完整一帧。 */
public final class ArenaSceneRenderer {
    private final BackgroundRenderer background = new BackgroundRenderer();
    private final WallRenderer walls = new WallRenderer();
    private final TankRenderer tanks = new TankRenderer();
    private final BulletRenderer bullets = new BulletRenderer();
    private final PowerUpRenderer powerUps = new PowerUpRenderer();
    private final HudRenderer hud = new HudRenderer();
    private List<RectBounds> cachedWalls;
    private BufferedImage cachedTerrain;

    /** 创建场景渲染器及其各图层。 */
    public ArenaSceneRenderer() {
    }

    /**
     * 将快照与当前特效绘入逻辑尺寸为 960 × 648 的画布。
     * @param graphics 目标画布
     * @param snapshot 本帧的不可变视觉快照
     * @param effects 本帧的特效管理器
     */
    public void render(Graphics2D graphics, ArenaRenderSnapshot snapshot, VisualEffectManager effects) {
        BufferedImage terrain = terrainImage(snapshot.walls());
        Graphics2D frame = (Graphics2D) graphics.create();
        try {
            ArenaTheme.applyHighQualityHints(frame);
            Graphics2D camera = (Graphics2D) frame.create(0, 0, GameConfig.ARENA_WIDTH, GameConfig.ARENA_HEIGHT);
            try {
                Vector2D shake = effects.getShakeOffset();
                if (shake.getX() != 0 || shake.getY() != 0) {
                    // 用固定背景填补相机偏移可能露出的像素。
                    background.render(camera);
                }
                camera.translate(shake.getX(), shake.getY());
                camera.drawImage(terrain, 0, 0, null);
                for (PowerUpVisualState powerUp : snapshot.powerUps()) {
                    powerUps.render(camera, powerUp);
                }
                for (TankVisualState tank : snapshot.tanks()) {
                    tanks.render(camera, tank);
                }
                for (BulletVisualState bullet : snapshot.bullets()) {
                    bullets.render(camera, bullet);
                }
                effects.render(camera);
            } finally {
                camera.dispose();
            }
            effects.renderPostOverlay(frame);
            hud.render(frame, snapshot.hud());
        } finally {
            frame.dispose();
        }
    }

    /**
     * 只在墙体列表变化时重新合成固定背景与墙面。
     * @param bounds 本帧墙体边界
     * @return 合成后的地形图层
     */
    private synchronized BufferedImage terrainImage(List<RectBounds> bounds) {
        if (cachedTerrain == null || !bounds.equals(cachedWalls)) {
            BufferedImage updated = new BufferedImage(GameConfig.ARENA_WIDTH, GameConfig.ARENA_HEIGHT,
                    BufferedImage.TYPE_INT_RGB);
            Graphics2D terrain = updated.createGraphics();
            try {
                ArenaTheme.applyHighQualityHints(terrain);
                background.render(terrain);
                walls.render(terrain, bounds);
            } finally {
                terrain.dispose();
            }
            cachedWalls = bounds;
            cachedTerrain = updated;
        }
        return cachedTerrain;
    }
}
