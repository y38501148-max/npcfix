package com.muzermat.customnpcsaioptimizer.mixin;

import com.muzermat.customnpcsaioptimizer.config.CustomNpcsAiOptimizerConfig;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import noppes.npcs.ai.target.NpcNearestAttackableTargetGoal;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = NearestAttackableTargetGoal.class, remap = false)
public abstract class NearestAttackableTargetGoalMixin {
    @Inject(method = "m_8036_", at = @At("HEAD"), cancellable = true, remap = false)
    private void customnpcsaioptimizer$throttleCustomNpcTargetSearch(CallbackInfoReturnable<Boolean> cir) {
        if (!CustomNpcsAiOptimizerConfig.ENABLED.get()) {
            return;
        }

        if (!((Object) this instanceof NpcNearestAttackableTargetGoal<?>)) {
            return;
        }

        Mob mob = ((TargetGoalAccessor) this).customnpcsaioptimizer$getMob();
        if (!(mob instanceof EntityNPCInterface npc)) {
            return;
        }

        if (!npc.isAlive() || npc.stats == null || npc.ais == null || npc.stats.aggroRange <= 0) {
            cir.setReturnValue(false);
            return;
        }

        int interval = CustomNpcsAiOptimizerConfig.TARGET_SEARCH_INTERVAL_TICKS.get();
        if (interval <= 4) {
            return;
        }

        long tick = npc.level().getGameTime();
        if (CustomNpcsAiOptimizerConfig.STAGGER_TARGET_SEARCHES.get()) {
            tick += npc.getId();
        }

        if (Math.floorMod(tick, interval) != 0L) {
            cir.setReturnValue(false);
        }
    }
}
