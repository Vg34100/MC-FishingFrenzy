package net.vg.fishingfrenzy.journal;

import dev.architectury.registry.registries.DeferredRegister;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//? } else {
/*import net.minecraft.resources.ResourceLocation;
*///? }
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.vg.fishingfrenzy.Constants;
import net.vg.fishingfrenzy.item.fish.FishManager;
import net.vg.fishingfrenzy.item.fish.FishRegistry;

/**
 * The fish journal's data: two vanilla custom stats per fish (times caught, biggest catch in
 * millimetres). Vanilla saves them with the player and sends them to the client on request,
 * so the journal needs no networking of its own, and they also show in the Statistics screen.
 */
public final class FishJournal {
    //? if >=26.1 {
    public static final DeferredRegister<Identifier> STATS = DeferredRegister.create(Constants.MOD_ID, Registries.CUSTOM_STAT);
    //? } else {
    /*public static final DeferredRegister<ResourceLocation> STATS = DeferredRegister.create(Constants.MOD_ID, Registries.CUSTOM_STAT);
    *///? }
    private static final Map<Item, FishRegistry> BY_ITEM = new HashMap<>();
    /** The exact id objects put in the registry: vanilla looks stat values up by identity. */
    private static final Map<String, Object> IDS = new HashMap<>();

    private FishJournal() {}

    /** Journal milestones in percent of fish caught, and their advancements (fishingfrenzy:journal/...). */
    public static final int[] MILESTONES = {25, 50, 75, 100};
    private static final String[] MILESTONE_ADVANCEMENTS = {"quarter", "half", "three_quarters", "complete"};

