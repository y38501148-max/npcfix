package com.muzermat.customnpcsaioptimizer;

import java.util.TreeSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

public final class PlayerScriptNbtFingerprint {
    public static boolean equivalent(CompoundTag first, CompoundTag second) {
        return fingerprint(first).equals(fingerprint(second));
    }

    public static String fingerprint(CompoundTag tag) {
        StringBuilder builder = new StringBuilder();
        appendTag(builder, tag == null ? new CompoundTag() : tag.copy());
        return builder.toString();
    }

    private static void appendTag(StringBuilder builder, Tag tag) {
        if (tag instanceof CompoundTag compound) {
            builder.append('{');
            for (String key : new TreeSet<>(compound.getAllKeys())) {
                builder.append(key.length()).append(':').append(key).append('=');
                appendTag(builder, compound.get(key));
                builder.append(';');
            }
            builder.append('}');
            return;
        }

        if (tag instanceof ListTag list) {
            builder.append('[');
            for (int i = 0; i < list.size(); i++) {
                appendTag(builder, list.get(i));
                builder.append(',');
            }
            builder.append(']');
            return;
        }

        builder.append(tag == null ? "null" : tag.toString());
    }

    private PlayerScriptNbtFingerprint() {
    }
}
