package com.muzermat.customnpcsaioptimizer.mixin;

import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class MobSpawnerNpcRespawnMixin {
    @Inject(method = "m_6518_", at = @At("RETURN"), remap = false)
    private void customnpcsaioptimizer$disableNpcRespawnForSpawnerSpawn(
        ServerLevelAccessor level,
        DifficultyInstance difficulty,
        MobSpawnType spawnType,
        @Nullable SpawnGroupData spawnData,
        @Nullable CompoundTag dataTag,
        CallbackInfoReturnable<SpawnGroupData> cir
    ) {
        if (spawnType != MobSpawnType.SPAWNER || !((Object) this instanceof EntityNPCInterface npc)) {
            return;
        }

        npc.stats.spawnCycle = 3;
        npc.stats.respawnTime = 0;
        npc.killedtime = 0L;
    }
}
