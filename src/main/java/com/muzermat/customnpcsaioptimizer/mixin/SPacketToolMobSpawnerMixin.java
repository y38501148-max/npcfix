package com.muzermat.customnpcsaioptimizer.mixin;

import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import noppes.npcs.packets.server.SPacketToolMobSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SPacketToolMobSpawner.class, remap = false)
public abstract class SPacketToolMobSpawnerMixin {
    @Inject(method = "createMobSpawner", at = @At("HEAD"), remap = false)
    private static void customnpcsaioptimizer$disableNpcRespawnForMobSpawner(
        BlockPos pos,
        CompoundTag compound,
        Player player,
        CallbackInfo ci
    ) {
        if (compound == null || !isCustomNpcEntity(compound.getString("id"))) {
            return;
        }

        compound.putInt("SpawnCycle", 3);
        compound.putInt("RespawnTime", 0);
        compound.remove("KilledTime");
    }

    private static boolean isCustomNpcEntity(String id) {
        String normalized = id == null ? "" : id.toLowerCase(Locale.ROOT);
        return normalized.equals("customnpcs:customnpc")
            || normalized.equals("customnpcs:customnpc64x32")
            || normalized.equals("customnpcs:customnpcalex")
            || normalized.equals("customnpcs:customnpcclassic")
            || normalized.equals("customnpcs:npcpony")
            || normalized.equals("customnpcs:npccrystal")
            || normalized.equals("customnpcs:npcslime")
            || normalized.equals("customnpcs:npcdragon")
            || normalized.equals("customnpcs:npcgolem")
            || normalized.equals("customnpcs.customnpc")
            || normalized.equals("customnpcs.customnpc64x32")
            || normalized.equals("customnpcs.customnpcalex")
            || normalized.equals("customnpcs.customnpcclassic")
            || normalized.equals("customnpcs.npcpony")
            || normalized.equals("customnpcs.npccrystal")
            || normalized.equals("customnpcs.npcslime")
            || normalized.equals("customnpcs.npcdragon")
            || normalized.equals("customnpcs.npcgolem");
    }
}
