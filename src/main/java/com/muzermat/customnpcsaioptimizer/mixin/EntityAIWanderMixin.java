package com.muzermat.customnpcsaioptimizer.mixin;

import com.muzermat.customnpcsaioptimizer.OptimizationThrottle;
import com.muzermat.customnpcsaioptimizer.config.CustomNpcsAiOptimizerConfig;
import noppes.npcs.ai.EntityAIWander;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EntityAIWander.class, remap = false)
public abstract class EntityAIWanderMixin {
    @Shadow
    private EntityNPCInterface entity;

    @Inject(method = "getNearbyNPC", at = @At("HEAD"), cancellable = true, remap = false)
    private void customnpcsaioptimizer$throttleIdleNpcInteractionSearch(
        CallbackInfoReturnable<EntityNPCInterface> cir
    ) {
        if (!CustomNpcsAiOptimizerConfig.ENABLED.get()) {
            return;
        }

        int interval = CustomNpcsAiOptimizerConfig.IDLE_NPC_INTERACTION_SEARCH_INTERVAL_TICKS.get();
        if (interval > 0 && !OptimizationThrottle.shouldRun(entity, interval)) {
            cir.setReturnValue(null);
        }
    }
}
