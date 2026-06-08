package com.muzermat.customnpcsaioptimizer.mixin;

import com.muzermat.customnpcsaioptimizer.PlayerScriptNbtFingerprint;
import com.muzermat.customnpcsaioptimizer.config.CustomNpcsAiOptimizerConfig;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.controllers.ScriptController;
import noppes.npcs.packets.server.SPacketScriptSave;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SPacketScriptSave.class, remap = false)
public abstract class SPacketScriptSaveMixin {
    @Shadow
    private int type;

    @Shadow
    private CompoundTag data;

    @Inject(method = "handle", at = @At("HEAD"), cancellable = true, remap = false)
    private void customnpcsaioptimizer$skipUnchangedPlayerScriptSave(CallbackInfo ci) {
        if (!CustomNpcsAiOptimizerConfig.ENABLED.get()
            || !CustomNpcsAiOptimizerConfig.OPTIMIZE_PLAYER_SCRIPT_GUI.get()
            || !CustomNpcsAiOptimizerConfig.SKIP_UNCHANGED_PLAYER_SCRIPT_SAVES.get()
            || type != 4
            || data == null
            || ScriptController.Instance == null) {
            return;
        }

        CompoundTag current = ScriptController.Instance.playerScripts.save(new CompoundTag());
        if (PlayerScriptNbtFingerprint.equivalent(current, data)) {
            ci.cancel();
        }
    }
}
