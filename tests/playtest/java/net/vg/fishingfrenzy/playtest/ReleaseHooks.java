package net.vg.fishingfrenzy.playtest;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.vg.fishingfrenzy.entity.mob.CustomBreedableSchoolingFishEntity;
import net.vg.fishingfrenzy.item.fish.FishManager;
import net.vg.fishingfrenzy.item.fish.FishRegistry;
import net.vg.fishingfrenzy.journal.FishJournal;
import net.vg.playtest.Playtest;

/**
 * Release check (test only): server hooks record what really happened, client expects fail the run.
 * Every fish must be reeled in with a real hook and spawn through vanilla's natural spawner.
 */
public final class ReleaseHooks {
    private ReleaseHooks() {}

    private static final Set<String> CAUGHT = ConcurrentHashMap.newKeySet();
    private static final Set<String> SPAWNED = ConcurrentHashMap.newKeySet();
    private static final Map<String, Boolean> RESULTS = new ConcurrentHashMap<>();
    private static final Map<String, Set<String>> BATCHES = new ConcurrentHashMap<>();

    private static String id(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    private static Item item(String id) {
        for (Item i : BuiltInRegistries.ITEM) if (id(i).equals(id)) return i;
        throw new IllegalArgumentException(id);
    }

    private static void result(String key, boolean ok, String detail) {
        RESULTS.put(key, ok);
        Playtest.note("CHECK " + key + " " + (ok ? "ok" : "FAILED") + " " + detail);
    }

    /** server ...#gather LABEL X Y Z R : catches near the spot and in the inventory go into the tally, then are removed. */
    public static void gather(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        double x = Double.parseDouble(a[1]), y = Double.parseDouble(a[2]), z = Double.parseDouble(a[3]), r = Double.parseDouble(a[4]);
        Set<String> got = new TreeSet<>();
        for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, new AABB(x - r, y - r, z - r, x + r, y + r, z + r))) {
            got.add(id(e.getItem().getItem()));
            e.discard();
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.isEmpty() || s == player.getMainHandItem()) continue;
            got.add(id(s.getItem()));
            player.getInventory().setItem(i, ItemStack.EMPTY);
        }
        level.getEntitiesOfClass(ExperienceOrb.class, player.getBoundingBox().inflate(r)).forEach(Entity::discard);
        CAUGHT.addAll(got);
        BATCHES.put(a[0], got);
        Playtest.note("GATHER " + a[0] + " " + got.stream().filter(s -> s.startsWith("fishingfrenzy:")).toList());
    }

    /** server ...#spawn LABEL X1 Y1 Z1 X2 Y2 Z2 N : vanilla natural spawn routine N times in the box; mod fish go into the tally. */
    public static void spawn(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        int x1 = Integer.parseInt(a[1]), y1 = Integer.parseInt(a[2]), z1 = Integer.parseInt(a[3]);
        int x2 = Integer.parseInt(a[4]), y2 = Integer.parseInt(a[5]), z2 = Integer.parseInt(a[6]);
        int n = Integer.parseInt(a[7]);
        // optional WANT: rare (legendary) fish get up to 10 rounds before the check gives up
        String want = a.length > 8 ? a[8] : null;
        Set<EntityType<?>> ours = new HashSet<>();
        FishManager.FISH_REGISTRIES.forEach(f -> ours.add(f.getFishEntityTypeDirectly()));
        Set<String> got = new TreeSet<>();
        AABB box = new AABB(x1 - 8, y1 - 8, z1 - 8, x2 + 8, y2 + 8, z2 + 8);
        int rounds = 0;
        do {
            rounds++;
            for (int i = 0; i < n; i++) {
                BlockPos pos = new BlockPos(x1 + level.getRandom().nextInt(x2 - x1 + 1), y1 + level.getRandom().nextInt(y2 - y1 + 1), z1 + level.getRandom().nextInt(z2 - z1 + 1));
                net.minecraft.world.level.NaturalSpawner.spawnCategoryForPosition(MobCategory.WATER_AMBIENT, level, pos);
            }
            for (Entity e : level.getEntitiesOfClass(Entity.class, box, e -> !(e instanceof net.minecraft.world.entity.player.Player) && !(e instanceof ItemEntity))) {
                if (ours.contains(e.getType())) got.add(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath());
                e.discard();
            }
        } while (want != null && !got.contains(want) && rounds < 10);
        SPAWNED.addAll(got);
        Playtest.note("SPAWN " + a[0] + " " + got + (want != null ? " rounds=" + rounds : ""));
    }

    /** server ...#verdict : decides the catch, spawn and journal checks from everything gathered so far. */
    public static void verdict(ServerPlayer player, String args) {
        List<String> notCaught = new ArrayList<>(), notSpawned = new ArrayList<>(), notLogged = new ArrayList<>();
        for (FishRegistry fish : FishManager.FISH_REGISTRIES) {
            String name = fish.getFishName();
            if (!CAUGHT.contains(id(fish.getFishRegistry().get()))) notCaught.add(name);
            if (!SPAWNED.contains(name)) notSpawned.add(name);
            if (CAUGHT.contains(id(fish.getFishRegistry().get()))
                    && (!FishJournal.registered(fish) || player.getStats().getValue(FishJournal.caught(fish)) <= 0)) notLogged.add(name);
        }
        int total = FishManager.FISH_REGISTRIES.size();
        result("catch", notCaught.isEmpty(), (total - notCaught.size()) + "/" + total + " fish reeled in, missing " + notCaught);
        result("spawn", notSpawned.isEmpty(), (total - notSpawned.size()) + "/" + total + " fish spawned naturally, missing " + notSpawned);
        result("journal", notLogged.isEmpty(), "caught fish missing from journal stats " + notLogged);
    }

    /** server ...#batch KEY LABEL HAS|LACKS ITEM : whether a gathered batch held an item. */
    public static void batch(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        Set<String> got = BATCHES.getOrDefault(a[1], Set.of());
        if (a[2].equals("NOFISH")) {
            List<String> fish = new ArrayList<>();
            for (FishRegistry f : FishManager.FISH_REGISTRIES) if (got.contains(id(f.getFishRegistry().get()))) fish.add(f.getFishName());
            result(a[0], fish.isEmpty(), a[1] + " mod fish caught " + fish);
            return;
        }
        if (a[2].equals("ANYFISH")) {
            List<String> fish = new ArrayList<>();
            for (FishRegistry f : FishManager.FISH_REGISTRIES) if (got.contains(id(f.getFishRegistry().get()))) fish.add(f.getFishName());
            result(a[0], !fish.isEmpty(), a[1] + " mod fish caught " + fish);
            return;
        }
        if (a[2].equals("ANY")) { result(a[0], !got.isEmpty(), a[1] + " caught " + got); return; }
        boolean has = got.contains(a[3]);
        result(a[0], a[2].equals("HAS") == has, a[1] + (has ? " has " : " lacks ") + a[3]);
    }

    /** "ResourceKey[minecraft:recipe / ns:path]" (26.x) or "ns:path" -> "ns:path". */
    private static String clean(String id) {
        int slash = id.indexOf(" / ");
        return slash < 0 ? id : id.substring(slash + 3, id.length() - 1);
    }

    /** server ...#recipes ID... : every recipe id is loaded. */
    public static void recipes(ServerPlayer player, String args) {
        Set<String> ids = new HashSet<>();
        //#if >=1.21
        for (var h : ((ServerLevel) player.level()).getServer().getRecipeManager().getRecipes()) ids.add(clean(h.id().toString()));
        //#else
        //for (var h : ((ServerLevel) player.level()).getServer().getRecipeManager().getRecipes()) ids.add(clean(h.getId().toString()));
        //#endif
        List<String> missing = new ArrayList<>();
        for (String want : args.trim().split("\\s+")) {
            String full = want.contains(":") ? want : "fishingfrenzy:" + want;
            boolean found = false;
            for (String id : ids) if (id.equals(full) || id.endsWith(full.substring(full.indexOf(':')))) { found = true; break; }
            if (!found) missing.add(want);
        }
        // every fish crafts into its bait
        for (FishRegistry fish : FishManager.FISH_REGISTRIES) {
            if (fish.getTargetBaitRegistry() == null) continue;
            String bait = BuiltInRegistries.ITEM.getKey(fish.getTargetBaitRegistry().get()).getPath();
            boolean found = false;
            for (String id : ids) if (id.endsWith(":" + bait)) { found = true; break; }
            if (!found) missing.add(bait);
        }
        result("recipes", missing.isEmpty(), ids.size() + " recipes loaded, missing " + missing);
    }

    /** server ...#eat KEY ITEM : eating ITEM from empty fills hunger; KEY ending in _fx also needs an effect. */
    public static void eat(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        int food = 0, effects = 0;
        // effects are chance based (fire resistance from lava eel is 50%), so eat up to 12
        for (int i = 0; i < 12 && effects == 0; i++) {
            player.removeAllEffects();
            player.getFoodData().setFoodLevel(0);
            new ItemStack(item(a[1])).finishUsingItem(level, player); // playtest-allow: not used by the release check any more (real eating replaced it)
            food = player.getFoodData().getFoodLevel();
            effects = player.getActiveEffects().size();
            if (!a[0].endsWith("_fx")) break;
        }
        player.removeAllEffects();
        boolean ok = food > 0 && (!a[0].endsWith("_fx") || effects > 0);
        result(a[0], ok, a[1] + " food=" + food + " effects=" + effects);
    }

    /** server ...#bucket KEY BUCKET WANT X Y Z R : using BUCKET on the nearest mod fish gives WANT. */
    public static void bucket(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        double x = Double.parseDouble(a[3]), y = Double.parseDouble(a[4]), z = Double.parseDouble(a[5]), r = Double.parseDouble(a[6]);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item(a[1])));
        String kind = a[2].substring(a[2].indexOf(':') + 1).replace("_bucket", "");
        var list = level.getEntitiesOfClass(CustomBreedableSchoolingFishEntity.class, new AABB(x - r, y - r, z - r, x + r, y + r, z + r),
                e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().equals(kind));
        if (list.isEmpty()) { result(a[0], false, "no " + kind + " to bucket"); return; }
        list.get(0).mobInteract(player, InteractionHand.MAIN_HAND); // playtest-allow: not used by the release check any more (real buckets replaced it)
        String hand = id(player.getMainHandItem().getItem());
        result(a[0], hand.equals(a[2]), "hand=" + hand);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    }

    /** server ...#alive KEY X Y Z R MIN : at least MIN mod fish alive in range. */
    public static void alive(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        double x = Double.parseDouble(a[1]), y = Double.parseDouble(a[2]), z = Double.parseDouble(a[3]), r = Double.parseDouble(a[4]);
        var list = level.getEntitiesOfClass(CustomBreedableSchoolingFishEntity.class, new AABB(x - r, y - r, z - r, x + r, y + r, z + r), e -> e.isAlive());
        result(a[0], list.size() >= Integer.parseInt(a[5]), list.size() + " alive");
    }

    /** server ...#enchantable KEY ROD... : every rod takes fishing enchantments at the enchanting table. */
    public static void enchantable(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        List<String> bad = new ArrayList<>();
        for (int i = 1; i < a.length; i++) {
            ItemStack rod = new ItemStack(item(a[i]));
            //#if >=1.21
            boolean table = rod.is(net.minecraft.tags.ItemTags.FISHING_ENCHANTABLE) && rod.isEnchantable();
            //#else
            //boolean table = net.minecraft.world.item.enchantment.EnchantmentCategory.FISHING_ROD.canEnchant(rod.getItem()) && rod.getItem().getEnchantmentValue() > 0;
            //#endif
            if (!table) bad.add(a[i]);
        }
        result(a[0], bad.isEmpty(), "not enchantable " + bad);
    }

    /** server ...#milestones : recording every fish fills the journal and grants all four milestone advancements. */
    public static void milestones(ServerPlayer player, String args) {
        List<ItemStack> stacks = new ArrayList<>();
        for (FishRegistry f : FishManager.FISH_REGISTRIES) stacks.add(new ItemStack(f.getFishRegistry().get()));
        FishJournal.record(player, stacks);
        int[] p = FishJournal.progress(player);
        var server = ((ServerLevel) player.level()).getServer();
        List<String> missing = new ArrayList<>();
        for (String m : new String[]{"quarter", "half", "three_quarters", "complete"}) {
            //#if >=1.21
            var adv = server.getAdvancements().get(FishJournal.id("journal/" + m));
            //#else
            //var adv = server.getAdvancements().getAdvancement(FishJournal.id("journal/" + m));
            //#endif
            if (adv == null || !player.getAdvancements().getOrStartProgress(adv).isDone()) missing.add(m);
        }
        result("milestones", p[0] == p[1] && FishJournal.complete(player) && missing.isEmpty(), p[0] + "/" + p[1] + " missing milestones " + missing);
    }

    /** expect ...#ok KEY : the recorded check passed. */
    public static boolean ok(Minecraft mc, String args) {
        return Boolean.TRUE.equals(RESULTS.get(args.trim()));
    }
}
