package com.tankarena.ui.manual;

/** 接收战术手册发出的导航请求。 */
@FunctionalInterface
public interface ManualListener {
    /** 请求关闭战术手册并返回主菜单。 */
    void onBackRequested();
}
