package com.tankarena.ui.vfx;

import com.tankarena.config.GameConfig;
import com.tankarena.event.GameEvent;
import com.tankarena.event.GameEventType;
import com.tankarena.math.Vector2D;
import com.tankarena.ui.theme.ArenaTheme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

/** 保存一次事件特效的年龄，并按年龄计算各个矢量图形。 */
final class EffectBurst {
    private final GameEventType type;
    private final Vector2D position;
    private final Color color;
    private final double duration;
    private final double direction;
    private double age;

    /**
     * 从领域事件取得中心点和阵营或道具色。
     * @param event 特效的来源事件
     * @param duration 特效的总寿命，单位为秒
     */
    EffectBurst(GameEvent event, double duration) {
        this(event.getType(), event.getPosition(), event.getPowerUpType() == null
                ? ArenaTheme.teamBulletGlow(event.getTeam()) : ArenaTheme.powerUpColor(event.getPowerUpType()),
                duration, Double.NaN);
    }

    /**
     * 创建给定样式及旋转方向的特效。
     * @param type 事件类型
     * @param position 效果中心
     * @param color 特效识别色
     * @param duration 总寿命，单位为秒
     * @param direction 方向角度，径向效果使用 NaN
     */
    EffectBurst(GameEventType type, Vector2D position, Color color, double duration, double direction) {
        this.type = type;
        this.position = position;
        this.color = color;
        this.duration = duration;
        this.direction = direction;
    }

    /**
     * 推进特效寿命。
     * @param dt 经过的秒数
     * @return 特效是否已经结束
     */
    boolean advance(double dt) {
        age += dt;
        return age >= duration;
    }

    /**
     * 确定受击和击毁白闪的全屏透明度。
     * @return 透明度，零代表本帧没有白闪
     */
    int flashAlpha() {
        if (type == GameEventType.TANK_DESTROYED && age < 2 * GameConfig.FIXED_TIME_STEP) {
            return age < GameConfig.FIXED_TIME_STEP ? 39 : 19;
        }
        return type == GameEventType.TANK_HIT && age < GameConfig.FIXED_TIME_STEP ? 23 : 0;
    }

    /**
     * 绘制受击点上方短暂的纯白光核。
     * @param graphics 已对齐相机偏移的画布
     */
    void renderFlash(Graphics2D graphics) {
        if (flashAlpha() == 0) {
            return;
        }
        double radius = type == GameEventType.TANK_DESTROYED ? 26 - 370 * age : 12;
        double centerX = position.getX();
        double centerY = position.getY();
        graphics.setColor(ArenaTheme.FLASH_WHITE);
        graphics.fill(polygon(centerX - radius, centerY, centerX, centerY - radius * 0.58,
                centerX + radius, centerY, centerX, centerY + radius * 0.58));
    }

    /**
     * 根据来源事件绘制对应的特效构图。
     * @param graphics 世界坐标画布
     */
    void render(Graphics2D graphics) {
        Graphics2D burst = (Graphics2D) graphics.create();
        try {
            burst.translate(position.getX(), position.getY());
            double progress = age / duration;
            switch (type) {
                case BULLET_FIRED -> paintMuzzle(burst, progress);
                case BULLET_BOUNCED -> {
                    paintRing(burst, 10 + 42 * progress, 2.7 * remaining(progress), color);
                    paintSparks(burst, 7, 64, progress, color);
                    paintStar(burst, 34 * remaining(age / 0.15), color);
                }
                case TANK_HIT -> {
                    paintRing(burst, 13 + 50 * progress, 3.2 * remaining(progress), ArenaTheme.SPARK_AMBER);
                    paintSparks(burst, 10, 83, progress, ArenaTheme.SPARK_AMBER);
                    paintStar(burst, 42 * remaining(age / 0.17), ArenaTheme.IMPACT_MAGENTA);
                }
                case TANK_DESTROYED -> paintExplosion(burst, progress);
                case POWER_UP_SPAWNED, POWER_UP_PICKED -> paintPowerUp(burst, progress);
                default -> {
                }
            }
        } finally {
            burst.dispose();
        }
    }

    /**
     * 绘制炮口星芒和三团短促烟迹。
     * @param graphics 特效局部画布
     * @param progress 特效寿命进度
     */
    private void paintMuzzle(Graphics2D graphics, double progress) {
        boolean directional = Double.isFinite(direction);
        if (directional) {
            graphics.rotate(direction);
        }
        for (int index = 0; index < 3; index++) {
            double sideways = (index - 1) * (4 + 18 * progress);
            double drift = 13 * progress;
            paintPuff(graphics, directional ? -drift : sideways, directional ? sideways : -drift,
                    (5 + index) * remaining(progress));
        }
        if (directional) {
            graphics.translate(7 * remaining(age / 0.12), 0);
            graphics.scale(1.28, 0.6);
        }
        paintStar(graphics, 28 * remaining(age / 0.12), color);
    }

