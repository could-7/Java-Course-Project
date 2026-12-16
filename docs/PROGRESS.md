# Tactical Tank Arena（战术坦克大战）开发进度追踪

> 本文档随每个开发节点实时更新，方便核对里程碑完成度与课设答辩知识点复盘。架构总览见 [ARCHITECTURE.md](./ARCHITECTURE.md)。

---

## 一、里程碑总览

| 阶段 | 目标 | 当前状态 |
| :--- | :--- | :--- |
| **M0：工程启航与接口契约** | `config` / `math` / `event` / `controller` 公共契约 + 占位类 + 首批单元测试 | **已完成 ✅** |
| **M1：最小可玩跳弹原型** | `model` / `engine` / `PlayerController` + 简易战场渲染与跳弹 | 下一阶段（待开始） |
| **M2：完整战斗与多态扩展** | 血量/三局两胜、2P 同屏、3 种多态道具、双阶段 `.txt` 地图 | 待开始 |
| **M3：人机 AI 与视听质感** | 3 档 `AiStrategy`、菜单/结算/排行榜 UI、合成音效、战绩读写 | 待开始 |
| **M4：联调验收与答辩交付** | 压力测试、全仓库规范审计、JAR 打包、课设报告与答辩演示 | 待开始 |

---

## 二、M0 公共契约包详细进度

### 1. `com.tankarena.config`（已完成 ✅）
- [Team.java](../src/main/java/com/tankarena/config/Team.java) — 蓝方 / 红方阵营枚举与 `opposite()`
- [GameConfig.java](../src/main/java/com/tankarena/config/GameConfig.java) — 全局战场尺寸（`960×600` + `48` HUD）、帧率步长、坦克/炮弹/道具数值及 `selfDamageEnabled` 开关
- [GameState.java](../src/main/java/com/tankarena/config/GameState.java) — `MENU` / `PLAYING` / `PAUSED` / `ROUND_OVER` / `MATCH_OVER` 状态枚举
- [Direction.java](../src/main/java/com/tankarena/config/Direction.java) — 8 方向与静止枚举、斜向归一化单位分量、`fromAxes()`
- [GameMode.java](../src/main/java/com/tankarena/config/GameMode.java) — 1v1 / 1v多 人机与双人同屏模式枚举
- [AiDifficulty.java](../src/main/java/com/tankarena/config/AiDifficulty.java) — 简单 / 普通 / 困难三档 AI 难度枚举
- [PowerUpType.java](../src/main/java/com/tankarena/config/PowerUpType.java) — 护盾 / 加速 / 散射三种道具枚举

### 2. `com.tankarena.math`（已完成 ✅）
- [Vector2D.java](../src/main/java/com/tankarena/math/Vector2D.java) — 不可变二维向量（加减、数乘、模长、安全归一化、点积、距离、角度、旋转、`equals`/`hashCode`）
- [RectBounds.java](../src/main/java/com/tankarena/math/RectBounds.java) — 不可变 AABB 矩形边界（点包含、矩形相交、钳制最近点 `closestPointTo`、圆-矩形碰撞 `intersectsCircle`）

### 3. `com.tankarena.event`（已完成 ✅）
- [GameEventType.java](../src/main/java/com/tankarena/event/GameEventType.java) — 领域事件类型枚举（发射、反弹、受击、击毁、道具刷新/拾取、回合/对局结束）及中文显示名
- [GameEvent.java](../src/main/java/com/tankarena/event/GameEvent.java) — 不可变领域事件值对象，承载事件类型与可选坐标、阵营、来源/目标编号、道具类型、描述文本，并提供语义化静态工厂方法
- [GameEventListener.java](../src/main/java/com/tankarena/event/GameEventListener.java) — `@FunctionalInterface` 事件监听器接口，支持 Lambda 与实现类订阅
- [GameEventBus.java](../src/main/java/com/tankarena/event/GameEventBus.java) — 同步观察者事件总线，支持全局与按类型订阅/退订、防重复注册及快照遍历防并发修改

### 4. `com.tankarena.model` & `com.tankarena.engine`（M0 占位类已完成 ✅）
- [Tank.java](../src/main/java/com/tankarena/model/Tank.java) — M0 阶段坦克占位契约类（编号、阵营、坐标、炮塔角、存活状态），将在 M1 扩展为继承 `GameEntity` 的完整实体
- [GameWorld.java](../src/main/java/com/tankarena/engine/GameWorld.java) — M0 阶段战场世界占位契约类（持有 `GameEventBus` 与只读坦克列表视图），将在 M1 扩展完整实体管理

