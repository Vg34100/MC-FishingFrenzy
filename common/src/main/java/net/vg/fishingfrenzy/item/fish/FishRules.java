package net.vg.fishingfrenzy.item.fish;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//? } else {
/*import net.minecraft.resources.ResourceLocation;
*///? }
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.vg.fishingfrenzy.Constants;
import net.vg.fishingfrenzy.config.ModConfigs;

/**
 * Where and when a fish can be caught and spawn, read from data packs so modpacks can change it
 * per world without touching the mod:
 * <ul>
 *   <li>{@code data/fishingfrenzy/fish_rules/<fish>.json}: enabled, time, weather, height, catch weight and quality</li>
 *   <li>{@code data/fishingfrenzy/tags/worldgen/biome/fish/<fish>.json}: the biomes</li>
 * </ul>
 * Anything a file leaves out keeps the built-in value. Changes apply on {@code /reload}; new spawn
 * biomes apply the next time the world loads.
 */
public final class FishRules {
    public enum Weather { ANY, CLEAR, RAIN, THUNDER }

    public final boolean enabled;
    public final int minTime, maxTime;
    public final Weather weather;
    public final double minY, maxY;
    public final int catchWeight, catchQuality;

    private FishRules(boolean enabled, int minTime, int maxTime, Weather weather, double minY, double maxY, int catchWeight, int catchQuality) {
        this.enabled = enabled;
        this.minTime = minTime;
        this.maxTime = maxTime;
        this.weather = weather;
        this.minY = minY;
        this.maxY = maxY;
        this.catchWeight = catchWeight;
        this.catchQuality = catchQuality;
    }

    // ------------------------------------------------------------------ lookup

    private static final Map<String, FishRules> DEFAULTS = new HashMap<>();
    private static final Map<String, FishRules> LOADED = new HashMap<>();
    private static ResourceManager loadedFrom;

    /** The rules in effect on this server (built-in values where no data pack file says otherwise). */
    public static FishRules of(FishRegistry fish, MinecraftServer server) {
        if (server != null) {
            synchronized (LOADED) {
                ResourceManager manager = server.getResourceManager();
                // A /reload swaps in a new resource manager, which makes us read the files again.
                if (manager != loadedFrom) {
                    load(manager);
                    loadedFrom = manager;
                }
                FishRules rules = LOADED.get(fish.getFishName());
                if (rules != null) return rules;
            }
        }
        return defaults(fish);
    }

    public static FishRules of(FishRegistry fish, Level level) {
        return of(fish, level.getServer());
    }

    public static FishRules defaults(FishRegistry fish) {
        return DEFAULTS.computeIfAbsent(fish.getFishName(), name -> {
            Weather weather = !fish.isWeatherDependent() ? Weather.ANY
                    : fish.isThundering() ? Weather.THUNDER
                    : fish.isRaining() ? Weather.RAIN
                    : Weather.CLEAR;
            //? if >=1.21 {
            double minY = fish.getYRange().min().orElse(Double.NEGATIVE_INFINITY);
            double maxY = fish.getYRange().max().orElse(Double.POSITIVE_INFINITY);
            //? } else {
            /*double minY = fish.getYRange().getMin() == null ? Double.NEGATIVE_INFINITY : fish.getYRange().getMin();
            double maxY = fish.getYRange().getMax() == null ? Double.POSITIVE_INFINITY : fish.getYRange().getMax();
            *///? }
            return new FishRules(true, fish.getMinTime(), fish.getMaxTime(), weather, minY, maxY, fish.getWeight(), fish.getQuality());
        });
    }

    private static void load(ResourceManager manager) {
        LOADED.clear();
        for (FishRegistry fish : FishManager.FISH_REGISTRIES) {
            // Every pack's copy, lowest first (the mod's own file, then data packs), so a pack
            // file only needs the keys it changes.
            FishRules rules = defaults(fish);
            for (Resource resource : manager.getResourceStack(id("fish_rules/" + fish.getFishName() + ".json"))) {
                try (Reader reader = resource.openAsReader()) {
                    rules = parse(JsonParser.parseReader(reader).getAsJsonObject(), rules);
                } catch (Exception e) {
                    Constants.LOGGER.error("Fishing Frenzy: could not read fish rules for {} from {}: {}", fish.getFishName(), resource.sourcePackId(), e.toString());
                }
            }
            LOADED.put(fish.getFishName(), rules);
        }
    }

