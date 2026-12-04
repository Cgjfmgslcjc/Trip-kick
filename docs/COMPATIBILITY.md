# 兼容性策略

## 已选定的基础版本

| 组件 | 目标版本 |
| --- | --- |
| Minecraft Java Edition | 26.1.2 |
| Java | 25 |
| Architectury API | 20.1.17 |
| Fabric Loader | 0.19.5 |
| Fabric API | 0.155.2+26.1.2 |
| NeoForge | 26.1.2.99 |
| Architectury Loom | 1.17+（no-remap） |

Architectury 26.1.x 文档明确指出其 API 最低支持 Minecraft 26.1.2；26.1 和 26.1.1 不受支持。因此本项目将目标版本固定为 26.1.2，而不是笼统的 26.1。

## 平台状态

| 平台 | 目标 | 状态 |
| --- | --- | --- |
| Fabric | 客户端、集成服务器、专用服务器 | CI 编译与 JAR 生成通过；游戏内测试待完成 |
| NeoForge | 客户端、集成服务器、专用服务器 | CI 编译与 JAR 生成通过；游戏内测试待完成 |
| Forge | 客户端与服务端 | 独立评估中；若无法可靠适配则不强制支持 |
| Paper / Purpur | Paper 插件 + Fabric/NeoForge 客户端模组 | 已有插件适配器与共享协议 v1；实服互通测试待完成 |

## 兼容性原则

- Fabric 和 NeoForge 共用 `common` 中的玩法逻辑，并通过 universal JAR 合并两套加载元数据与入口。
- Universal JAR 同时携带 Paper 插件描述符与插件入口；Paper-only JAR 作为更小的独立安装选项。
- Paper 插件复用纯 Java 的几何判定、攻击冷却和布娃娃碰撞状态机，通过 `tripkick:*` 插件消息通道与客户端模组通信。
- Paper 的碰撞事件目前由位置、速度和地面状态采样推断；不能宣称与 Fabric/NeoForge 的原生碰撞标志完全一致。
- Forge 不会被错误地标记为 NeoForge 兼容。
- Paper 端需要客户端模组参与协议握手和状态同步；未安装客户端模组的玩家不应被标记为完整支持。
- 每个平台只有在实际编译、启动和多人测试通过后，才会从“骨架/评估中”升级为“已支持”。
