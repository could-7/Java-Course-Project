# Tactical Tank Arena（战术坦克大战）开发进度追踪

> 本文档随每个开发节点实时更新，方便核对里程碑完成度与课设答辩知识点复盘。架构总览见 [ARCHITECTURE.md](./ARCHITECTURE.md)。

---

## 一、里程碑总览

| 阶段 | 目标 | 当前状态 |
| :--- | :--- | :--- |
| **M0：工程启航与接口契约** | `config` / `math` / `event` / `controller` 公共契约 + 占位类 + 首批单元测试 | **进行中（已完成 `config`、`math`）** |
| **M1：最小可玩跳弹原型** | `model` / `engine` / `PlayerController` + 简易战场渲染与跳弹 | 待开始 |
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

### 3. 待完成模块（M0 剩余）
- [ ] `com.tankarena.event`：`GameEventType`、`GameEvent`、`GameEventListener`、`GameEventBus`
- [ ] `com.tankarena.model` & `com.tankarena.engine`（M0 占位类）：`Tank`、`GameWorld`
- [ ] `com.tankarena.controller`：`InputState`、`ControlCommand`、`TankController`、`PlayerController`
- [ ] `src/test/java/com/tankarena/`：`EngineTests`、`AiMapTests`、`UiStorageTests`、`TestRunner`（`java -ea` 全部通过）

---

## 三、已沉淀的 Java 课设答辩知识点索引

| 所属模块 | 核心考点 | 代码落地点 |
| :--- | :--- | :--- |
| `config` | 枚举（`enum`）封装字段与行为、防止魔法数字、`volatile` 跨线程可见性、`1.0 / 60` 避免整数截断 | [GameConfig.java](../src/main/java/com/tankarena/config/GameConfig.java)、[Direction.java](../src/main/java/com/tankarena/config/Direction.java) |
| `math` | 不可变值对象（`final` 类 + `private final` 字段 + 运算返回新对象）、`Objects.requireNonNull` 快速失败、`Double.compare` 与模式匹配 `instanceof`、AABB 钳制求最近点与平方距离免开方优化 | [Vector2D.java](../src/main/java/com/tankarena/math/Vector2D.java)、[RectBounds.java](../src/main/java/com/tankarena/math/RectBounds.java) |

---

## 四、最近一次验证记录
- **编译命令**：`.\scripts\build.ps1`（JDK 17，UTF-8）
- **结果**：9 个主源码文件编译通过，退出码 `0`，零错误零警告。
