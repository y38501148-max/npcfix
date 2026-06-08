package com.muzermat.customnpcsaioptimizer.mixin;

import com.muzermat.customnpcsaioptimizer.config.CustomNpcsAiOptimizerConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import noppes.npcs.ai.selector.NPCAttackSelector;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = NPCAttackSelector.class, remap = false)
public abstract class NPCAttackSelectorMixin {
    @Shadow
    @Final
    private EntityNPCInterface npc;

    @Inject(method = "isEntityApplicable", at = @At("HEAD"), cancellable = true, remap = false)
    private void customnpcsaioptimizer$fastRejectExpensiveCandidates(
        LivingEntity entity,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (!CustomNpcsAiOptimizerConfig.ENABLED.get()) {
            return;
        }

        if (npc == null || entity == null || entity == npc || !entity.isAlive()) {
            cir.setReturnValue(false);
            return;
        }

        int maxAggroRange = CustomNpcsAiOptimizerConfig.MAX_EFFECTIVE_AGGRO_RANGE.get();
        if (maxAggroRange > 0 && !npc.isInRange(entity, maxAggroRange)) {
            cir.setReturnValue(false);
            return;
        }

        boolean canAttackOtherFactions = npc.advanced != null && npc.advanced.attackOtherFactions;
        if (entity instanceof EntityNPCInterface && CustomNpcsAiOptimizerConfig.SKIP_NPC_TARGETS_WHEN_DISABLED.get()
            && !canAttackOtherFactions) {
            cir.setReturnValue(false);
            return;
        }

        if (CustomNpcsAiOptimizerConfig.PLAYERS_ONLY_UNLESS_NPC_FACTIONS_ENABLED.get()
            && !(entity instanceof Player)
            && !canAttackOtherFactions) {
            cir.setReturnValue(false);
        }
    }
}
