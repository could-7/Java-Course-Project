# Tactical Tank Arena（战术跳弹坦克大战）


一款基于 **纯 JDK 17 + Swing / Java2D** 开发的 2D 俯视角战术跳弹坦克对战游戏，主打暗色战术网格、2.5D 斜面墙体、发光跳弹拖尾与撞墙波纹粒子特效，**零外部依赖**，任意装有 JDK 17 的电脑均可直接运行。

> [已完成/总进度 总览](./docs/PROGRESS.md)

---

## 核心特性

- **8 方向平滑移动 + 跳弹物理**：支持斜向 45° 归一化移动、炮塔平滑插值转向，炮弹撞墙按入射角 = 反射角镜像反弹（默认最多反弹 4 次，带折线发光拖尾与碰撞波纹）。
- **多模式对战**：
  - **人机对战**：1v1 / 1v多，内置 **简单 / 普通 / 困难** 3 档 AI 策略；
  - **双人同屏对战**：P1 与 P2 同机对抗，完整复用同一套坦克与控制器接口。
- **多态战场道具**：定时刷新 **护盾（Shield）**、**加速（SpeedBoost）**、**散射（TripleShot）** 3 种道具。
- **多张外部文本地图**：关卡配置存放在 `resources/maps/*.txt`，修改纯文本即可新增地图。
- **纯代码合成音效 & 本地排行榜**：使用 JDK 自带 `javax.sound.sampled` 实时合成复古电子音效；本地文件持久化战绩与排行榜（无需安装 MySQL）。

---

## 操作说明

| 角色 / 功能 | 移动键 | 射击 / 触发键 |
| :--- | :--- | :--- |
| **玩家 1（蓝方）** | `W` `A` `S` `D`（支持双键斜向） | `J` |
| **玩家 2（红方，双人同屏）** | `↑` `↓` `←` `→` | `Enter` / 小键盘 `0` / `/` / 右 `Shift` |
| **暂停 / 继续** | — | `P` 或 `ESC` |
| **静音切换** | — | `M` |

---

## 技术栈与环境要求

- **JDK 版本**：JDK 17+（零第三方依赖，无需 Maven / Gradle / MySQL / JavaFX）
- **图形界面**：`javax.swing` + `java.awt.Graphics2D`（60 FPS 固定步长主循环 + 抗锯齿矢量渲染）
- **快速运行**（支持 Linux/macOS Bash 与 Windows PowerShell 双平台；地图优先加载外部 `resources/maps/*.txt`，缺失时自动回退至 JAR 内置默认地图）：

```bash
# Linux / macOS
./scripts/build.sh
./scripts/run.sh
./scripts/package.sh
```

```powershell
# Windows PowerShell 5.1
# 编译主程序与测试
.\scripts\build.ps1

# 启动游戏
.\scripts\run.ps1

# 打包可执行 JAR（机房答辩直接双击或 java -jar 运行）
.\scripts\package.ps1
```

---

## 目录结构与三人分工

项目采用「公共契约先行 + 三大模块解耦」架构，逻辑层与界面层完全分离，方便 3 人并行开发与答辩展示：

```text
├── AGENTS.md                           # AI 协作代理规范（给 Agent 读）
├── README.md                           # 项目说明文档（给人读）
├── docs/                               # 系统架构设计书、类图与课设报告素材
├── resources/maps/                     # 纯文本战术地图配置 (.txt)
├── scripts/                            # 跨平台编译/运行/打包脚本 (.sh & .ps1)
└── src/
    ├── main/java/com/tankarena/
    │   ├── TankArenaApplication.java   # 程序入口
    │   ├── config/                     # [公共契约] 全局常量与枚举
    │   ├── math/                       # [公共契约] 2D 向量与矩形碰撞几何
    │   ├── event/                      # [公共契约] 领域事件总线
    │   ├── controller/                 # [公共契约/A] 坦克控制器接口与键盘控制
    │   ├── model/                      # [成员 A] 实体继承体系 (坦克/炮弹/墙/道具)
    │   ├── engine/                     # [成员 A] 游戏主循环、世界容器与跳弹物理
    │   ├── ai/                         # [成员 B] 三档人机 AI 策略
    │   ├── map/                        # [成员 B] 文本地图加载与异常处理
    │   ├── match/                      # [成员 B] 三局两胜对局状态机与道具刷新
    │   ├── storage/                    # [成员 C] 本地排行榜接口与文件实现
    │   ├── audio/                      # [成员 C] 纯 Java 合成音效
    │   └── ui/                         # [成员 C] Swing 窗口、Java2D 渲染、菜单与 HUD
    └── test/java/com/tankarena/        # 纯 Java 断言测试 (java -ea 运行)
```

---

## 团队 Git 协作约定

- **`main`**：随时可演示的稳定版本，禁止直接提交未验证代码。
- **`dev`**：三人联调集成分支，每个里程碑合流一次。
- **个人功能分支**：`feat/a-engine`（成员 A）、`feat/b-ai-map`（成员 B）、`feat/c-ui-audio`（成员 C）。
- 修改公共契约（`config` / `math` / `event` / `TankController`）前需组内同步，由架构统筹方合入 `dev` 后全员拉取。

---

## 课程设计考核对齐

- **系统实现（40%）**：面向对象设计（封装、继承、多态、接口、策略模式、观察者模式）、运行稳定、图形界面美观流畅。
- **课程设计报告（30%）**：文档素材统一维护在 `docs/`，对齐黄淮学院报告四大章节与排版规范。
- **答辩演示（30%）**：每位成员独立掌握自己负责的包结构、UML 类关系与核心算法。
