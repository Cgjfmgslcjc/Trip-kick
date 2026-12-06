# TripKick

一个面向 Minecraft Java Edition 26.1.2 的多人模组：玩家按住按键伸腿绊倒他人，也可以从目标背后踢击，并同步布娃娃状态。

A multiplayer Minecraft Java Edition 26.1.2 mod featuring held-key trips, rear kicks, and synchronized ragdoll state.

## 功能设计 / Gameplay

- 按住 **K**（默认，可在控制设置中修改）伸腿。
- 按 **J**（默认，可在控制设置中修改）触发自己的布娃娃测试状态；该测试由服务器确认，不会造成碰撞伤害。
- 目标从前方进入绊倒区域时，会被绊倒并进入布娃娃状态。
- 玩家从目标背后踢击时，目标会沿自身朝向向前飞出，并进入相同的布娃娃状态。
- 布娃娃状态下，空中或地面连续 1 秒没有新的碰撞事件即可恢复；每次新的碰撞都会重置计时，持续接触同一障碍只算一次碰撞。
- 布娃娃状态可以与鞘翅飞行并存。
- 布娃娃期间仍可切换快捷栏物品、打开背包；受伤时关闭背包。
- 布娃娃第一次碰撞必定造成一次轻微伤害；之后只有相邻碰撞事件之间的垂直下降高度超过 2.5 格才触发摔落伤害，持续接触不重复结算，缓坡滚落不会连续受伤。
- 布娃娃期间由碰撞事件负责摔落伤害结算，并清理原版累计摔落距离，避免同一次落地重复扣血；鞘翅飞行时抑制布娃娃碰撞摔落伤害。

## 平台与安装 / Platforms & Installation

### 一个客户端模组 JAR

Fabric 和 NeoForge 的加载入口及元数据会合并进同一个 **universal JAR**。Minecraft 26.1.2 玩家无需按加载器选择不同的 TripKick 文件：

- Fabric 客户端：将通用 JAR 放入 `mods`。
- NeoForge 客户端：将同一个通用 JAR 放入 `mods`。
- 仍需安装对应加载器要求的依赖（Fabric API / Architectury API 等）。

### 服务端组合

| 服务端 | 客户端 | 服务器端安装 |
| --- | --- | --- |
| Fabric | Fabric 或 NeoForge TripKick 客户端 | 通用 JAR 放入 `mods` |
| NeoForge | Fabric 或 NeoForge TripKick 客户端 | 通用 JAR 放入 `mods` |
| Paper / Purpur | Fabric 或 NeoForge TripKick 客户端 | TripKick Paper 插件 JAR 放入 `plugins` |

Paper 不加载 Fabric/NeoForge 模组入口，因此 Paper 适配器是一个 Paper 插件。它和客户端模组使用相同的 `tripkick:*` 网络通道与协议版本握手。普通未安装 TripKick 客户端的玩家不能使用客户端布娃娃表现。

**文件形态说明：** 构建会同时产出一个 universal JAR（内含 Fabric、NeoForge 元数据，并附带 Paper 插件入口描述符，便于单文件分发）和一个更小的 Paper-only 插件 JAR。通用 JAR 放入 `mods` 时由对应模组加载器读取；放入 Paper 的 `plugins` 时由 Paper 读取 `plugin.yml`。

## 工程结构 / Architecture

| 模块 / Module | 职责 / Responsibility |
| --- | --- |
| `common` | 共享玩法逻辑、状态机、配置与模组网络协议 / Shared rules, state machine, config and mod networking |
| `fabric` | Fabric 加载器入口 / Fabric entrypoint |
| `neoforge` | NeoForge 加载器入口 / NeoForge entrypoint |
| `paper` | Paper/Purpur 服务端插件、协议桥接与服务端玩法适配 / Paper server plugin and protocol adapter |

服务器负责命中判定、状态转换、击飞冲量、碰撞计时与伤害规则；客户端只发送输入意图并负责姿态表现。Paper 适配器复用纯 Java 玩法核心，并通过插件消息通道传输与模组 payload 相同的字节布局。

The server owns hit validation, state transitions, impulses, collision timing and damage rules. Clients send input intent and render the pose. The Paper adapter reuses the pure Java gameplay core and transports the same payload byte layouts over plugin-message channels.

## 构建 / Build

环境要求 / Requirements:

- JDK 25
- Minecraft 26.1.2
- Paper API 26.1.2（仅构建 Paper 插件）
- Gradle Wrapper（仓库已包含）

构建所有平台、Paper 插件与通用 JAR / Build all platforms, Paper plugin and universal jar:

```bash
./gradlew build
```

单独构建通用 JAR / Build universal archive:

```bash
./gradlew universalJar
```

启动开发客户端 / Run development clients:

```bash
./gradlew :fabric:runClient
./gradlew :neoforge:runClient
```

## 当前进度 / Status

目前已加入共享玩法规则、Fabric/NeoForge 加载入口、K 键输入同步与状态诊断、J 键自我布娃娃测试入口、服务器端绊倒与背后踢击判定、攻击冷却、布娃娃状态广播、速度驱动的首版动态关节姿态、碰撞伤害规则与摄像机控制。当前新增 universal JAR 构建任务和 Paper 服务端适配器：Paper 插件实现相同的命中规则、击飞、碰撞伤害、状态同步和协议握手。Paper 碰撞采样基于 Bukkit/Paper 可用的地面状态、速度变化与位移变化，和原版服务端的底层碰撞钩子并不完全等价，仍需实际服务器测试。

The build now produces a universal Fabric/NeoForge mod jar and a Paper server adapter. The Paper plugin implements the shared hit rules, knockback, collision damage, ragdoll synchronization and protocol handshake. Its collision sampling uses Paper-visible ground state, velocity and position deltas; it is not identical to the native server collision hooks and still needs runtime validation.

游戏内启动、Paper 实服、Fabric/NeoForge 客户端连接 Paper、多人状态同步和复杂碰撞测试仍待完成。CI 编译通过不代表这些运行时场景已经验证。

In-game startup, Paper runtime, Fabric/NeoForge clients connecting to Paper, multiplayer synchronization and complex collision tests remain pending. A successful CI build is not a substitute for runtime validation.

详见 / See [docs/ROADMAP.md](docs/ROADMAP.md), [docs/PROTOCOL.md](docs/PROTOCOL.md), and [docs/COMPATIBILITY.md](docs/COMPATIBILITY.md).
