# TripKick

一个面向 Minecraft Java Edition 26.1.2 的多人模组：玩家按住按键伸腿绊倒他人，也可以从目标背后踢击，并同步布娃娃状态。

A multiplayer Minecraft Java Edition 26.1.2 mod featuring held-key trips, rear kicks, and synchronized ragdoll state.

## 功能设计 / Gameplay

- 按住 **K**（默认，可在控制设置中修改）伸腿。
- 目标从前方进入绊倒区域时，会被绊倒并进入布娃娃状态。
- 玩家从目标背后踢击时，目标会沿自身朝向向前飞出，并进入相同的布娃娃状态。
- 布娃娃状态下，空中或地面连续 1 秒没有新的碰撞事件即可恢复；每次新的碰撞都会重置计时，持续接触同一障碍只算一次碰撞。
- 布娃娃状态可以与鞘翅飞行并存。
- 布娃娃期间仍可切换快捷栏物品、打开背包；受伤时关闭背包。
- 布娃娃第一次碰撞必定造成一次轻微伤害；之后只有相邻碰撞事件之间的垂直下降高度超过 2.5 格才触发摔落伤害，持续接触不重复结算，缓坡滚落不会连续受伤。
- 布娃娃期间由碰撞事件负责摔落伤害结算，并清理原版累计摔落距离，避免同一次落地重复扣血；鞘翅飞行时抑制布娃娃碰撞摔落伤害。

## 平台目标 / Platform targets

| 平台 / Platform | 计划 / Plan |
| --- | --- |
| Fabric 26.1.2 | 客户端与服务端模组 / Client and server mod |
| NeoForge 26.1.2 | 客户端与服务端模组 / Client and server mod |
| Forge | 单独评估；无法可靠适配时不强制支持 / Evaluate separately |
| Paper / Purpur | 评估服务端插件 + 必需的客户端模组 / Evaluate plugin + required client mod |

Fabric 和 NeoForge 共用 `common` 中的玩法逻辑。Paper 服务端插件本身无法实现客户端布娃娃动画，因此必须配合客户端模组与协议握手。

Fabric and NeoForge share gameplay logic in `common`. A Paper plugin alone cannot render client-side ragdoll animation, so Paper support would require a companion client mod and protocol handshake.

## 工程结构 / Architecture

| 模块 / Module | 职责 / Responsibility |
| --- | --- |
| `common` | 共享玩法逻辑、状态机、配置与网络协议 / Shared rules, state machine, config and protocol |
| `fabric` | Fabric 加载器入口 / Fabric entrypoint |
| `neoforge` | NeoForge 加载器入口 / NeoForge entrypoint |

服务器负责命中判定、状态转换、击飞冲量、碰撞计时与伤害规则；客户端只发送输入意图并负责姿态表现。

The server owns hit validation, state transitions, impulses, collision timing and damage rules. Clients send input intent and render the pose.

## 构建 / Build

环境要求 / Requirements:

- JDK 25
- Minecraft 26.1.2
- Gradle Wrapper（仓库已包含）

构建所有已配置平台 / Build all configured platforms:

```bash
./gradlew build
```

启动开发客户端 / Run development clients:

```bash
./gradlew :fabric:runClient
./gradlew :neoforge:runClient
```

## 当前进度 / Status

目前已加入共享玩法规则、Fabric/NeoForge 工程入口、K 键按住/松开输入同步、服务器端绊倒与背后踢击判定、攻击冷却、布娃娃状态广播，以及首版布娃娃姿态和受伤关闭背包逻辑。最新 CI 已通过 JDK 25 / Gradle 构建与测试，并生成 Fabric、NeoForge JAR；游戏内启动和多人实测仍待完成。

已加入首版固定布娃娃姿态 Mixin、头部固定的第一人称摄像机（左右各 65°、上下各 35°的有限视角，不能转到背后），并在服务器确认实际受伤后通知客户端关闭背包界面。摄像机实现已通过 JDK 25 / Gradle 的 Fabric 与 NeoForge CI 构建；仍需在实际游戏中验证镜头跟随、碰撞遮挡和视角边界。仍在开发：动态关节物理/姿态插值、碰撞高度阈值摔落伤害已接入首版，仍需在游戏内验证伤害数值、连续坡面碰撞与原版伤害兼容性；各加载器的实际启动和多人测试仍待完成。

Implemented so far: shared gameplay rules, Fabric/NeoForge entrypoints, K-key input synchronization, server-side trip/rear-kick detection, attack cooldowns, ragdoll-state replication, an initial ragdoll pose and close-inventory-on-damage logic. The latest CI passed the JDK 25 / Gradle build and tests and produced Fabric and NeoForge jars; in-game startup and multiplayer testing remain.

An initial fixed ragdoll pose mixin and a head-anchored first-person ragdoll camera are included. The camera is limited to 65° left/right and 35° up/down, and cannot turn behind the body. The camera implementation has passed the JDK 25 / Gradle CI build for Fabric and NeoForge; in-game checks for head tracking, collision clipping and view limits are still pending. Confirmed damage also triggers a client-side inventory-close signal. Still in development: dynamic joint physics/pose interpolation, collision-height-based fall damage has an initial server-side implementation and still needs in-game validation for damage values, slope contacts and vanilla compatibility; runtime/multiplayer validation remains pending.

详见 / See [docs/ROADMAP.md](docs/ROADMAP.md), [docs/PROTOCOL.md](docs/PROTOCOL.md), and [docs/COMPATIBILITY.md](docs/COMPATIBILITY.md).
