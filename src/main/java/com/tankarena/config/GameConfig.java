package com.tankarena.config;

/**
 * 游戏全局配置与常量定义类, 集中管理网格尺寸, 主循环步长,实体战斗参数及可切换规则.
 */
public final class GameConfig {
    // =========网格与窗口常量==========

    /** 战场网格列数 */
    public static final int GRID_COLUMNS = 24;

    /** 战场网格行数 */
    public static final int GRID_ROWS = 15;

    /** 单个网格瓦片的像素边长 */
    public static final int TILE_SIZE = 40;

    /** 战场区域总宽度(像素, 960) */
    public static final int ARENA_WIDTH = GRID_COLUMNS * TILE_SIZE;

    /** 战场区域总高度(像素, 600) */
    public static final int ARENA_HEIGHT = GRID_ROWS * TILE_SIZE;

    /** 底部状态栏 (HUD) 高度 (像素) */
    public static final int HUD_HEIGHT = 48;

    /** 游戏窗口总宽度 (像素, 960) */
    public static final int WINDOW_WIDTH = ARENA_WIDTH;

    /** 游戏窗口总高度 (像素, 648) */
    public static final int WINDOW_HEIGHT = ARENA_HEIGHT + HUD_HEIGHT;

    // ============ 主循环常量 ==========

    /** 目标帧率 (帧/秒) */
    public static final int TARGET_FPS = 60;

    /** 固定物理更新步长 (秒) , 使用浮点除法避免整数截断 */
    public static final double FIXED_TIME_STEP = 1.0 / TARGET_FPS;

    // =======坦克常量========

    /** 坦克碰撞半径 (像素) */
    public static final double TANK_RADIUS = 15.0;

    /** 坦克基础移动速度 (像素/秒) */
    public static final double TANK_MOVE_SPEED = 180.0;

    /** 坦克炮塔转向速度 (弧度/秒) */
    public static final double TANK_TURRET_TURN_SPEED = 12.0;

    /** 坦克开火冷却时间（秒）。 */
    public static final double TANK_FIRE_COOLDOWN_SECONDS = 0.45;

    /** 坦克初始生命值。 */
    public static final int TANK_DEFAULT_HEALTH = 3;

    // ======================== 炮弹常量 ========================

    /** 炮弹碰撞半径（像素）。 */
    public static final double BULLET_RADIUS = 5.0;

    /** 炮弹飞行速度（像素/秒）。 */
    public static final double BULLET_SPEED = 420.0;

    /** 炮弹最大反弹次数。 */
    public static final int BULLET_MAX_BOUNCES = 4;

    /** 炮弹最大存活时间（秒）。 */
    public static final double BULLET_MAX_LIFETIME_SECONDS = 5.0;

    /** 单帧内炮弹碰撞检测的子步拆分次数。 */
    public static final int BULLET_SUB_STEPS = 2;

    /** 炮弹尾迹保留的最大轨迹点数。 */
    public static final int BULLET_MAX_TRAIL_POINTS = 24;

    // ======================== 道具与胜负常量 ========================

    /** 道具拾取碰撞半径（像素）。 */
    public static final double POWER_UP_RADIUS = 14.0;

    /** 加速道具的速度倍率。 */
    public static final double SPEED_BOOST_MULTIPLIER = 1.45;

    /** 加速道具的持续时间（秒）。 */
    public static final double SPEED_BOOST_DURATION_SECONDS = 6.0;

    /** 三连发道具提供的强化弹药数量。 */
    public static final int TRIPLE_SHOT_AMMO_COUNT = 3;

    /** 三连发炮弹的散射夹角（弧度，15 度）。 */
    public static final double TRIPLE_SHOT_SPREAD_RADIANS = Math.toRadians(15.0);

    /** 赢得整场比赛所需的回合胜场数。 */
    public static final int ROUNDS_TO_WIN = 2;

    // =============== 运行时规则开关 ===========

    /** 是否开启跳弹自伤 (默认关闭; volatile 保证多线程读写可见性) */
    private static volatile boolean selfDamageEnabled = false;

    /**
     * 私有构造方法, 禁止外部实例化配置工具类
     */
    private GameConfig() {

    }

    /**
     * 查询当前是否开启了跳弹自伤规则
     *
     * @return 开启跳弹自伤时返回 {@code true}, 否则返回 {@code false}
     */
    public static boolean isSelfDamageEnabled() {
        return selfDamageEnabled;
    }

    /**
     * 设置是否开启跳弹自伤规则。
     *
     * @param enabled 传 {@code true} 开启跳弹自伤，传 {@code false} 仅伤害敌方
     */
    public static void setSelfDamageEnabled(boolean enabled) {
        selfDamageEnabled = enabled;
    }
}
