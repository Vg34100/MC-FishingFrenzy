package net.vg.fishingfrenzy.playtest;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.vg.fishingfrenzy.item.fish.FishManager;
import net.vg.fishingfrenzy.item.fish.FishRegistry;
import net.vg.fishingfrenzy.journal.FishJournal;
import net.vg.playtest.Playtest;

/**
 * Real-play checks (test only). These hooks only set up state and read it; the scenario casts, reels,
 * buckets, eats and mounts with real right clicks.
 */
public final class RealHooks {
    private RealHooks() {}

    private static <T> T onServer(Minecraft mc, java.util.function.Function<ServerPlayer, T> read) throws Exception {
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        return server.submit(() -> read.apply(server.getPlayerList().getPlayer(id))).get();
    }

    /** waitfor ... #biting : a fish is on the player's line right now (reel in now). */
    public static boolean biting(Minecraft mc, String args) throws Exception {
        return onServer(mc, player -> {
            var hook = player.fishing;
            if (hook == null) return false;
            try {
                var f = net.minecraft.world.entity.projectile.FishingHook.class.getDeclaredField("nibble");
                f.setAccessible(true);
                return f.getInt(hook) > 0;
            } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
        });
    }

    /** expect ...#casting yes|no : the player has a hook out. */
    public static boolean casting(Minecraft mc, String args) throws Exception {
        boolean out = onServer(mc, player -> player.fishing != null);
        Playtest.note("hook out: " + out);
        return out == args.trim().equals("yes");
    }

    /** expect ...#caught : the inventory holds something besides the rod (a catch came in). */
    public static boolean caught(Minecraft mc, String args) throws Exception {
        List<String> items = onServer(mc, player -> {
            List<String> out = new ArrayList<>();
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack s = player.getInventory().getItem(i);
                String id = String.valueOf(BuiltInRegistries.ITEM.getKey(s.getItem()));
                if (!s.isEmpty() && !id.endsWith("fishing_rod")) out.add(id + " x" + s.getCount());
            }
            return out;
        });
        Playtest.note("caught: " + items);
        return !items.isEmpty();
    }

    /** expect ...#hand ITEM : what the main hand holds (minecraft:bucket, fishingfrenzy:lava_eel_bucket ...). */
    public static boolean hand(Minecraft mc, String args) throws Exception {
        String held = onServer(mc, player -> String.valueOf(BuiltInRegistries.ITEM.getKey(player.getMainHandItem().getItem())));
        Playtest.note("hand: " + held);
        return held.equals(args.trim());
    }

    /** server ...#hungry N : sets the food level (setup before a real eat). */
    public static void hungry(ServerPlayer player, String args) {
        player.getFoodData().setFoodLevel(Integer.parseInt(args.trim()));
    }

    /** expect ...#food MIN : the food level is at least MIN. */
    public static boolean food(Minecraft mc, String args) throws Exception {
        int food = onServer(mc, player -> player.getFoodData().getFoodLevel());
        Playtest.note("food level " + food);
        return food >= Integer.parseInt(args.trim());
    }

    /** expect ...#effect ID : the player has that effect (minecraft:fire_resistance). */
    public static boolean effect(Minecraft mc, String args) throws Exception {
        String want = args.trim();
        List<String> active = onServer(mc, player -> {
            List<String> out = new ArrayList<>();
            for (var e : player.getActiveEffects()) out.add(e.getDescriptionId()); /* effect.minecraft.fire_resistance */
            return out;
        });
        Playtest.note("effects " + active);
        String key = "effect." + want.replace(':', '.');
        return active.contains(key);
    }

    /** server ...#record FISH : the journal records five catches of FISH (setup, so the plaque has a size to show). */
    public static void record(ServerPlayer player, String args) {
        for (FishRegistry f : FishManager.FISH_REGISTRIES) {
            if (!f.getFishName().equals(args.trim())) continue;
            for (int i = 0; i < 5; i++) FishJournal.record(player, List.of(new ItemStack(f.getFishRegistry().get())));
            return;
        }
        throw new IllegalArgumentException("no fish " + args);
    }

    /** aim @...#nearest TYPE R : the middle of the nearest entity of that type within R blocks (client view). */
    public static double[] nearest(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        double r = Double.parseDouble(a[1]);
        var box = new AABB(mc.player.getX() - r, mc.player.getY() - r, mc.player.getZ() - r, mc.player.getX() + r, mc.player.getY() + r, mc.player.getZ() + r);
        Entity best = null;
        for (Entity e : mc.level.getEntitiesOfClass(Entity.class, box, e -> String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType())).equals(a[0])))
            if (best == null || e.distanceToSqr(mc.player) < best.distanceToSqr(mc.player)) best = e;
        if (best == null) return null;
        var c = best.getBoundingBox().getCenter();
        return new double[]{c.x, c.y, c.z};
    }
}
