package com.muzermat.customnpcsaioptimizer;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.util.NBTJsonUtil;

public final class PlayerScriptSaveDispatcher {
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "customnpcs-ai-optimizer-player-script-save");
        thread.setDaemon(true);
        return thread;
    });

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(PlayerScriptSaveDispatcher::shutdown, "customnpcs-ai-optimizer-save-shutdown"));
    }

    public static void saveAsync(File file, CompoundTag data) {
        CompoundTag copy = data.copy();
        EXECUTOR.execute(() -> save(file, copy));
    }

    private static void shutdown() {
        EXECUTOR.shutdown();
        try {
            if (!EXECUTOR.awaitTermination(10L, TimeUnit.SECONDS)) {
                EXECUTOR.shutdownNow();
            }
        } catch (InterruptedException exception) {
            EXECUTOR.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private static void save(File file, CompoundTag data) {
        try {
            NBTJsonUtil.SaveFile(file, data);
        } catch (IOException | NBTJsonUtil.JsonException exception) {
            exception.printStackTrace();
        }
    }

    private PlayerScriptSaveDispatcher() {
    }
}
