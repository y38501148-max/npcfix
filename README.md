# NPC仇恨优化

这是给 Minecraft Forge 1.20.1 + CustomNPCs 的服务端优化补丁。它不添加物品、实体、方块、GUI 或网络包，客户端不需要安装。

## 作用

- 降低 CustomNPCs NPC 执行 `NearestAttackableTargetGoal` 的频率。
- 按实体 id 错峰执行仇恨搜索，避免大量 NPC 同一 tick 同时扫描。
- 在 `NPCAttackSelector` 前置快速排除无效目标、过远目标和不需要的 NPC-vs-NPC 候选。
- 降低 NPC 脚本 `UpdateEvent`、碰撞扫描、闲置 NPC 互动扫描的频率。

## 安装

把构建产物放进服务端 `mods` 目录：

```text
build/libs/customnpcs-ai-optimizer-1.2.0.jar
```

服务端仍然必须安装 CustomNPCs。本优化补丁只需要放服务端，玩家客户端不需要放。

## 配置

首次启动后会生成：

```text
world/serverconfig/customnpcsaioptimizer-server.toml
```

升级后如果旧配置缺少新字段，mod 会在配置加载时自动按默认值补齐并写回文件。

默认配置偏保守：

```toml
enabled = true
target_search_interval_ticks = 20
stagger_target_searches = true
max_effective_aggro_range = 12
skip_npc_targets_when_attack_other_factions_disabled = true
players_only_unless_attack_other_factions_enabled = false
npc_update_event_interval_ticks = 10
skip_update_event_when_scripts_disabled = false
collide_scan_interval_ticks = 12
skip_collide_scan_when_scripts_disabled = false
idle_npc_interaction_search_interval_ticks = 40
optimize_player_script_gui = true
skip_unchanged_player_script_saves = true
cache_player_script_gui_data = true
player_script_gui_cache_ttl_ticks = 100
async_player_script_file_saves = true
defer_player_script_live_reloads = true
```

推荐调参：

- NPC 密集区仍然卡：把 `max_effective_aggro_range` 调到 `8`。
- 想进一步降 CPU：把 `target_search_interval_ticks` 调到 `30` 或 `40`。
- 名字初始化脚本通常走 `InitEvent`，不需要靠 `UpdateEvent` 降频。只有 spark 明确显示 `EventHooks.onNPCTick` 或 `NpcEvent.UpdateEvent` 热时，再把 `npc_update_event_interval_ticks` 调到 `20`、`30` 或 `40`。
- 碰撞脚本不重要或只做轻提示：可把 `collide_scan_interval_ticks` 调到 `20`。
- 不需要 NPC 之间闲聊/停下互动：可把 `idle_npc_interaction_search_interval_ticks` 调到 `80`，或者在 NPC 配置里关掉相关互动。
- 玩家脚本页面打开/关闭造成卡顿：保持 `optimize_player_script_gui`、`skip_unchanged_player_script_saves` 和 `cache_player_script_gui_data` 为 `true`。这会跳过无变化关闭时的保存，并缓存打开页面时的服务端脚本数据。
- 玩家脚本内容很大、保存时卡顿：保持 `async_player_script_file_saves` 和 `defer_player_script_live_reloads` 为 `true`。服务端会更新管理页数据并用后台队列写入 `player_scripts.json`，但不会立刻强制所有在线玩家重建脚本实例。新脚本会在玩家重进、脚本重载或服务端重启后生效。
- 需要玩家脚本保存后立刻热更新：把 `defer_player_script_live_reloads` 改成 `false`。这会恢复 CustomNPCs 的即时生效语义，但大脚本、多在线玩家时可能再次出现保存瞬间卡顿。
- 只希望 NPC 搜玩家：把 `players_only_unless_attack_other_factions_enabled` 改成 `true`，但这会明显改变 NPC 对怪物、动物等非玩家目标的行为。

## 验证

用 spark 对比安装前后同一场景：

- `NearestAttackableTargetGoal`
- `NPCAttackSelector`
- `EventHooks.onNPCTick`
- `EntityNPCInterface.onCollide`
- `EntityCustomNpc tick`
- `SPacketScriptGet`
- `SPacketScriptSave`
- `ScriptController.setPlayerScripts`

这些项目应该明显下降。如果下降不明显，通常说明热点转移到了脚本内部逻辑、寻路、碰撞或实体数量本身。
