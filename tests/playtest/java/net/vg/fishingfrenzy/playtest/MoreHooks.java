package net.vg.fishingfrenzy.playtest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.ComparatorBlockEntity;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.vg.fishingfrenzy.entity.HookedCatch;
import net.vg.fishingfrenzy.feel.BiteFeel;
import net.vg.fishingfrenzy.item.fish.FishCatchFilter;
import net.vg.fishingfrenzy.item.fish.FishManager;
import net.vg.fishingfrenzy.item.fish.FishRegistry;
import net.vg.fishingfrenzy.item.fish.FishRules;
import net.vg.playtest.Playtest;

/**
 * Checks for tags, villager trades, plaque comparators, the added fishing loot and bite feel
 * (test only). The scenario does the casting, reeling, trading, taming and mounting with real input;
 * these only set up a starting state or read what happened.
 */
public final class MoreHooks {
    private MoreHooks() {}

    private static <T> T onServer(Minecraft mc, java.util.function.Function<ServerPlayer, T> read) throws Exception {
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        return server.submit(() -> read.apply(server.getPlayerList().getPlayer(id))).get();
    }

    private static List<Item> rawModFish() {
        List<Item> out = new ArrayList<>();
        for (FishRegistry f : FishManager.FISH_REGISTRIES) {
            if (!f.getFishName().equals("cobblestone_fish")) out.add(f.getFishRegistry().get());
        }
        return out;
    }

