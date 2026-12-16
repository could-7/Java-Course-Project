package com.tankarena.event;

import com.tankarena.config.PowerUpType;
import com.tankarena.config.Team;
import com.tankarena.math.Vector2D;

import java.util.Objects;

/**
 * 表示战场中发生的一次不可变领域事件。
 * 事件承载类型及可选的坐标、阵营、关联实体编号、道具类型与补充说明，供渲染层和音效层只读消费。
 */
public final class GameEvent {

    /** 事件类型，不可为空。 */
    private final GameEventType type;

    /** 事件发生的逻辑坐标，部分流程类事件可为空。 */
    private final Vector2D position;

    /** 与事件关联的阵营，例如开火方、受击方或获胜方，可为空。 */
    private final Team team;

    /** 事件触发源实体编号，例如发射者或炮弹编号，可为空。 */
    private final String sourceId;

    /** 事件作用目标实体编号，例如受击或被击毁的坦克编号，可为空。 */
    private final String targetId;

    /** 与道具事件关联的道具类型，非道具事件可为空。 */
    private final PowerUpType powerUpType;

    /** 可选的补充描述文本，例如回合或对局结算原因，可为空。 */
    private final String detail;

    /**
     * 创建包含完整上下文字段的领域事件对象。
     *
     * @param type 事件类型，不能为空
     * @param position 事件发生坐标，可为 {@code null}
     * @param team 关联阵营，可为 {@code null}
     * @param sourceId 触发源实体编号，可为 {@code null}
     * @param targetId 目标实体编号，可为 {@code null}
     * @param powerUpType 关联道具类型，可为 {@code null}
     * @param detail 补充描述文本，可为 {@code null}
     * @throws NullPointerException 如果事件类型为 {@code null}
     */
    public GameEvent(
            GameEventType type,
            Vector2D position,
            Team team,
            String sourceId,
            String targetId,
            PowerUpType powerUpType,
            String detail
    ) {
        this.type = Objects.requireNonNull(type, "事件类型不能为空");
        this.position = position;
        this.team = team;
        this.sourceId = sourceId;
        this.targetId = targetId;
        this.powerUpType = powerUpType;
        this.detail = detail;
    }

    /**
     * 创建仅包含事件类型的简化事件。
     *
     * @param type 事件类型，不能为空
     * @return 新建的领域事件
     * @throws NullPointerException 如果事件类型为 {@code null}
     */
    public static GameEvent of(GameEventType type) {
        return new GameEvent(type, null, null, null, null, null, null);
    }

    /**
     * 创建包含事件类型与发生坐标的领域事件。
     *
     * @param type 事件类型，不能为空
     * @param position 事件发生坐标，不能为空
     * @return 新建的领域事件
     * @throws NullPointerException 如果事件类型或坐标为 {@code null}
     */
    public static GameEvent at(GameEventType type, Vector2D position) {
        Objects.requireNonNull(position, "事件发生坐标不能为空");
        return new GameEvent(type, position, null, null, null, null, null);
    }

    /**
     * 创建坦克开火发射炮弹事件。
     *
     * @param position 炮口发射坐标，不能为空
     * @param team 发射方阵营，不能为空
     * @param shooterId 发射坦克编号，不能为空
     * @return 炮弹发射事件
     * @throws NullPointerException 如果任一参数为 {@code null}
     */
    public static GameEvent bulletFired(Vector2D position, Team team, String shooterId) {
        Objects.requireNonNull(position, "发射坐标不能为空");
        Objects.requireNonNull(team, "发射方阵营不能为空");
        Objects.requireNonNull(shooterId, "发射坦克编号不能为空");
        return new GameEvent(GameEventType.BULLET_FIRED, position, team, shooterId, null, null, null);
    }

    /**
     * 创建炮弹撞墙反弹事件。
     *
     * @param position 撞墙反弹坐标，不能为空
     * @param team 炮弹所属阵营，不能为空
     * @param bulletId 炮弹实体编号，不能为空
     * @return 炮弹反弹事件
     * @throws NullPointerException 如果任一参数为 {@code null}
     */
    public static GameEvent bulletBounced(Vector2D position, Team team, String bulletId) {
        Objects.requireNonNull(position, "反弹坐标不能为空");
        Objects.requireNonNull(team, "炮弹阵营不能为空");
        Objects.requireNonNull(bulletId, "炮弹编号不能为空");
        return new GameEvent(GameEventType.BULLET_BOUNCED, position, team, bulletId, null, null, null);
    }

    /**
     * 创建坦克受击事件。
     *
     * @param position 受击坐标，不能为空
     * @param targetTeam 受击坦克所属阵营，不能为空
     * @param sourceId 攻击来源编号，可为 {@code null}
     * @param targetId 受击坦克编号，不能为空
     * @return 坦克受击事件
     * @throws NullPointerException 如果坐标、阵营或受击坦克编号为 {@code null}
     */
    public static GameEvent tankHit(Vector2D position, Team targetTeam, String sourceId, String targetId) {
        Objects.requireNonNull(position, "受击坐标不能为空");
        Objects.requireNonNull(targetTeam, "受击坦克阵营不能为空");
        Objects.requireNonNull(targetId, "受击坦克编号不能为空");
        return new GameEvent(GameEventType.TANK_HIT, position, targetTeam, sourceId, targetId, null, null);
    }

