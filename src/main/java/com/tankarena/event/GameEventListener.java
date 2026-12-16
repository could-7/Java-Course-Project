package com.tankarena.event;

/**
 * 领域事件监听器接口，用于接收 {@link GameEventBus} 分发的游戏事件。
 * 渲染层粒子特效、音效合成器或对局统计器均可通过实现本接口或使用 Lambda 表达式订阅事件。
 */
@FunctionalInterface
public interface GameEventListener {

    /**
     * 当匹配的领域事件被发布时触发回调。
     *
     * @param event 发布的领域事件对象，不会为 {@code null}
     */
    void onEvent(GameEvent event);
}
