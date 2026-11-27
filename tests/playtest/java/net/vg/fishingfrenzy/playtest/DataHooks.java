package net.vg.fishingfrenzy.playtest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;
import net.minecraft.SharedConstants;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.storage.LevelResource;
import net.vg.fishingfrenzy.item.fish.FishManager;
import net.vg.fishingfrenzy.item.fish.FishRegistry;
import net.vg.fishingfrenzy.item.fish.FishRules;
import net.vg.playtest.Playtest;

/** Data-driven fish rules checks (test only). */
public final class DataHooks {
    private DataHooks() {}

    /** server ...#dump : prints each fish's built-in rules, one line per fish. */
    public static void dump(ServerPlayer player, String args) {
        //#if >=26.1
        for (FishRegistry f : FishManager.FISH_REGISTRIES) {
            StringBuilder b = new StringBuilder("RULE ").append(f.getFishName());
            b.append(" w=").append(f.getWeight()).append(" q=").append(f.getQuality());
            b.append(" t=").append(f.getMinTime()).append('-').append(f.getMaxTime());
            b.append(" wx=").append(f.isWeatherDependent()).append('/').append(f.isRaining()).append('/').append(f.isThundering());
            b.append(" y=").append(f.getYRange().min().orElse(null)).append('/').append(f.getYRange().max().orElse(null));
            b.append(" lava=").append(f.isLavaFish());
            b.append(" sw=").append(f.getSpawningWeight());
            b.append(" b=");
            f.getBiomes().forEach(k -> b.append(k.identifier()).append(','));
            Playtest.note(b.toString());
        }
        //#endif
    }

    /** server ...#rules NAME... : the rules in effect now (after data packs). */
    public static void rules(ServerPlayer player, String args) {
        for (String name : args.trim().split("\\s+")) {
            FishRegistry f = FishManager.FISH_REGISTRY_MAP.get(name);
            FishRules r = FishRules.of(f, player.level().getServer());
            Playtest.note("RULES " + name + " enabled=" + r.enabled + " time=" + r.minTime + "-" + r.maxTime + " weather=" + r.weather
                    + " y=" + r.minY + "/" + r.maxY + " weight=" + r.catchWeight + " quality=" + r.catchQuality
                    + " riverInTag=" + player.level().getBiome(player.blockPosition()).is(FishRules.biomeTag(f)));
        }
    }

    private static Path packDir(ServerPlayer player) {
        return player.level().getServer().getWorldPath(LevelResource.DATAPACK_DIR).resolve("ff_test_rules");
    }

    private static void write(Path root, String path, String json) throws IOException {
        Path file = root.resolve(path);
        Files.createDirectories(file.getParent());
        Files.writeString(file, json);
    }

    /**
     * server ...#pack : writes a test data pack (run /reload after) that switches bullhead off,
     * makes sturgeon very common, lets walleye bite all day and moves blue discus into rivers.
     */
    public static void pack(ServerPlayer player, String args) throws IOException {
        Path root = packDir(player);
        //#if >=26.1
        int format = SharedConstants.getCurrentVersion().packVersion(PackType.SERVER_DATA).major();
        String meta = "{\"pack\":{\"description\":\"ff test\",\"min_format\":" + format + ",\"max_format\":" + format + "}}";
        //#else
        int format = SharedConstants.getCurrentVersion().getPackVersion(PackType.SERVER_DATA);
        String meta = "{\"pack\":{\"description\":\"ff test\",\"pack_format\":" + format + "}}";
        //#endif
        write(root, "pack.mcmeta", meta);
        String d = "data/fishingfrenzy/";
        write(root, d + "fish_rules/bullhead.json", "{\"enabled\": false}");
        write(root, d + "fish_rules/sturgeon.json", "{\"catch_weight\": 400}");
        write(root, d + "fish_rules/walleye.json", "{\"time\": {\"min\": 0, \"max\": 24000}}");
        write(root, d + "tags/worldgen/biome/fish/blue_discus.json", "{\"replace\": true, \"values\": [\"minecraft:river\"]}");
        Playtest.note("PACK written format " + format);
    }

    /** server ...#unpack : removes the test data pack (run /reload after). */
    public static void unpack(ServerPlayer player, String args) throws IOException {
        Path root = packDir(player);
        if (Files.exists(root)) {
            try (Stream<Path> files = Files.walk(root)) {
                for (Path p : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(p);
            }
        }
        Playtest.note("PACK removed");
    }
}
