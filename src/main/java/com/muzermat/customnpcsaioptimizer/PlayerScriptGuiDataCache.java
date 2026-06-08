package com.muzermat.customnpcsaioptimizer;

import java.util.Arrays;
import java.util.stream.Collectors;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import noppes.npcs.NBTTags;
import noppes.npcs.constants.EnumScriptType;
import noppes.npcs.controllers.ScriptController;

public final class PlayerScriptGuiDataCache {
    private static CompoundTag cachedData;
    private static long cachedLastLoaded;
    private static long cachedLastPlayerUpdate;
    private static long cachedAtTick;

    public static synchronized CompoundTag get(ServerPlayer player, int ttlTicks) {
        if (cachedData == null || player == null || player.level() == null) {
            return null;
        }

        ScriptController controller = ScriptController.Instance;
        if (controller == null
            || cachedLastLoaded != controller.lastLoaded
            || cachedLastPlayerUpdate != controller.lastPlayerUpdate) {
            return null;
        }

        if (ttlTicks > 0 && player.level().getGameTime() - cachedAtTick > ttlTicks) {
            return null;
        }

        return cachedData.copy();
    }

    public static synchronized CompoundTag rebuildAndStore(ServerPlayer player) {
        CompoundTag compound = build();
        ScriptController controller = ScriptController.Instance;
        cachedData = compound.copy();
        cachedLastLoaded = controller == null ? 0L : controller.lastLoaded;
        cachedLastPlayerUpdate = controller == null ? 0L : controller.lastPlayerUpdate;
        cachedAtTick = player == null || player.level() == null ? 0L : player.level().getGameTime();
        return compound;
    }

    public static synchronized void invalidate() {
        cachedData = null;
        cachedLastLoaded = 0L;
        cachedLastPlayerUpdate = 0L;
        cachedAtTick = 0L;
    }

    private static CompoundTag build() {
        CompoundTag compound = new CompoundTag();
        ScriptController controller = ScriptController.Instance;
        controller.playerScripts.save(compound);
        compound.put(
            "Methods",
            NBTTags.nbtStringList(Arrays.stream(EnumScriptType.playerScripts)
                .map(scriptType -> scriptType.function)
                .collect(Collectors.toList()))
        );
        compound.put("Languages", controller.nbtLanguages());
        return compound;
    }

    private PlayerScriptGuiDataCache() {
    }
}
