package net.vg.fishingfrenzy.config;

import com.mojang.datafixers.util.Pair;
import net.vg.fishingfrenzy.Constants;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class ModConfigs {
    public static SimpleConfig CONFIG;
    private static ModConfigProvider configs;

    public static boolean EASY_MODE;
    public static boolean FISHINGREAL_COMPAT_ENABLED;
    /** Lava fishing outside the Nether (a weaker pool). */
    public static boolean OVERWORLD_LAVA_FISHING = true;
    /** Scales natural spawn weights of every fish (applied at startup). */
    public static double SPAWN_MULTIPLIER = 1.0;
    /** Scales how often a rod catch is a Fishing Frenzy fish rather than other loot. */
    public static double CATCH_MULTIPLIER = 1.0;
    /** Lava fish stop spawning naturally once this many are within 32 blocks. */
    public static int NETHER_FISH_CAP = 4;
    private static final Map<String, Boolean> FISH_ENABLED = new HashMap<>();



    public static String[] necessaryConfigs = {
        "config.easy.mode",
        "config.compat.fishingreal.enabled"
    };

    public static void registerConfigs() {
        Constants.LOGGER.info("Registering mod configurations.");
        configs = new ModConfigProvider();
        createConfigs();

        CONFIG = SimpleConfig.of(Constants.MOD_ID + "config").provider(configs).request();

        assignConfigs();
    }

    private static void createConfigs() {
        Constants.LOGGER.debug("Creating default configuration values.");
        configs.addKeyValuePair(new Pair<>("config.easy.mode", false), Arrays.asList(
                "Makes the fish easier to get by removing the weather, time, and height conditions",
                "Default: false"
        ));
        configs.addKeyValuePair(new Pair<>("config.compat.fishingreal.enabled", true), Arrays.asList(
                "Enable compatibility bridge for Fishing Real when installed",
                "Default: true"
        ));
        configs.addKeyValuePair(new Pair<>("config.lava.overworld", true), Arrays.asList(
                "Lets the Nether Fishing Rod fish in lava outside the Nether (a weaker pool)",
                "Default: true"
        ));
        configs.addKeyValuePair(new Pair<>("config.spawn.multiplier", 1.0), Arrays.asList(
                "Multiplies how often fish spawn naturally (0 = never, 2 = twice as often). Needs a restart",
                "Default: 1.0"
        ));
        configs.addKeyValuePair(new Pair<>("config.catch.multiplier", 1.0), Arrays.asList(
                "Multiplies how often a rod catch is a fish from this mod instead of other loot (0 to 3)",
                "Default: 1.0"
        ));
        configs.addKeyValuePair(new Pair<>("config.nether.fish.cap", 4), Arrays.asList(
                "Lava fish stop spawning naturally once this many are within 32 blocks",
                "Default: 4"
        ));

    }

    private static void assignConfigs() {
        Constants.LOGGER.info("Assigning configuration values.");
        // Assign configuration values to fields
        EASY_MODE = CONFIG.getOrDefault("config.easy.mode", false);
        FISHINGREAL_COMPAT_ENABLED = CONFIG.getOrDefault("config.compat.fishingreal.enabled", true);
        OVERWORLD_LAVA_FISHING = CONFIG.getOrDefault("config.lava.overworld", true);
        SPAWN_MULTIPLIER = Math.max(0, CONFIG.getOrDefault("config.spawn.multiplier", 1.0));
        CATCH_MULTIPLIER = Math.max(0, Math.min(3, CONFIG.getOrDefault("config.catch.multiplier", 1.0)));
        NETHER_FISH_CAP = Math.max(0, CONFIG.getOrDefault("config.nether.fish.cap", 4));


        Constants.LOGGER.info("All {} configurations have been set properly.", configs.getConfigsList().size());
    }

    public static void saveConfigs() {
        Constants.LOGGER.info("Saving current configuration values.");
        CONFIG.set("config.easy.mode", EASY_MODE);
        CONFIG.set("config.compat.fishingreal.enabled", FISHINGREAL_COMPAT_ENABLED);
        CONFIG.set("config.lava.overworld", OVERWORLD_LAVA_FISHING);
        CONFIG.set("config.spawn.multiplier", SPAWN_MULTIPLIER);
        CONFIG.set("config.catch.multiplier", CATCH_MULTIPLIER);
        CONFIG.set("config.nether.fish.cap", NETHER_FISH_CAP);
        FISH_ENABLED.forEach((name, on) -> CONFIG.set(fishKey(name), on));


        CONFIG.save();
        Constants.LOGGER.info("Configuration values saved successfully.");
    }

    private static String fishKey(String name) {
        return "config.fish." + name + ".enabled";
    }

    /** Reads (and on first run writes) one on/off switch per fish. Call after the fish are registered. */
    public static void registerFishConfigs(Collection<String> names) {
        boolean added = false;
        // Settings added after a config file already exists are written in place, never by rebuilding the file.
        if (CONFIG.get("config.lava.overworld") == null) { CONFIG.set("config.lava.overworld", OVERWORLD_LAVA_FISHING); added = true; }
        if (CONFIG.get("config.spawn.multiplier") == null) { CONFIG.set("config.spawn.multiplier", SPAWN_MULTIPLIER); added = true; }
        if (CONFIG.get("config.catch.multiplier") == null) { CONFIG.set("config.catch.multiplier", CATCH_MULTIPLIER); added = true; }
        if (CONFIG.get("config.nether.fish.cap") == null) { CONFIG.set("config.nether.fish.cap", NETHER_FISH_CAP); added = true; }
        for (String name : names) {
            if (CONFIG.get(fishKey(name)) == null) {
                CONFIG.set(fishKey(name), true);
                added = true;
            }
            FISH_ENABLED.put(name, CONFIG.getOrDefault(fishKey(name), true));
        }
        if (added) CONFIG.save();
    }

    public static boolean fishEnabled(String name) {
        return FISH_ENABLED.getOrDefault(name, true);
    }

    public static void setFishEnabled(String name, boolean enabled) {
        FISH_ENABLED.put(name, enabled);
    }
}