    /**
     * 创建坦克被击毁事件。
     *
     * @param position 击毁爆炸坐标，不能为空
     * @param targetTeam 被击毁坦克所属阵营，不能为空
     * @param sourceId 击毁者编号，可为 {@code null}
     * @param targetId 被击毁坦克编号，不能为空
     * @return 坦克击毁事件
     * @throws NullPointerException 如果坐标、阵营或被击毁坦克编号为 {@code null}
     */
    public static GameEvent tankDestroyed(Vector2D position, Team targetTeam, String sourceId, String targetId) {
        Objects.requireNonNull(position, "击毁坐标不能为空");
        Objects.requireNonNull(targetTeam, "被击毁坦克阵营不能为空");
        Objects.requireNonNull(targetId, "被击毁坦克编号不能为空");
        return new GameEvent(GameEventType.TANK_DESTROYED, position, targetTeam, sourceId, targetId, null, null);
    }

    /**
     * 创建道具在战场刷新的事件。
     *
     * @param position 道具刷新坐标，不能为空
     * @param powerUpType 刷新的道具类型，不能为空
     * @return 道具刷新事件
     * @throws NullPointerException 如果坐标或道具类型为 {@code null}
     */
    public static GameEvent powerUpSpawned(Vector2D position, PowerUpType powerUpType) {
        Objects.requireNonNull(position, "道具刷新坐标不能为空");
        Objects.requireNonNull(powerUpType, "道具类型不能为空");
        return new GameEvent(GameEventType.POWER_UP_SPAWNED, position, null, null, null, powerUpType, null);
    }

    /**
     * 创建坦克拾取道具事件。
     *
     * @param position 拾取发生坐标，不能为空
     * @param team 拾取坦克所属阵营，不能为空
     * @param tankId 拾取坦克编号，不能为空
     * @param powerUpType 被拾取的道具类型，不能为空
     * @return 道具拾取事件
     * @throws NullPointerException 如果任一参数为 {@code null}
     */
    public static GameEvent powerUpPicked(
            Vector2D position,
            Team team,
            String tankId,
            PowerUpType powerUpType
    ) {
        Objects.requireNonNull(position, "拾取坐标不能为空");
        Objects.requireNonNull(team, "拾取坦克阵营不能为空");
        Objects.requireNonNull(tankId, "拾取坦克编号不能为空");
        Objects.requireNonNull(powerUpType, "道具类型不能为空");
        return new GameEvent(GameEventType.POWER_UP_PICKED, position, team, tankId, null, powerUpType, null);
    }

    /**
     * 创建单回合结束事件。
     *
     * @param winnerTeam 本回合获胜阵营，平局时可为 {@code null}
     * @param detail 回合结算说明，可为 {@code null}
     * @return 回合结束事件
     */
    public static GameEvent roundEnded(Team winnerTeam, String detail) {
        return new GameEvent(GameEventType.ROUND_ENDED, null, winnerTeam, null, null, null, detail);
    }

    /**
     * 创建整场对局结束事件。
     *
     * @param winnerTeam 最终获胜阵营，平局或中止时可为 {@code null}
     * @param detail 对局结算说明，可为 {@code null}
     * @return 对局结束事件
     */
    public static GameEvent matchEnded(Team winnerTeam, String detail) {
        return new GameEvent(GameEventType.MATCH_ENDED, null, winnerTeam, null, null, null, detail);
    }

    /**
     * 获取事件类型。
     *
     * @return 事件类型
     */
    public GameEventType getType() {
        return type;
    }

    /**
     * 获取事件发生的逻辑坐标。
     *
     * @return 逻辑坐标，无坐标信息时返回 {@code null}
     */
    public Vector2D getPosition() {
        return position;
    }

    /**
     * 获取与事件关联的阵营。
     *
     * @return 关联阵营，无阵营信息时返回 {@code null}
     */
    public Team getTeam() {
        return team;
    }

    /**
     * 获取事件触发源实体编号。
     *
     * @return 触发源编号，未设置时返回 {@code null}
     */
    public String getSourceId() {
        return sourceId;
    }

    /**
     * 获取事件作用目标实体编号。
     *
     * @return 目标编号，未设置时返回 {@code null}
     */
    public String getTargetId() {
        return targetId;
    }

    /**
     * 获取与事件关联的道具类型。
     *
     * @return 道具类型，非道具事件返回 {@code null}
     */
    public PowerUpType getPowerUpType() {
        return powerUpType;
    }

    /**
     * 获取补充描述文本。
     *
     * @return 补充描述文本，未设置时返回 {@code null}
     */
    public String getDetail() {
        return detail;
    }

    /**
     * 按全部字段内容判断两个领域事件是否相等。
     *
     * @param obj 待比较对象，可为 {@code null}
     * @return 对象为同类事件且各字段均相等时返回 {@code true}
     */
    @Override
    public boolean equals(Object obj) {
        return obj instanceof GameEvent other
                && type == other.type
                && Objects.equals(position, other.position)
                && team == other.team
                && Objects.equals(sourceId, other.sourceId)
                && Objects.equals(targetId, other.targetId)
                && powerUpType == other.powerUpType
                && Objects.equals(detail, other.detail);
    }

    /**
     * 根据事件全部字段计算哈希值。
     *
     * @return 与相等性判断一致的哈希值
     */
    @Override
    public int hashCode() {
        return Objects.hash(type, position, team, sourceId, targetId, powerUpType, detail);
    }

    /**
     * 生成便于日志与测试排查的事件字符串表示。
     *
     * @return 事件的字符串表示
     */
    @Override
    public String toString() {
        return "GameEvent{"
                + "type=" + type
                + ", position=" + position
                + ", team=" + team
                + ", sourceId='" + sourceId + '\''
                + ", targetId='" + targetId + '\''
                + ", powerUpType=" + powerUpType
                + ", detail='" + detail + '\''
                + '}';
    }
}
