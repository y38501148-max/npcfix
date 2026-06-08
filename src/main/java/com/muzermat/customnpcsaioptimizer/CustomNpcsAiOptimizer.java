package com.muzermat.customnpcsaioptimizer;

import com.muzermat.customnpcsaioptimizer.config.CustomNpcsAiOptimizerConfig;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(CustomNpcsAiOptimizer.MOD_ID)
public final class CustomNpcsAiOptimizer {
    public static final String MOD_ID = "customnpcsaioptimizer";

    public CustomNpcsAiOptimizer() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, CustomNpcsAiOptimizerConfig.SPEC);
    }
}
