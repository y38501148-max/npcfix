package com.muzermat.customnpcsaioptimizer.mixin;

import com.muzermat.customnpcsaioptimizer.OptimizationThrottle;
import com.muzermat.customnpcsaioptimizer.config.CustomNpcsAiOptimizerConfig;
import noppes.npcs.EventHooks;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EventHooks.class, remap = false)
public abstract class EventHooksMixin {
    @Inject(method = "onNPCTick", at = @At("HEAD"), cancellable = true, remap = false)
    private static void customnpcsaioptimizer$skipOrThrottleNpcUpdateEvent(
        EntityNPCInterface npc,
        CallbackInfo ci
    ) {
        if (!CustomNpcsAiOptimizerConfig.ENABLED.get() || npc == null) {
            return;
        }

        if (CustomNpcsAiOptimizerConfig.SKIP_UPDATE_EVENT_WHEN_SCRIPTS_DISABLED.get()
            && !OptimizationThrottle.hasNpcScriptsEnabled(npc)) {
            ci.cancel();
            return;
        }

        int interval = CustomNpcsAiOptimizerConfig.NPC_UPDATE_EVENT_INTERVAL_TICKS.get();
        if (interval > 10 && !OptimizationThrottle.shouldRun(npc, interval)) {
            ci.cancel();
        }
    }
}
