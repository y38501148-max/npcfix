package com.muzermat.customnpcsaioptimizer;

import net.minecraft.world.entity.Entity;
import noppes.npcs.entity.EntityNPCInterface;

public final class OptimizationThrottle {
    public static boolean shouldRun(Entity entity, int intervalTicks) {
        if (entity == null || intervalTicks <= 1 || entity.level() == null) {
            return true;
        }

        long tick = entity.level().getGameTime() + entity.getId();
        return Math.floorMod(tick, intervalTicks) == 0L;
    }

    public static boolean hasNpcScriptsEnabled(EntityNPCInterface npc) {
        return npc != null && npc.script != null && npc.script.getEnabled();
    }

    private OptimizationThrottle() {
    }
}
