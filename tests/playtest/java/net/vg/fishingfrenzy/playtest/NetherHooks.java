package net.vg.fishingfrenzy.playtest;

import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.vg.fishingfrenzy.entity.mob.CustomBreedableSchoolingFishEntity;
import net.vg.playtest.Playtest;

/** Lava fish, lava buckets and food checks (test only). */
public final class NetherHooks {
    private NetherHooks() {}

    private static Item item(String id) {
        for (Item i : BuiltInRegistries.ITEM) {
            if (BuiltInRegistries.ITEM.getKey(i).toString().equals(id)) return i;
        }
        throw new IllegalArgumentException(id);
    }

    /** server ...#fish LABEL X Y Z R : every mod fish in range with position, health, and whether it is in lava. */
    public static void fish(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        double x = Double.parseDouble(a[1]), y = Double.parseDouble(a[2]), z = Double.parseDouble(a[3]), r = Double.parseDouble(a[4]);
        StringBuilder sb = new StringBuilder("FISH ").append(a[0]).append(':');
        for (Entity e : level.getEntitiesOfClass(CustomBreedableSchoolingFishEntity.class, new AABB(x - r, y - r, z - r, x + r, y + r, z + r), e -> true)) {
            CustomBreedableSchoolingFishEntity f = (CustomBreedableSchoolingFishEntity) e;
            sb.append(String.format(" %s@%.1f,%.1f,%.1f hp=%.0f/%.0f lava=%s fire=%s", BuiltInRegistries.ENTITY_TYPE.getKey(f.getType()).getPath(),
                    f.getX(), f.getY(), f.getZ(), f.getHealth(), f.getMaxHealth(), f.isInLava(), f.isOnFire()));
        }
        Playtest.note(sb.toString());
    }

