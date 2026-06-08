# 玩家脚本 GUI 优化计划

## 目标

减少反复打开、关闭 CustomNPCs 玩家脚本页面时对服务端主线程造成的开销。

当前 CustomNPCs 的流程是：

- 打开玩家脚本页面时，客户端发送 `SPacketScriptGet(4)`。
- 服务端序列化全局玩家脚本数据，并通过 `PacketGuiData` 回传。
- 关闭页面时，客户端总是发送 `SPacketScriptSave(4, data)`。
- 服务端总是调用 `ScriptController.setPlayerScripts(data)`。
- `setPlayerScripts` 会重新加载玩家脚本数据，写入 `player_scripts.json`，并更新 `lastPlayerUpdate`。

本优化的核心目标是：当玩家只是打开页面又关闭、没有实际修改脚本时，避免不必要的序列化、磁盘写入和玩家脚本重载标记更新。

## 反编译定位结果

相关反编译类：

- `noppes.npcs.client.gui.script.GuiScriptPlayers`
- `noppes.npcs.shared.client.gui.components.GuiWrapper`
- `noppes.npcs.packets.server.SPacketScriptGet`
- `noppes.npcs.packets.server.SPacketScriptSave`
- `noppes.npcs.controllers.ScriptController`
- `noppes.npcs.controllers.data.PlayerScriptData`

关键发现：

- `GuiScriptPlayers` 构造函数会立即发送 `new SPacketScriptGet(4)`。
- `GuiScriptPlayers.save()` 总是发送 `new SPacketScriptSave(4, script.save(new CompoundTag()))`。
- `GuiWrapper.close()` 总是调用 `((IGuiInterface) gui).save()`。
- `SPacketScriptGet.handle()` 在 `type == 4` 时会序列化 `ScriptController.Instance.playerScripts`。
- `SPacketScriptSave.handle()` 在 `type == 4` 时会调用 `ScriptController.Instance.setPlayerScripts(data)`。
- `ScriptController.setPlayerScripts(data)` 会重新加载玩家脚本数据，写入 `player_scripts.json`，并更新 `lastPlayerUpdate`。
- `PlayerScriptData.runScript(...)` 会检查 `ScriptController.Instance.lastPlayerUpdate`；当它变化时，在线玩家的脚本数据会被复制并重新初始化。

## 范围

本计划只做服务端修复。

不加入客户端 GUI mixin。这样可以保持当前优化 mod 的服务端部署模式，也能避免在 dedicated server 上加载 CustomNPCs 的客户端 GUI 类。

## 步骤 1：增加配置项

在服务端配置中增加：

```toml
optimize_player_script_gui = true
skip_unchanged_player_script_saves = true
cache_player_script_gui_data = true
player_script_gui_cache_ttl_ticks = 100
async_player_script_file_saves = true
```

建议含义：

- `optimize_player_script_gui`：玩家脚本 GUI 优化总开关。
- `skip_unchanged_player_script_saves`：当玩家脚本数据没有变化时，跳过 `SPacketScriptSave(4)` 的服务端处理。
- `cache_player_script_gui_data`：缓存 `SPacketScriptGet(4)` 的服务端响应数据。
- `player_script_gui_cache_ttl_ticks`：缓存最大存活 tick 数，避免语言列表、方法列表等数据长期陈旧。
- `async_player_script_file_saves`：真实修改玩家脚本后，主线程只应用内存数据和更新版本号，`player_scripts.json` 由单线程后台队列写入。

## 步骤 2：增加 NBT 指纹工具

新增一个用于稳定比较玩家脚本数据的工具类。

建议类名：

```text
com.muzermat.customnpcsaioptimizer.PlayerScriptNbtFingerprint
```

职责：

- 接收 `CompoundTag`。
- 生成稳定 hash 或规范化字符串。
- 比较两个 `CompoundTag` 是否等价。
- 如果存在可变数据风险，先复制 tag 再计算指纹。

初版可以使用 `CompoundTag.copy().toString()` 作为指纹。如果验证发现输出不稳定，再替换成递归规范化序列化器，并对 compound key 排序。

## 步骤 3：跳过无变化的玩家脚本保存

Mixin 目标类：

```text
noppes.npcs.packets.server.SPacketScriptSave
```

目标方法：

```text
handle()
```

注入方式：

- `@Inject(method = "handle", at = @At("HEAD"), cancellable = true, remap = false)`

需要访问：

- private 字段 `type`
- private 字段 `data`

可通过 `@Shadow` 或 accessor mixin 获取。

逻辑：

1. 如果玩家脚本 GUI 优化未开启，直接返回。
2. 如果 `type != 4`，直接返回。
3. 构造当前服务端玩家脚本 NBT：

```java
CompoundTag current = ScriptController.Instance.playerScripts.save(new CompoundTag());
```

4. 使用 `PlayerScriptNbtFingerprint` 比较 `current` 和客户端发来的 `data`。
5. 如果两者一致，调用 `ci.cancel()`，跳过原始 handler。

预期收益：

- 避免调用 `ScriptController.Instance.setPlayerScripts(data)`。
- 避免同步写入 `player_scripts.json`。
- 避免无意义更新 `lastPlayerUpdate`。
- 避免在线玩家脚本数据被无意义复制和重新初始化。

这是最安全、优先级最高的改动。

