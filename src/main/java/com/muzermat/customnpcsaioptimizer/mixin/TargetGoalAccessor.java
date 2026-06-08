package com.muzermat.customnpcsaioptimizer.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = TargetGoal.class, remap = false)
public interface TargetGoalAccessor {
    @Accessor("f_26135_")
    Mob customnpcsaioptimizer$getMob();
}