    /** server ...#bucket ITEM X Y Z R : uses ITEM (a bucket) on the nearest mod fish and reports what the hand holds after. */
    public static void bucket(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        double x = Double.parseDouble(a[1]), y = Double.parseDouble(a[2]), z = Double.parseDouble(a[3]), r = Double.parseDouble(a[4]);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item(a[0])));
        var list = level.getEntitiesOfClass(CustomBreedableSchoolingFishEntity.class, new AABB(x - r, y - r, z - r, x + r, y + r, z + r), e -> true);
        if (list.isEmpty()) { Playtest.note("BUCKET " + a[0] + " no fish"); return; }
        CustomBreedableSchoolingFishEntity f = list.get(0);
        var result = f.mobInteract(player, InteractionHand.MAIN_HAND); // playtest-allow: not in a release check (nether.txt dev scenario); the release check buckets lava fish with real clicks
        Playtest.note("BUCKET " + a[0] + " on " + BuiltInRegistries.ENTITY_TYPE.getKey(f.getType()).getPath() + " -> " + result
                + " hand=" + BuiltInRegistries.ITEM.getKey(player.getMainHandItem().getItem()) + " fishRemoved=" + f.isRemoved());
    }

    /** server ...#eat ITEM N : eats ITEM N times from an empty stomach and reports hunger and effects. */
    public static void eat(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        int n = Integer.parseInt(a[1]);
        player.removeAllEffects();
        int food = 0;
        for (int i = 0; i < n; i++) {
            player.getFoodData().setFoodLevel(0);
            new ItemStack(item(a[0])).finishUsingItem(level, player); // playtest-allow: not in a release check (nether.txt dev scenario); the release check eats with real clicks
            food = player.getFoodData().getFoodLevel();
        }
        Map<String, Integer> effects = new TreeMap<>();
        for (MobEffectInstance e : player.getActiveEffects()) {
            effects.put(e.getDescriptionId(), e.getDuration());
        }
        Playtest.note("EAT " + a[0] + " x" + n + " food=" + food + " stack=" + new ItemStack(item(a[0])).getMaxStackSize() + " effects=" + effects);
        player.removeAllEffects();
    }

    /** server ...#recipes TEXT : how many loaded recipes have TEXT in their id. */
    public static void recipes(ServerPlayer player, String args) {
        String text = args.trim();
        int found = 0;
        StringBuilder ids = new StringBuilder();
        //#if >=1.21
        for (var h : ((ServerLevel) player.level()).getServer().getRecipeManager().getRecipes()) {
            String id = h.id().toString();
        //#else
        //for (var h : ((ServerLevel) player.level()).getServer().getRecipeManager().getRecipes()) {
        //    String id = h.getId().toString();
        //#endif
            if (id.contains(text)) { found++; ids.append(' ').append(id); }
        }
        Playtest.note("RECIPES " + text + " " + found + ids);
    }

    /** server ...#tagged TAG ITEM... : which items are in the item tag. */
    public static void tagged(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        String[] tag = a[0].split(":");
        //#if >=26.1
        var key = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.Identifier.fromNamespaceAndPath(tag[0], tag[1]));
        //#elif >=1.21
        //var key = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(tag[0], tag[1]));
        //#else
        //var key = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, new net.minecraft.resources.ResourceLocation(tag[0], tag[1]));
        //#endif
        StringBuilder sb = new StringBuilder("TAGGED " + a[0] + ":");
        for (int i = 1; i < a.length; i++) sb.append(' ').append(a[i]).append('=').append(new ItemStack(item(a[i])).is(key));
        Playtest.note(sb.toString());
    }

    /** server ...#probe120 X1 Y1 Z1 X2 Y2 Z2 N : each natural-spawn check for lava fish (1.20.1 only). */
    public static void probe120(ServerPlayer player, String args) {
        //#if <1.21
        //String[] a = args.trim().split("\\s+");
        //ServerLevel level = (ServerLevel) player.level();
        //int x1 = Integer.parseInt(a[0]), y1 = Integer.parseInt(a[1]), z1 = Integer.parseInt(a[2]);
        //int x2 = Integer.parseInt(a[3]), y2 = Integer.parseInt(a[4]), z2 = Integer.parseInt(a[5]);
        //Map<String, Integer> c = new TreeMap<>();
        //for (int i = 0; i < Integer.parseInt(a[6]); i++) {
        //    net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(x1 + level.random.nextInt(x2 - x1 + 1), y1 + level.random.nextInt(y2 - y1 + 1), z1 + level.random.nextInt(z2 - z1 + 1));
        //    var list = level.getChunkSource().getGenerator().getMobsAt(level.getBiome(pos), level.structureManager(), net.minecraft.world.entity.MobCategory.WATER_AMBIENT, pos);
        //    var pick = list.getRandom(level.random);
        //    if (pick.isEmpty()) { c.merge("nolist", 1, Integer::sum); continue; }
        //    var type = pick.get().type;
        //    String k = BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath();
        //    var placement = net.minecraft.world.entity.SpawnPlacements.getPlacementType(type);
        //    if (!net.minecraft.world.level.NaturalSpawner.isSpawnPositionOk(placement, level, pos, type)) { c.merge(k + ":pos(" + placement + ")", 1, Integer::sum); continue; }
        //    if (!net.minecraft.world.entity.SpawnPlacements.checkSpawnRules(type, level, net.minecraft.world.entity.MobSpawnType.NATURAL, pos, level.random)) { c.merge(k + ":rules", 1, Integer::sum); continue; }
        //    if (!level.noCollision(type.getAABB(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5))) { c.merge(k + ":collision", 1, Integer::sum); continue; }
        //    var mob = (net.minecraft.world.entity.Mob) type.create(level);
        //    mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
        //    if (!mob.checkSpawnRules(level, net.minecraft.world.entity.MobSpawnType.NATURAL)) { c.merge(k + ":mobrules", 1, Integer::sum); continue; }
        //    if (!mob.checkSpawnObstruction(level)) { c.merge(k + ":obstructed", 1, Integer::sum); continue; }
        //    c.merge(k + ":SPAWN", 1, Integer::sum);
        //}
        //Playtest.note("PROBE120 " + c);
        //#endif
    }

    private static Object field(Object o, String... names) {
        for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
            for (String n : names) {
                try { var f = c.getDeclaredField(n); f.setAccessible(true); return f.get(o); } catch (ReflectiveOperationException ignored) {}
            }
        }
        return "?";
    }

    /** server ...#enchants LABEL : the held rod's enchantments, whether the enchanting table accepts it, and the lure/luck a real cast gets. */
    public static void enchants(ServerPlayer player, String args) {
        ServerLevel level = (ServerLevel) player.level();
        ItemStack rod = player.getMainHandItem();
        //#if >=1.21
        String ench = rod.getEnchantments().toString();
        boolean table = rod.is(net.minecraft.tags.ItemTags.FISHING_ENCHANTABLE) && rod.isEnchantable();
        //#else
        //String ench = net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantments(rod).toString();
        //boolean table = net.minecraft.world.item.enchantment.EnchantmentCategory.FISHING_ROD.canEnchant(rod.getItem()) && rod.getItem().getEnchantmentValue() > 0;
        //#endif
        if (player.fishing != null) player.fishing.discard();
        rod.use(level, player, InteractionHand.MAIN_HAND);
        Object hook = player.fishing;
        String cast = hook == null ? "no hook" : "luck=" + field(hook, "luckBonus", "luck") + " lureTicks=" + field(hook, "lureSpeed", "fishingWaitReductionTicks");
        if (player.fishing != null) player.fishing.discard();
        Playtest.note("ENCH " + args.trim() + " " + BuiltInRegistries.ITEM.getKey(rod.getItem()).getPath() + " table=" + table + " " + cast + " " + ench);
    }
}
