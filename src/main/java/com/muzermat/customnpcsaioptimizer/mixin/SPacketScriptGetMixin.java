package com.muzermat.customnpcsaioptimizer.mixin;

import com.muzermat.customnpcsaioptimizer.PlayerScriptGuiDataCache;
import com.muzermat.customnpcsaioptimizer.config.CustomNpcsAiOptimizerConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import noppes.npcs.packets.PacketServerBasic;
import noppes.npcs.packets.Packets;
import noppes.npcs.packets.client.PacketGuiData;
import noppes.npcs.packets.server.SPacketScriptGet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SPacketScriptGet.class, remap = false)
public abstract class SPacketScriptGetMixin {
    @Shadow
    private int type;

    @Inject(method = "handle", at = @At("HEAD"), cancellable = true, remap = false)
    private void customnpcsaioptimizer$serveCachedPlayerScriptGuiData(CallbackInfo ci) {
        if (!CustomNpcsAiOptimizerConfig.ENABLED.get()
            || !CustomNpcsAiOptimizerConfig.OPTIMIZE_PLAYER_SCRIPT_GUI.get()
            || !CustomNpcsAiOptimizerConfig.CACHE_PLAYER_SCRIPT_GUI_DATA.get()
            || type != 4) {
            return;
        }

        ServerPlayer player = ((PacketServerBasic) (Object) this).player;
        if (player == null) {
            return;
        }

        int ttlTicks = CustomNpcsAiOptimizerConfig.PLAYER_SCRIPT_GUI_CACHE_TTL_TICKS.get();
        CompoundTag data = PlayerScriptGuiDataCache.get(player, ttlTicks);
        if (data == null) {
            data = PlayerScriptGuiDataCache.rebuildAndStore(player);
        }

        Packets.send(player, new PacketGuiData(data.copy()));
        ci.cancel();
    }
}