    //? if >=26.1 {
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID, path);
    }
    //? } else if >=1.21 {
    /*public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, path);
    }
    *///? } else {
    /*public static ResourceLocation id(String path) {
        return new ResourceLocation(Constants.MOD_ID, path);
    }
    *///? }

    public static Stat<?> caught(FishRegistry fish) {
        return caught(JournalFish.of(fish));
    }

    public static Stat<?> biggest(FishRegistry fish) {
        return biggest(JournalFish.of(fish));
    }

    private static final String MOUNTED = "mount_trophy_fish";

    /** fishingfrenzy:mount_trophy_fish, counted each time a fish goes up on a Trophy Plaque. */
    public static Stat<?> mountedStat() {
        return stat(MOUNTED, StatFormatter.DEFAULT);
    }

    public static Stat<?> caught(JournalFish fish) {
        return stat(fish.name() + "_caught", StatFormatter.DEFAULT);
    }

    public static Stat<?> biggest(JournalFish fish) {
        return stat(fish.name() + "_biggest", StatFormatter.DIVIDE_BY_TEN);
    }

    //? if >=26.1 {
    private static Stat<?> stat(String path, StatFormatter formatter) {
        return Stats.CUSTOM.get((Identifier) IDS.get(path), formatter);
    }
    //? } else {
    /*private static Stat<?> stat(String path, StatFormatter formatter) {
        return Stats.CUSTOM.get((ResourceLocation) IDS.get(path), formatter);
    }
    *///? }

    public static void register() {
        for (JournalFish fish : JournalFish.all()) {
            for (String suffix : new String[]{"_caught", "_biggest"}) {
                var id = id(fish.name() + suffix);
                IDS.put(id.getPath(), id);
                STATS.register(id.getPath(), () -> id);
            }
        }
        // Like vanilla's interact_with_* stats: fish mounted on Trophy Plaques.
        var mounted = id(MOUNTED);
        IDS.put(mounted.getPath(), mounted);
        STATS.register(mounted.getPath(), () -> mounted);
        STATS.register();
    }

    /** Creates the Stat objects (with their formatters) once the registry holds the ids. */
    public static void createStats() {
        int missing = 0;
        for (JournalFish fish : JournalFish.all()) {
            if (!registered(fish)) {
                missing++;
                continue;
            }
            caught(fish);
            biggest(fish);
        }
        mountedStat();
        if (missing > 0) {
            Constants.LOGGER.error("Fish journal: {} fish stats were not registered", missing);
        }
    }

    public static boolean registered(FishRegistry fish) {
        return registered(JournalFish.of(fish));
    }

    public static boolean registered(JournalFish fish) {
        return fish != null && BuiltInRegistries.CUSTOM_STAT.containsKey(id(fish.name() + "_caught"))
                && BuiltInRegistries.CUSTOM_STAT.containsKey(id(fish.name() + "_biggest"));
    }

    /** The mod fish this item is, or null (vanilla fish included: use {@link JournalFish#forItem}). */
    public static FishRegistry fishFor(Item item) {
        if (BY_ITEM.isEmpty()) {
            for (FishRegistry fish : FishManager.FISH_REGISTRIES) {
                BY_ITEM.put(fish.getFishRegistry().get(), fish);
            }
        }
        return BY_ITEM.get(item);
    }

    /** Typical length in millimetres, from the fish's body width. */
    public static int typicalLength(FishRegistry fish) {
        return Math.round(fish.getEntityWidth() * 1000);
    }

    /** Whether this fish counts in this world: vanilla fish always do, mod fish unless switched off. */
    public static boolean active(JournalFish fish, net.minecraft.server.MinecraftServer server) {
        return fish.vanilla() || net.vg.fishingfrenzy.item.fish.FishRules.of(fish.mod(), server).active(fish.mod());
    }

    /** Records rod catches. Called from the fishing-rod advancement trigger, which every rod fires. */
    public static void record(ServerPlayer player, Collection<ItemStack> caughtItems) {
        for (ItemStack stack : caughtItems) {
            JournalFish fish = JournalFish.forItem(stack.getItem());
            if (fish == null || !registered(fish)) {
                continue;
            }
            Stat<?> caught = caught(fish);
            int before = player.getStats().getValue(caught);
            player.getStats().setValue(player, caught, before + stack.getCount());
            CatchFanfare.play(player, fish, before == 0);
            // Husbandry advancements (data/fishingfrenzy/advancement/husbandry).
            if (fish.quality() >= 1) award(player, "husbandry/rare_find");
            if (fish.quality() >= 3) award(player, "husbandry/once_in_a_blue_moon");
            if (fish.mod() != null && fish.mod().isLavaFish()) award(player, "husbandry/lava_angler");
            int length = Math.round(fish.typicalLengthMm() * (0.7f + player.getRandom().nextFloat() * 0.6f));
            Stat<?> biggest = biggest(fish);
            int best = player.getStats().getValue(biggest);
            if (length > best) {
                player.getStats().setValue(player, biggest, length);
                if (before > 0 && best > 0) CatchFanfare.record(player);
            }
        }
        awardMilestones(player);
    }

    /** Kinds of fish caught and kinds that exist (switched-off fish don't count). */
    public static int[] progress(ServerPlayer player) {
        int caught = 0, total = 0;
        for (JournalFish fish : JournalFish.all()) {
            if (!registered(fish) || !active(fish, player.level().getServer())) continue;
            total++;
            if (player.getStats().getValue(caught(fish)) > 0) caught++;
        }
        return new int[]{caught, total};
    }

    /** Every fish caught: rods get +1 Luck of the Sea. */
    public static boolean complete(ServerPlayer player) {
        int[] p = progress(player);
        return p[1] > 0 && p[0] >= p[1];
    }

    private static void awardMilestones(ServerPlayer player) {
        int[] p = progress(player);
        if (p[1] == 0) return;
        for (int i = 0; i < MILESTONES.length; i++) {
            if (p[0] * 100 >= MILESTONES[i] * p[1]) award(player, "journal/" + MILESTONE_ADVANCEMENTS[i]);
        }
    }

    /** Grants one of this mod's advancements whose only criterion is the impossible "caught". */
    public static void award(ServerPlayer player, String path) {
        var server = ((net.minecraft.server.level.ServerLevel) player.level()).getServer();
        //? if >=1.21 {
        var advancement = server.getAdvancements().get(id(path));
        //? } else {
        /*var advancement = server.getAdvancements().getAdvancement(id(path));
        *///? }
        if (advancement != null) {
            player.getAdvancements().award(advancement, "caught");
        }
    }
}