    private static FishRules parse(JsonObject json, FishRules base) {
        boolean enabled = json.has("enabled") ? json.get("enabled").getAsBoolean() : base.enabled;
        int minTime = base.minTime, maxTime = base.maxTime;
        if (json.has("time")) {
            JsonObject time = json.getAsJsonObject("time");
            minTime = time.has("min") ? time.get("min").getAsInt() : 0;
            maxTime = time.has("max") ? time.get("max").getAsInt() : 24000;
        }
        Weather weather = json.has("weather") ? Weather.valueOf(json.get("weather").getAsString().toUpperCase(java.util.Locale.ROOT)) : base.weather;
        double minY = base.minY, maxY = base.maxY;
        if (json.has("height")) {
            JsonElement height = json.get("height");
            if (height.isJsonObject()) {
                JsonObject h = height.getAsJsonObject();
                minY = h.has("min") ? h.get("min").getAsDouble() : Double.NEGATIVE_INFINITY;
                maxY = h.has("max") ? h.get("max").getAsDouble() : Double.POSITIVE_INFINITY;
            } else {
                minY = Double.NEGATIVE_INFINITY;
                maxY = Double.POSITIVE_INFINITY;   // "height": "any"
            }
        }
        int catchWeight = json.has("catch_weight") ? Math.max(0, json.get("catch_weight").getAsInt()) : base.catchWeight;
        int catchQuality = json.has("catch_quality") ? json.get("catch_quality").getAsInt() : base.catchQuality;
        return new FishRules(enabled, minTime, maxTime, weather, minY, maxY, catchWeight, catchQuality);
    }

    // ------------------------------------------------------------------ checks

    /** The biome tag listing where this fish lives: {@code #fishingfrenzy:fish/<fish>}. */
    public static TagKey<Biome> biomeTag(FishRegistry fish) {
        return TagKey.create(Registries.BIOME, id("fish/" + fish.getFishName()));
    }

    /** Switched on by both the data pack and the player's settings. */
    public boolean active(FishRegistry fish) {
        return enabled && ModConfigs.fishEnabled(fish.getFishName());
    }

    public boolean heightMatches(double y) {
        return y >= minY && y <= maxY;
    }

    /** Lives below sea level only, so it spawns in cave water rather than at the surface. */
    public boolean caveOnly(int seaLevel) {
        return !heightMatches(seaLevel);
    }

    public boolean timeMatches(long dayTime) {
        long t = Math.floorMod(dayTime, 24000);
        return minTime <= maxTime ? t >= minTime && t <= maxTime : t >= minTime || t <= maxTime;
    }

    public boolean weatherMatches(Level level) {
        return switch (weather) {
            case ANY -> true;
            case CLEAR -> !level.isRaining() && !level.isThundering();
            case RAIN -> level.isRaining();
            case THUNDER -> level.isThundering();
        };
    }

    /** Which of the time, weather and height rules fail here (null when none does). */
    public String failure(Level level, double y) {
        if (!heightMatches(y)) return "height";
        if (!timeMatches(dayTime(level))) return "time";
        if (!weatherMatches(level)) return weather == Weather.CLEAR ? "clear_weather" : weather.name().toLowerCase(java.util.Locale.ROOT);
        return null;
    }

    /** True when this fish bites at this spot right now. */
    public boolean bitesAt(FishRegistry fish, Level level, BlockPos pos, double y) {
        if (!active(fish)) return false;
        Holder<Biome> biome = level.getBiome(pos);
        return biome.is(biomeTag(fish)) && failure(level, y) == null;
    }

    public static long dayTime(Level level) {
        //? if >=26.1 {
        return level.getOverworldClockTime();
        //? } else {
        /*return level.getDayTime();
        *///? }
    }

    //? if >=26.1 {
    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("fishingfrenzy", path);
    }
    //? } else if >=1.21 {
    /*private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("fishingfrenzy", path);
    }
    *///? } else {
    /*private static ResourceLocation id(String path) {
        return new ResourceLocation("fishingfrenzy", path);
    }
    *///? }
}
