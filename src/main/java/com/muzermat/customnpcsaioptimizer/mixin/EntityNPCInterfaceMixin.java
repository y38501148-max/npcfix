package com.muzermat.customnpcsaioptimizer.mixin;

import com.muzermat.customnpcsaioptimizer.OptimizationThrottle;
import com.muzermat.customnpcsaioptimizer.config.CustomNpcsAiOptimizerConfig;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityNPCInterface.class, remap = false)
public abstract class EntityNPCInterfaceMixin {
    @Inject(method = "onCollide", at = @At("HEAD"), cancellable = true, remap = false)
    private void customnpcsaioptimizer$skipOrThrottleNpcCollisionScan(CallbackInfo ci) {
        if (!CustomNpcsAiOptimizerConfig.ENABLED.get()) {
            return;
        }

        EntityNPCInterface npc = (EntityNPCInterface) (Object) this;
        if (CustomNpcsAiOptimizerConfig.SKIP_COLLIDE_SCAN_WHEN_SCRIPTS_DISABLED.get()
            && !OptimizationThrottle.hasNpcScriptsEnabled(npc)) {
            ci.cancel();
            return;
        }

        int interval = CustomNpcsAiOptimizerConfig.COLLIDE_SCAN_INTERVAL_TICKS.get();
        if (interval > 4 && !OptimizationThrottle.shouldRun(npc, interval)) {
            ci.cancel();
        }
    }
}
