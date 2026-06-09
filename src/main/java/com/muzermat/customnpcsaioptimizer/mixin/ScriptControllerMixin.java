package com.muzermat.customnpcsaioptimizer.mixin;

import com.muzermat.customnpcsaioptimizer.PlayerScriptGuiDataCache;
import com.muzermat.customnpcsaioptimizer.PlayerScriptSaveDispatcher;
import com.muzermat.customnpcsaioptimizer.config.CustomNpcsAiOptimizerConfig;
import java.io.File;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.controllers.ScriptController;
import noppes.npcs.controllers.data.PlayerScriptData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ScriptController.class, remap = false)
public abstract class ScriptControllerMixin {
    @Shadow
    public PlayerScriptData playerScripts;

    @Shadow
    public long lastPlayerUpdate;

    @Shadow
    public File dir;

    @Inject(method = "setPlayerScripts", at = @At("HEAD"), cancellable = true, remap = false)
    private void customnpcsaioptimizer$savePlayerScriptsAsync(CompoundTag compound, CallbackInfo ci) {
        if (!CustomNpcsAiOptimizerConfig.ENABLED.get()
            || !CustomNpcsAiOptimizerConfig.OPTIMIZE_PLAYER_SCRIPT_GUI.get()
            || !CustomNpcsAiOptimizerConfig.ASYNC_PLAYER_SCRIPT_FILE_SAVES.get()
            || compound == null
            || dir == null) {
            return;
        }

        playerScripts.load(compound);
        if (!CustomNpcsAiOptimizerConfig.DEFER_PLAYER_SCRIPT_LIVE_RELOADS.get()) {
            lastPlayerUpdate = System.currentTimeMillis();
        }
        PlayerScriptGuiDataCache.invalidate();
        PlayerScriptSaveDispatcher.saveAsync(new File(dir, "player_scripts.json"), compound);
        ci.cancel();
    }

    @Inject(method = "setPlayerScripts", at = @At("RETURN"), remap = false)
    private void customnpcsaioptimizer$invalidatePlayerScriptGuiCache(CompoundTag compound, CallbackInfo ci) {
        if (CustomNpcsAiOptimizerConfig.ENABLED.get()
            && CustomNpcsAiOptimizerConfig.OPTIMIZE_PLAYER_SCRIPT_GUI.get()) {
            PlayerScriptGuiDataCache.invalidate();
        }
    }
}