    /**
     * 绘制击毁时向上翻卷的烟柱、烟环和旋转碎片。
     * @param graphics 特效局部画布
     * @param progress 特效寿命进度
     */
    private void paintExplosion(Graphics2D graphics, double progress) {
        double radius = 27 + 109 * progress;
        double thickness = 9 * remaining(progress);
        paintRing(graphics, radius, thickness, ArenaTheme.SMOKE_SHADOW);
        paintRing(graphics, radius + thickness * 0.28, thickness * 0.35, ArenaTheme.SMOKE_LIGHT);
        for (int index = 0; index < 7; index++) {
            double drift = Math.sin(index * 2.4) * (7 + 15 * progress);
            double height = index * (3 + 10 * progress) + 29 * progress;
            double puffSize = (18 - index * 0.85) * (1 + 1.8 * progress) * remaining(progress);
            paintPuff(graphics, drift, -height, puffSize);
        }
        for (int index = 0; index < 8; index++) {
            double angle = index * Math.PI / 4 + 0.19;
            double distance = 21 + (77 + 12 * (index % 3)) * progress;
            double height = 140 * progress * (1 - progress) - 23 * progress * progress;
            double size = (8 + 2 * (index % 3)) * remaining(progress);
            paintCube(graphics, Math.cos(angle) * distance, Math.sin(angle) * distance - height,
                    size, angle + age * (5 + index % 3));
        }
        paintSparks(graphics, 13, 140, Math.min(1, age / 0.47), ArenaTheme.SPARK_AMBER);
        paintStar(graphics, 74 * remaining(age / 0.26), ArenaTheme.IMPACT_MAGENTA);
    }

    /**
     * 绘制带高光内层的锐角爆闪。
     * @param graphics 特效局部画布
     * @param radius 最长尖角的半径
     * @param accent 外层描色
     */
    private void paintStar(Graphics2D graphics, double radius, Color accent) {
        if (radius < 0.5) {
            return;
        }
        Path2D star = new Path2D.Double();
        for (int index = 0; index < 16; index++) {
            double angle = index * Math.PI / 8 - 0.19;
            double length = index % 2 == 1 ? radius * 0.21 : radius * (1 - 0.12 * (index % 3));
            if (index == 0) {
                star.moveTo(Math.cos(angle) * length, Math.sin(angle) * length);
            } else {
                star.lineTo(Math.cos(angle) * length, Math.sin(angle) * length);
            }
        }
        star.closePath();
        graphics.setColor(accent);
        graphics.fill(star);
        Graphics2D core = (Graphics2D) graphics.create();
        try {
            core.rotate(0.11);
            core.scale(0.72, 0.66);
            core.setColor(ArenaTheme.FLASH_WHITE);
            core.fill(star);
        } finally {
            core.dispose();
        }
    }

    /**
     * 绘制往不同角度飞散且快速变短的楔形火花。
     * @param graphics 特效局部画布
     * @param count 火花数量
     * @param reach 飞散距离
     * @param progress 火花运动进度
     * @param accent 火花颜色
     */
    private void paintSparks(Graphics2D graphics, int count, double reach, double progress, Color accent) {
        double scale = remaining(progress);
        if (scale <= 0) {
            return;
        }
        for (int index = 0; index < count; index++) {
            double angle = index * Math.PI * 2 / count + 0.17 * (index % 3);
            double cosine = Math.cos(angle);
            double sine = Math.sin(angle);
            double distance = (0.55 + 0.13 * (index % 4)) * (17 + reach * progress);
            double sparkX = cosine * distance;
            double sparkY = sine * distance;
            double width = (1.4 + index % 2) * scale;
            double length = (15 + 3 * (index % 3)) * scale;
            graphics.setColor(index % 3 == 0 ? ArenaTheme.FLASH_WHITE : accent);
            graphics.fill(polygon(sparkX - cosine * length, sparkY - sine * length,
                    sparkX - sine * width, sparkY + cosine * width,
                    sparkX + cosine * length * 0.32, sparkY + sine * length * 0.32,
                    sparkX + sine * width, sparkY - cosine * width));
        }
    }