## 步骤 4：在服务端缓存玩家脚本 GUI 数据

Mixin 目标类：

```text
noppes.npcs.packets.server.SPacketScriptGet
```

目标方法：

```text
handle()
```

注入方式：

- `@Inject(method = "handle", at = @At("HEAD"), cancellable = true, remap = false)`

需要访问：

- private 字段 `type`
- 继承自 `PacketServerBasic` 的 `player` 字段

逻辑：

1. 如果玩家脚本 GUI 优化未开启，直接返回。
2. 如果 `type != 4`，直接返回。
3. 检查服务端玩家脚本 GUI 数据缓存。
4. 缓存 key 应包含：

```text
玩家脚本 NBT 指纹
ScriptController.Instance.lastLoaded
ScriptController.Instance.lastPlayerUpdate
缓存创建时的 game time / TTL
```

5. 如果缓存有效，直接发送：

```java
Packets.send(player, new PacketGuiData(cachedTag.copy()));
```

6. 调用 `ci.cancel()`，跳过原始 handler。
7. 如果缓存不存在或过期，可以放行原始 handler，或在 mixin 中重建响应数据并写入缓存。

实现注意：

原始 handler 除了玩家脚本内容，还会加入：

- `Methods`
- `Languages`

缓存的数据必须包含这些字段；或者每次发送前重新补齐这些字段。

## 步骤 5：缓存失效

当玩家脚本数据真实发生变化时，清空玩家脚本 GUI 缓存。

Mixin 目标类：

```text
noppes.npcs.controllers.ScriptController
```

目标方法：

```text
setPlayerScripts(CompoundTag)
```

注入方式：

- `@Inject(method = "setPlayerScripts", at = @At("RETURN"), remap = false)`

逻辑：

- 清空缓存的 `PacketGuiData` NBT。
- 清空缓存的指纹。
- 清空缓存时间戳。

如果步骤 3 已经在 `setPlayerScripts` 前取消了无变化保存，那么“打开后直接关闭”的情况不会导致缓存失效。

## 步骤 6：真实修改时异步写盘

Mixin 目标类：

```text
noppes.npcs.controllers.ScriptController
```

目标方法：

```text
setPlayerScripts(CompoundTag)
```

注入方式：

- `@Inject(method = "setPlayerScripts", at = @At("HEAD"), cancellable = true, remap = false)`

逻辑：

1. 如果 `async_player_script_file_saves` 未开启，放行原始逻辑。
2. 在主线程调用 `playerScripts.load(compound)`。
3. 在主线程更新 `lastPlayerUpdate`。
4. 立即清空玩家脚本 GUI 缓存。
5. 将 `compound.copy()` 和 `player_scripts.json` 路径提交到单线程后台队列。
6. 调用 `ci.cancel()`，跳过原始同步写盘。

预期收益：

- 真实大量修改后，服务端主线程不再等待 `NBTJsonUtil.SaveFile` 完成。
- 多次保存会按提交顺序串行写入同一个文件。
- 玩家脚本内存状态仍然在主线程立即生效。

## 步骤 7：验证

测试场景：

1. 打开玩家脚本页面，不做任何修改，直接关闭。
2. 打开玩家脚本页面，修改一个字符，然后关闭。
3. 连续多次快速打开和关闭玩家脚本页面。
4. 使用大型玩家脚本、多 tab 脚本重复测试。
5. 在线玩家存在且玩家脚本启用时重复测试。

预期结果：

- 无变化关闭不会更新 `player_scripts.json` 的修改时间。
- 无变化关闭不会更新 `ScriptController.lastPlayerUpdate`。
- 无变化关闭不会触发玩家脚本重新复制或重新初始化。
- 真实修改仍然可以正确保存。
- 真实大量修改后，`NBTJsonUtil.SaveFile` 不应继续出现在服务端主线程热点中。
- 在 TTL 范围内重复打开页面，应复用服务端缓存数据。
- 真实保存后，缓存应刷新。

建议 profiling：

- 使用 spark 对比优化前后。
- 观察 `SPacketScriptSave.handle`。
- 观察 `ScriptController.setPlayerScripts`。
- 观察 `NBTJsonUtil.SaveFile`。
- 观察关闭玩家脚本页面后是否触发玩家脚本重新初始化。

## 实现顺序

1. 增加配置项。
2. 增加 NBT 指纹工具。
3. 实现“无变化保存跳过”mixin。
4. 验证无变化关闭页面不会写盘。
5. 实现服务端 `SPacketScriptGet(4)` 缓存。
6. 在真实玩家脚本保存后清空缓存。
7. 实现真实修改时的异步写盘。
8. 使用大型脚本场景跑 spark 对比。

## 风险提示

- 异步写盘必须使用单线程队列，并且提交前复制 `CompoundTag`，避免可变 NBT 被后续逻辑修改。
- 非正常崩服仍可能发生“内存已应用但文件尚未落盘”的窗口期；如果更看重绝对落盘一致性，可以关闭 `async_player_script_file_saves`。
- 不要把客户端 GUI 类加入当前通用或服务端 mixin 配置。
- 如果使用 `CompoundTag.toString()` 做指纹，需要验证同一份数据在重复打开时输出稳定。
- 发送缓存 NBT 前必须使用 `copy()`，避免缓存对象被后续逻辑意外修改。
