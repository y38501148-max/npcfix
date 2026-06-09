package com.muzermat.customnpcsaioptimizer;

import com.muzermat.customnpcsaioptimizer.config.CustomNpcsAiOptimizerConfig;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;

@Mod(CustomNpcsAiOptimizer.MOD_ID)
public final class CustomNpcsAiOptimizer {
    public static final String MOD_ID = "customnpcsaioptimizer";

    public CustomNpcsAiOptimizer() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, CustomNpcsAiOptimizerConfig.SPEC);
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(this::saveCorrectedConfig);
    }

    private void saveCorrectedConfig(ModConfigEvent.Loading event) {
        ModConfig config = event.getConfig();
        if (config.getType() == ModConfig.Type.SERVER && MOD_ID.equals(config.getModId())) {
            CustomNpcsAiOptimizerConfig.SPEC.save();
        }
    }
}
