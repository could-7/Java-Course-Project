package com.tankarena.event;

/**
 * 定义游戏核心领域事件的类型枚举。
 * 逻辑层通过事件类型标识战场状态变化，界面层与音效层据此触发对应的动画或音频反馈。
 */
public enum GameEventType {

    /** 坦克开火发射炮弹。 */
    BULLET_FIRED("炮弹发射"),

    /** 炮弹撞击墙体发生镜像反弹。 */
    BULLET_BOUNCED("炮弹反弹"),

    /** 坦克受到炮弹命中（包含护盾抵挡或扣除生命值）。 */
    TANK_HIT("坦克受击"),

    /** 坦克生命值归零并被击毁。 */
    TANK_DESTROYED("坦克击毁"),

    /** 战场上刷新出新的增益道具。 */
    POWER_UP_SPAWNED("道具刷新"),

    /** 坦克拾取了战场上的增益道具。 */
    POWER_UP_PICKED("道具拾取"),

    /** 单个战斗回合结束。 */
    ROUND_ENDED("回合结束"),

    /** 整场对局决出胜负并结束。 */
    MATCH_ENDED("对局结束");

    /** 面向日志与界面调试的中文事件名称。 */
    private final String displayName;

    /**
     * 使用中文名称初始化事件类型。
     *
     * @param displayName 事件类型的中文显示名称
     */
    GameEventType(String displayName) {
        this.displayName = displayName;
    }

    /**
     * 获取事件类型的中文显示名称。
     *
     * @return 中文显示名称
     */
    public String getDisplayName() {
        return displayName;
    }
}