    private static net.minecraft.tags.TagKey<Item> itemTag(String path) {
        //#if >=26.1
        return net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.Identifier.withDefaultNamespace(path));
        //#elif >=1.21
        //return net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.withDefaultNamespace(path));
        //#else
        //return net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, new net.minecraft.resources.ResourceLocation("minecraft", path));
        //#endif
    }

    /** expect ...#tags : every raw mod fish is in #minecraft:fishes, #minecraft:cat_food and #minecraft:ocelot_food. */
    public static boolean tags(Minecraft mc, String args) throws Exception {
        return onServer(mc, player -> {
            int fishes = 0, cat = 0, ocelot = 0;
            List<Item> fish = rawModFish();
            for (Item item : fish) {
                ItemStack s = new ItemStack(item);
                if (s.is(ItemTags.FISHES)) fishes++;
                if (s.is(itemTag("cat_food"))) cat++;
                if (s.is(itemTag("ocelot_food"))) ocelot++;
            }
            Playtest.note("TAGS of " + fish.size() + " raw fish: fishes=" + fishes + " cat_food=" + cat + " ocelot_food=" + ocelot);
            return fishes == fish.size() && cat == fish.size() && ocelot == fish.size();
        });
    }

    /**
     * expect ...#odds X Y Z N : rolls vanilla's fishing table through the catch filter N times at a
     * spot and compares how often a Fishing Frenzy fish replaces a vanilla fish with total/(100+total).
     * Also fails if a fish slot marker ever reaches the catch.
     */
    public static boolean odds(Minecraft mc, String args) throws Exception {
        String[] a = args.trim().split("\\s+");
        return onServer(mc, player -> {
            ServerLevel level = (ServerLevel) player.level();
            Vec3 pos = new Vec3(Double.parseDouble(a[0]), Double.parseDouble(a[1]), Double.parseDouble(a[2]));
            int n = Integer.parseInt(a[3]);
            //#if >=1.21
            LootTable table = level.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.FISHING);
            LootTable fishTable = level.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.FISHING_FISH);
            //#else
            //LootTable table = level.getServer().getLootData().getLootTable(BuiltInLootTables.FISHING);
            //LootTable fishTable = level.getServer().getLootData().getLootTable(BuiltInLootTables.FISHING_FISH);
            //#endif
            LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, pos)
                    .withParameter(LootContextParams.TOOL, new ItemStack(Items.FISHING_ROD)).withLuck(0).create(LootContextParamSets.FISHING);
            List<String> raw = new ArrayList<>();
            for (ItemStack s : fishTable.getRandomItems(params)) raw.add(BuiltInRegistries.ITEM.getKey(s.getItem()) + (FishCatchFilter.isSlot(s) ? "(slot marker)" : ""));
            Playtest.note("ODDS one raw roll of vanilla's fish table: " + raw);
            int total = 0;
            BlockPos block = BlockPos.containing(pos);
            for (FishRegistry f : FishManager.FISH_REGISTRIES) {
                if (f.isLavaFish()) continue;
                FishRules rules = FishRules.of(f, level);
                if (rules.bitesAt(f, level, block, pos.y)) total += Math.max(0, Mth.floor(rules.catchWeight));
            }
            int mod = 0, vanilla = 0, other = 0, leaked = 0, treasure = 0;
            java.util.Set<String> treasures = java.util.Set.of("minecraft:bow", "minecraft:enchanted_book", "minecraft:fishing_rod",
                    "minecraft:name_tag", "minecraft:nautilus_shell", "minecraft:saddle");
            Map<String, Integer> counts = new TreeMap<>();
            for (int i = 0; i < n; i++) {
                List<ItemStack> out = FishCatchFilter.filter(table.getRandomItems(params), () -> table.getRandomItems(params), level.getRandom(),
                        new FishCatchFilter.Spot(level, pos, 0));
                for (ItemStack s : out) {
                    if (FishCatchFilter.isSlot(s)) leaked++;
                    String id = BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
                    counts.merge(id.replace("fishingfrenzy:", "ff:").replace("minecraft:", "mc:"), 1, Integer::sum);
                    if (id.startsWith("fishingfrenzy:")) mod++;
                    else if (s.is(ItemTags.FISHES)) vanilla++;
                    else other++;
                    if (treasures.contains(id)) treasure++;
                }
            }
            double measured = 100.0 * mod / Math.max(1, mod + vanilla);
            double expected = 100.0 * total / (100.0 + total);
            Playtest.note(String.format("ODDS %d rolls: mod fish %d, vanilla fish %d, other %d, markers leaked %d; mod share of fish %.1f%% (expected %.1f%%, weights here total %d)",
                    n, mod, vanilla, other, leaked, measured, expected, total));
            Playtest.note("ODDS catches " + counts);
            Playtest.note(String.format("ODDS of %d rolls: Fishing Frenzy fish %d, vanilla fish %d, treasure %d, junk %d", n, mod, vanilla, treasure, other - treasure));
            return leaked == 0 && Math.abs(measured - expected) < 4.0;
        });
    }

    /** expect ...#fishCaught MIN : vanilla's "Fish Caught" statistic is at least MIN. */
    public static boolean fishCaught(Minecraft mc, String args) throws Exception {
        int caught = onServer(mc, player -> player.getStats().getValue(Stats.CUSTOM.get(Stats.FISH_CAUGHT)));
        Playtest.note("vanilla Fish Caught stat: " + caught);
        return caught >= Integer.parseInt(args.trim());
    }

    /** expect ...#onLine MINRARITY : the fish on the player's line right now (rolled at the bite) is at least that rare. */
    public static boolean onLine(Minecraft mc, String args) throws Exception {
        int rarity = onServer(mc, player -> {
            if (player.fishing == null) return -2;
            List<ItemStack> line = ((HookedCatch) player.fishing).fishingfrenzy$onLine();
            Playtest.note("on the line: " + (line == null ? "nothing" : line.stream().map(s -> BuiltInRegistries.ITEM.getKey(s.getItem()).toString()).toList()));
            return BiteFeel.rarity(line);
        });
        return rarity >= Integer.parseInt(args.trim());
    }

    /** server ...#logLine : logs what is on the player's line (no check: a treasure can bite instead of the fish). */
    public static void logLine(ServerPlayer player, String args) {
        List<ItemStack> line = player.fishing == null ? null : ((HookedCatch) player.fishing).fishingfrenzy$onLine();
        Playtest.note("on the line: " + (line == null ? "nothing" : line.stream().map(s -> BuiltInRegistries.ITEM.getKey(s.getItem()).toString()).toList())
                + " rarity " + BiteFeel.rarity(line));
    }

    /**
     * server ...#pack FISH WEIGHT [FISH WEIGHT...] : a world data pack (then /reload) that makes these
     * fish bite in any weather with these catch weights.
     */
    public static void pack(ServerPlayer player, String args) throws IOException { // playtest-allow: setup: a test data pack picks which fish bite
        Path root = player.level().getServer().getWorldPath(LevelResource.DATAPACK_DIR).resolve("ff_feel_test");
        if (Files.exists(root)) {
            try (var files = Files.walk(root)) {
                for (Path p : files.sorted(java.util.Comparator.reverseOrder()).toList()) Files.delete(p);
            }
        }
        //#if >=26.1
        int format = SharedConstants.getCurrentVersion().packVersion(PackType.SERVER_DATA).major();
        write(root, "pack.mcmeta", "{\"pack\":{\"description\":\"ff feel test\",\"min_format\":" + format + ",\"max_format\":" + format + "}}");
        //#else
        //int format = SharedConstants.getCurrentVersion().getPackVersion(PackType.SERVER_DATA);
        //write(root, "pack.mcmeta", "{\"pack\":{\"description\":\"ff feel test\",\"pack_format\":" + format + "}}");
        //#endif
        String[] a = args.trim().split("\\s+");
        for (int i = 0; i + 1 < a.length; i += 2) {
            write(root, "data/fishingfrenzy/fish_rules/" + a[i] + ".json",
                    "{\"weather\": \"any\", \"time\": {\"min\": 0, \"max\": 24000}, \"height\": \"any\", \"catch_weight\": " + a[i + 1] + "}");
        }
        Playtest.note("PACK " + args.trim());
    }

    private static void write(Path root, String path, String json) throws IOException {
        Path file = root.resolve(path);
        Files.createDirectories(file.getParent());
        Files.writeString(file, json);
    }

    /** expect ...#comparator X Y Z SIGNAL : the comparator there outputs exactly SIGNAL. */
    public static boolean comparator(Minecraft mc, String args) throws Exception {
        String[] a = args.trim().split("\\s+");
        int signal = onServer(mc, player -> player.level().getBlockEntity(new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2])))
                instanceof ComparatorBlockEntity c ? c.getOutputSignal() : -1);
        Playtest.note("comparator " + a[0] + " " + a[1] + " " + a[2] + " outputs " + signal);
        return signal == Integer.parseInt(a[3]);
    }

    /**
     * server ...#fisherman X Y Z LEVEL ITEM : summons fishermen of that level at X Y Z until one's
     * random offers include ITEM (as cost or result), and keeps that one standing still.
     */
    public static void fisherman(ServerPlayer player, String args) { // playtest-allow: setup: a fisherman whose random offers include the trade under test
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        String summon = "summon minecraft:villager " + a[0] + " " + a[1] + " " + a[2]
                + " {NoAI:1b,PersistenceRequired:1b,Rotation:[180f,0f],VillagerData:{profession:\"minecraft:fisherman\",level:" + a[3] + ",type:\"minecraft:plains\"},Tags:[\"ff_trade\"]}";
        var source = level.getServer().createCommandSourceStack().withSuppressedOutput();
        AABB box = new AABB(Double.parseDouble(a[0]) - 1, Double.parseDouble(a[1]) - 1, Double.parseDouble(a[2]) - 1,
                Double.parseDouble(a[0]) + 1, Double.parseDouble(a[1]) + 2, Double.parseDouble(a[2]) + 1);
        for (int tries = 0; tries < 80; tries++) {
            level.getServer().getCommands().performPrefixedCommand(source, summon);
            //#if >=26.1
            for (var v : level.getEntitiesOfClass(net.minecraft.world.entity.npc.villager.Villager.class, box, e -> e.entityTags().contains("ff_trade"))) {
            //#else
            //for (var v : level.getEntitiesOfClass(net.minecraft.world.entity.npc.Villager.class, box, e -> e.getTags().contains("ff_trade"))) {
            //#endif
                List<String> offers = new ArrayList<>();
                boolean has = false;
                for (var offer : v.getOffers()) {
                    String cost = BuiltInRegistries.ITEM.getKey(offer.getCostA().getItem()).toString();
                    String result = BuiltInRegistries.ITEM.getKey(offer.getResult().getItem()).toString();
                    offers.add(offer.getCostA().getCount() + " " + cost + " -> " + offer.getResult().getCount() + " " + result);
                    has |= cost.equals(a[4]) || result.equals(a[4]);
                }
                if (has) {
                    v.removeTag("ff_trade");
                    Playtest.note("FISHERMAN level " + a[3] + " after " + (tries + 1) + " tries offers " + offers);
                    return;
                }
                v.discard();
            }
        }
        Playtest.note("FISHERMAN none of 80 offered " + a[4]);
    }

    /** POS hook ...#offer ITEM : the middle of the open trade screen's offer button that buys or sells ITEM. */
    public static int[] offer(Minecraft mc, String args) throws ReflectiveOperationException {
        Object screen = Playtest.screen(mc);
        if (!(screen instanceof net.minecraft.client.gui.screens.inventory.MerchantScreen merchant)) return null;
        var offers = merchant.getMenu().getOffers();
        var buttonsField = net.minecraft.client.gui.screens.inventory.MerchantScreen.class.getDeclaredField("tradeOfferButtons");
        buttonsField.setAccessible(true);
        var scrollField = net.minecraft.client.gui.screens.inventory.MerchantScreen.class.getDeclaredField("scrollOff");
        scrollField.setAccessible(true);
        Object[] buttons = (Object[]) buttonsField.get(merchant);
        int scroll = scrollField.getInt(merchant);
        for (int i = 0; i < offers.size(); i++) {
            var o = offers.get(i);
            String cost = BuiltInRegistries.ITEM.getKey(o.getCostA().getItem()).toString();
            String result = BuiltInRegistries.ITEM.getKey(o.getResult().getItem()).toString();
            if (!cost.equals(args.trim()) && !result.equals(args.trim())) continue;
            int b = i - scroll;
            if (b < 0 || b >= buttons.length) return null;
            var w = (net.minecraft.client.gui.components.AbstractWidget) buttons[b];
            Playtest.note("offer " + i + ": " + o.getCostA().getCount() + " " + cost + " -> " + o.getResult().getCount() + " " + result);
            return new int[]{w.getX() + w.getWidth() / 2, w.getY() + w.getHeight() / 2};
        }
        return null;
    }

    /** expect ...#cats TAMED BABIES : at least that many tamed cats and baby cats within 16 blocks. */
    public static boolean cats(Minecraft mc, String args) throws Exception {
        String[] a = args.trim().split("\\s+");
        int[] n = onServer(mc, player -> {
            int tamed = 0, babies = 0;
            for (Entity e : player.level().getEntities(player, player.getBoundingBox().inflate(16),
                    e -> String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType())).equals("minecraft:cat"))) {
                if (e instanceof TamableAnimal t && t.isTame()) tamed++;
                if (e instanceof AgeableMob m && m.isBaby()) babies++;
            }
            return new int[]{tamed, babies};
        });
        Playtest.note("cats: tamed " + n[0] + ", babies " + n[1]);
        return n[0] >= Integer.parseInt(a[0]) && n[1] >= Integer.parseInt(a[1]);
    }

    /** expect ...#ocelots TRUSTING : at least that many ocelots within 16 blocks trust the player. */
    public static boolean ocelots(Minecraft mc, String args) throws Exception {
        int n = onServer(mc, player -> {
            int trusting = 0;
            for (Entity e : player.level().getEntities(player, player.getBoundingBox().inflate(16),
                    e -> String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType())).equals("minecraft:ocelot"))) {
                try {
                    var m = e.getClass().getDeclaredMethod("isTrusting");
                    m.setAccessible(true);
                    if ((boolean) m.invoke(e)) trusting++;
                } catch (ReflectiveOperationException ex) { throw new IllegalStateException(ex); }
            }
            return trusting;
        });
        Playtest.note("ocelots trusting: " + n);
        return n >= Integer.parseInt(args.trim());
    }

    /** aim @...#ocelot : the middle of the nearest ocelot (client view). */
    public static double[] ocelot(Minecraft mc, String args) {
        Entity best = null;
        for (Entity e : mc.level.getEntitiesOfClass(Entity.class, mc.player.getBoundingBox().inflate(12),
                e -> String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType())).equals("minecraft:ocelot"))) {
            if (best == null || e.distanceToSqr(mc.player) < best.distanceToSqr(mc.player)) best = e;
        }
        if (best == null) return null;
        var c = best.getBoundingBox().getCenter();
        return new double[]{c.x, c.y, c.z};
    }

    /** aim @...#cat wild|N : the middle of the nearest untamed cat (the sky if all are tame), or the Nth nearest cat (client view). */
    public static double[] cat(Minecraft mc, String args) throws Exception {
        boolean wild = args.trim().equals("wild");
        java.util.Set<java.util.UUID> tame = new java.util.HashSet<>(onServer(mc, player -> {
            List<java.util.UUID> out = new ArrayList<>();
            for (Entity e : player.level().getEntities(player, player.getBoundingBox().inflate(16), e -> e instanceof TamableAnimal t && t.isTame())) out.add(e.getUUID());
            return out;
        }));
        List<Entity> cats = new ArrayList<>(mc.level.getEntitiesOfClass(Entity.class, mc.player.getBoundingBox().inflate(12),
                e -> String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType())).equals("minecraft:cat")));
        cats.sort(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(mc.player)));
        Entity pick = null;
        if (wild) {
            for (Entity e : cats) if (!tame.contains(e.getUUID())) { pick = e; break; }
            if (pick == null) {
                /* every cat is tame: look at the sky so the remaining clicks hit nothing */
                return new double[]{mc.player.getX(), mc.player.getEyeY() + 20, mc.player.getZ() + 0.01};
            }
        } else {
            int n = Integer.parseInt(args.trim());
            if (n < cats.size()) pick = cats.get(n);
        }
        if (pick == null) return null;
        var c = pick.getBoundingBox().getCenter();
        return new double[]{c.x, c.y, c.z};
    }
}
