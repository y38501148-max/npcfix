package com.muzermat.customnpcsaioptimizer.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class CustomNpcsAiOptimizerConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.IntValue TARGET_SEARCH_INTERVAL_TICKS;
    public static final ForgeConfigSpec.BooleanValue STAGGER_TARGET_SEARCHES;
    public static final ForgeConfigSpec.IntValue MAX_EFFECTIVE_AGGRO_RANGE;
    public static final ForgeConfigSpec.BooleanValue SKIP_NPC_TARGETS_WHEN_DISABLED;
    public static final ForgeConfigSpec.BooleanValue PLAYERS_ONLY_UNLESS_NPC_FACTIONS_ENABLED;
    public static final ForgeConfigSpec.BooleanValue SKIP_UPDATE_EVENT_WHEN_SCRIPTS_DISABLED;
    public static final ForgeConfigSpec.IntValue NPC_UPDATE_EVENT_INTERVAL_TICKS;
    public static final ForgeConfigSpec.BooleanValue SKIP_COLLIDE_SCAN_WHEN_SCRIPTS_DISABLED;
    public static final ForgeConfigSpec.IntValue COLLIDE_SCAN_INTERVAL_TICKS;
    public static final ForgeConfigSpec.IntValue IDLE_NPC_INTERACTION_SEARCH_INTERVAL_TICKS;
    public static final ForgeConfigSpec.BooleanValue OPTIMIZE_PLAYER_SCRIPT_GUI;
    public static final ForgeConfigSpec.BooleanValue SKIP_UNCHANGED_PLAYER_SCRIPT_SAVES;
    public static final ForgeConfigSpec.BooleanValue CACHE_PLAYER_SCRIPT_GUI_DATA;
    public static final ForgeConfigSpec.IntValue PLAYER_SCRIPT_GUI_CACHE_TTL_TICKS;
    public static final ForgeConfigSpec.BooleanValue ASYNC_PLAYER_SCRIPT_FILE_SAVES;
    public static final ForgeConfigSpec.BooleanValue DEFER_PLAYER_SCRIPT_LIVE_RELOADS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("customnpcs_target_search");
        ENABLED = builder
            .comment("Master switch for CustomNPCs target-search optimizations.")
            .define("enabled", true);
        TARGET_SEARCH_INTERVAL_TICKS = builder
            .comment("How often each NPC is allowed to run a new nearest-target search. Vanilla/CustomNPCs uses about 4 ticks.")
            .defineInRange("target_search_interval_ticks", 20, 4, 200);
        STAGGER_TARGET_SEARCHES = builder
            .comment("Spread NPC target searches across ticks using the entity id, avoiding one large spike.")
            .define("stagger_target_searches", true);
        MAX_EFFECTIVE_AGGRO_RANGE = builder
            .comment("Caps CustomNPCs aggro-range checks. Set 0 to keep each NPC's original AggroRange.")
            .defineInRange("max_effective_aggro_range", 12, 0, 128);
        SKIP_NPC_TARGETS_WHEN_DISABLED = builder
            .comment("Skip NPC-vs-NPC candidates before expensive checks when attackOtherFactions is disabled.")
            .define("skip_npc_targets_when_attack_other_factions_disabled", true);
        PLAYERS_ONLY_UNLESS_NPC_FACTIONS_ENABLED = builder
            .comment("When true, non-player targets are skipped unless attackOtherFactions is enabled. This changes combat behavior more strongly.")
            .define("players_only_unless_attack_other_factions_enabled", false);
        builder.pop();

        builder.push("customnpcs_script_events");
        SKIP_UPDATE_EVENT_WHEN_SCRIPTS_DISABLED = builder
            .comment("Optional: skip NPC UpdateEvent construction/posting when the NPC's own script system is disabled. Keep false if most NPCs use scripts or another mod listens to CustomNPCs API NPC update events.")
            .define("skip_update_event_when_scripts_disabled", false);
        NPC_UPDATE_EVENT_INTERVAL_TICKS = builder
            .comment("How often scripted NPC UpdateEvent may run. CustomNPCs calls it about every 10 ticks; values above 10 reduce script/update pressure.")
            .defineInRange("npc_update_event_interval_ticks", 10, 10, 200);
        builder.pop();

        builder.push("customnpcs_collision");
        SKIP_COLLIDE_SCAN_WHEN_SCRIPTS_DISABLED = builder
            .comment("Optional: skip NPC collision AABB scans when the NPC's own script system is disabled. Keep false if another mod listens to CustomNPCs API NPC collide events.")
            .define("skip_collide_scan_when_scripts_disabled", false);
        COLLIDE_SCAN_INTERVAL_TICKS = builder
            .comment("How often each NPC may scan nearby living entities for collision events. CustomNPCs uses about 4 ticks.")
            .defineInRange("collide_scan_interval_ticks", 12, 4, 200);
        builder.pop();

        builder.push("customnpcs_idle_ai");
        IDLE_NPC_INTERACTION_SEARCH_INTERVAL_TICKS = builder
            .comment("Limits idle NPC-vs-NPC social interaction searches during wandering. Set 0 to keep CustomNPCs behavior.")
            .defineInRange("idle_npc_interaction_search_interval_ticks", 40, 0, 400);
        builder.pop();

        builder.push("customnpcs_player_script_gui");
        OPTIMIZE_PLAYER_SCRIPT_GUI = builder
            .comment("Master switch for server-side Player Scripts GUI optimizations.")
            .define("optimize_player_script_gui", true);
        SKIP_UNCHANGED_PLAYER_SCRIPT_SAVES = builder
            .comment("Skip Player Scripts save packets when the submitted script data is identical to the server copy.")
            .define("skip_unchanged_player_script_saves", true);
        CACHE_PLAYER_SCRIPT_GUI_DATA = builder
            .comment("Cache Player Scripts GUI data on the server to reduce repeated serialization when the page is opened.")
            .define("cache_player_script_gui_data", true);
        PLAYER_SCRIPT_GUI_CACHE_TTL_TICKS = builder
            .comment("Maximum lifetime for cached Player Scripts GUI data. Set 0 to disable TTL expiry and rely on save invalidation.")
            .defineInRange("player_script_gui_cache_ttl_ticks", 100, 0, 12000);
        ASYNC_PLAYER_SCRIPT_FILE_SAVES = builder
            .comment("Write player_scripts.json on a single background thread after applying player script changes in memory.")
            .define("async_player_script_file_saves", true);
        DEFER_PLAYER_SCRIPT_LIVE_RELOADS = builder
            .comment("Avoid the large online-player script reload spike after saving the Player Scripts GUI. Saved changes are visible in the GUI and on disk, but already-online players keep their current script instances until relog/script reload/server restart.")
            .define("defer_player_script_live_reloads", true);
        builder.pop();

        SPEC = builder.build();
    }

    private CustomNpcsAiOptimizerConfig() {
    }
}