### 5. `com.tankarena.controller`（已完成 ✅）
- [InputState.java](../src/main/java/com/tankarena/controller/InputState.java) — 框架无关的不可变按键快照 DTO，内置对向按键抵消与八方向合成 `toDirection()`
- [ControlCommand.java](../src/main/java/com/tankarena/controller/ControlCommand.java) — 不可变控制指令（移动方向、单位向量、开火意图及可选显式瞄准角）
- [TankController.java](../src/main/java/com/tankarena/controller/TankController.java) — 策略接口，统一真人操控与人机 AI 决策
- [PlayerController.java](../src/main/java/com/tankarena/controller/PlayerController.java) — 零 Swing/AWT 依赖的玩家控制器，`volatile` 快照保障跨线程可见性，支持 `resetInput()` 防止按键粘连

### 6. `src/test/java/com/tankarena/`（已完成 ✅）
- [EngineTests.java](../src/test/java/com/tankarena/EngineTests.java) — 成员 A 公共契约与引擎断言测试（覆盖 `config`、`math`、`event`、`controller` 及 `GameWorld` 只读视图）
- [AiMapTests.java](../src/test/java/com/tankarena/AiMapTests.java) — 成员 B AI、地图网格与三局两胜契约测试入口
- [UiStorageTests.java](../src/test/java/com/tankarena/UiStorageTests.java) — 成员 C 窗口布局、游戏状态与事件展示元数据测试入口
- [TestRunner.java](../src/test/java/com/tankarena/TestRunner.java) — 纯 `java -ea` 统一测试入口，强制校验 `-ea` 断言已开启并依次委托三个模块套件

> 🎉 **M0 里程碑已全部封板！** 三位成员可基于公共契约无阻塞并行进入 **M1：最小可玩跳弹原型**。

---

## 三、已沉淀的 Java 课设答辩知识点索引

| 所属模块 | 核心考点 | 代码落地点 |
| :--- | :--- | :--- |
| `config` | 枚举（`enum`）封装字段与行为、防止魔法数字、`volatile` 跨线程可见性、`1.0 / 60` 避免整数截断 | [GameConfig.java](../src/main/java/com/tankarena/config/GameConfig.java)、[Direction.java](../src/main/java/com/tankarena/config/Direction.java) |
| `math` | 不可变值对象（`final` 类 + `private final` 字段 + 运算返回新对象）、`Objects.requireNonNull` 快速失败、`Double.compare` 与模式匹配 `instanceof`、AABB 钳制求最近点与平方距离免开方优化 | [Vector2D.java](../src/main/java/com/tankarena/math/Vector2D.java)、[RectBounds.java](../src/main/java/com/tankarena/math/RectBounds.java) |
| `event` | 观察者模式解耦逻辑层与表现层、`@FunctionalInterface` 函数式接口与 Lambda 订阅、`EnumMap` 按枚举高效分组、快照拷贝遍历规避 `ConcurrentModificationException`、静态工厂方法封装语义化事件创建 | [GameEvent.java](../src/main/java/com/tankarena/event/GameEvent.java)、[GameEventBus.java](../src/main/java/com/tankarena/event/GameEventBus.java) |
| `controller` | 策略模式统一玩家与 AI 操控、DTO 解耦 Swing `KeyEvent` 与领域逻辑、`Collections.unmodifiableList` 只读视图防护、`volatile` 不可变快照保障界面线程与主循环线程可见性 | [InputState.java](../src/main/java/com/tankarena/controller/InputState.java)、[TankController.java](../src/main/java/com/tankarena/controller/TankController.java)、[PlayerController.java](../src/main/java/com/tankarena/controller/PlayerController.java) |
| `test` | 纯 JDK `assert` 与 `-ea` 启用校验、`try-finally` 恢复全局静态开关状态、分模块无冲突测试组织 | [TestRunner.java](../src/test/java/com/tankarena/TestRunner.java)、[EngineTests.java](../src/test/java/com/tankarena/EngineTests.java) |

---

## 四、最近一次验证记录
- **编译命令**：`.\scripts\build.ps1`（JDK 17，UTF-8）
- **编译结果**：19 个主源码文件 + 4 个测试源码文件全部编译通过，退出码 `0`，零错误零警告。
- **测试命令**：`java -ea -cp "out/main;out/test" com.tankarena.TestRunner`
- **测试结果**：`EngineTests`、`AiMapTests`、`UiStorageTests` 全部断言通过，退出码 `0`。