    /**
     * 绘制随半径增加而变细的冲击环。
     * @param graphics 特效局部画布
     * @param radius 环半径
     * @param thickness 环宽
     * @param accent 环颜色
     */
    private void paintRing(Graphics2D graphics, double radius, double thickness, Color accent) {
        if (thickness < 0.15) {
            return;
        }
        graphics.setColor(accent);
        graphics.setStroke(new BasicStroke((float) thickness));
        graphics.draw(new Ellipse2D.Double(-radius, -radius, 2 * radius, 2 * radius));
    }

    /**
     * 绘制带明暗两面的实色烟团。
     * @param graphics 特效局部画布
     * @param centerX 烟团横坐标
     * @param centerY 烟团纵坐标
     * @param radius 烟团半径
     */
    private void paintPuff(Graphics2D graphics, double centerX, double centerY, double radius) {
        graphics.setColor(ArenaTheme.SMOKE_SHADOW);
        graphics.fill(new Ellipse2D.Double(centerX - radius, centerY - radius, 2 * radius, 1.8 * radius));
        graphics.setColor(ArenaTheme.SMOKE_LIGHT);
        graphics.fill(new Ellipse2D.Double(centerX - radius, centerY - radius, 1.62 * radius, 1.23 * radius));
    }

    /**
     * 绘制由三个明暗平面组成的翻滚碎片。
     * @param graphics 特效局部画布
     * @param centerX 碎片横坐标
     * @param centerY 碎片纵坐标
     * @param size 碎片尺寸
     * @param angle 翻滚角度，单位为弧度
     */
    private void paintCube(Graphics2D graphics, double centerX, double centerY, double size, double angle) {
        Graphics2D cube = (Graphics2D) graphics.create();
        try {
            cube.translate(centerX, centerY);
            cube.rotate(angle);
            cube.scale(size, size);
            // 周期性改变顶面倾斜与厚度，使碎片在平面旋转时仍有翻滚感。
            double tilt = 0.32 + 0.21 * Math.sin(angle * 1.8);
            double depth = 0.53 + 0.21 * Math.cos(angle * 1.8);
            cube.setColor(ArenaTheme.SMOKE_LIGHT);
            cube.fill(polygon(-1, 0, 0, -tilt, 1, 0, 0, tilt));
            cube.setColor(color);
            cube.fill(polygon(-1, 0, 0, tilt, 0, tilt + depth, -1, depth));
            cube.setColor(ArenaTheme.SMOKE_SHADOW);
            cube.fill(polygon(0, tilt, 1, 0, 1, depth, 0, tilt + depth));
        } finally {
            cube.dispose();
        }
    }

    /**
     * 绘制向上收束的速度线及展开的双色道具光环。
     * @param graphics 特效局部画布
     * @param progress 特效寿命进度
     */
    private void paintPowerUp(Graphics2D graphics, double progress) {
        double scale = remaining(progress);
        double radius = 12 + 59 * progress;
        paintRing(graphics, radius * 0.72, 1.6 * scale, ArenaTheme.FLASH_WHITE);
        graphics.setColor(color);
        graphics.setStroke(new BasicStroke((float) Math.max(0.15, 3 * scale)));
        graphics.draw(polygon(0, -radius, radius, 0, 0, radius, -radius, 0));
        for (int index = -3; index <= 3; index++) {
            double lineX = index * (8 + 3 * progress);
            double lineY = 11 - progress * (48 + 8 * (3 - Math.abs(index)));
            graphics.setColor(index % 2 == 0 ? ArenaTheme.FLASH_WHITE : color);
            graphics.fill(polygon(lineX - scale, lineY, lineX + scale, lineY - 12 * scale,
                    lineX, lineY - (20 + Math.abs(index) * 3) * scale));
        }
    }

    /**
     * 将图形尺寸按寿命进度快速收束。
     * @param progress 图形寿命进度
     * @return 剩余尺寸比例
     */
    private static double remaining(double progress) {
        double remaining = Math.max(0, 1 - progress);
        return remaining * remaining;
    }

    /**
     * 根据交替排列的横纵坐标构造闭合多边形。
     * @param coordinates 顶点坐标序列
     * @return 闭合的矢量路径
     */
    private static Path2D polygon(double... coordinates) {
        Path2D path = new Path2D.Double();
        path.moveTo(coordinates[0], coordinates[1]);
        for (int index = 2; index < coordinates.length; index += 2) {
            path.lineTo(coordinates[index], coordinates[index + 1]);
        }
        path.closePath();
        return path;
    }
}
