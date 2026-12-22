package net.vg.fishingfrenzy.playtest;

import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.vg.fishingfrenzy.entity.DeluxeFishingHook;
import net.vg.fishingfrenzy.mixin.FishingHookAccessor;
import net.vg.fishingfrenzy.registry.ModItems;
import net.vg.playtest.Playtest;

/** Real fishing in lava and the void: drop a hook, let vanilla's timers make the bite, reel in (test only). */
public final class RodHooks {
    private RodHooks() {}
    private static double hx, hy, hz;
    private static int bites;

    private static ItemStack rod(String name) {
        return new ItemStack(switch (name) {
            case "nether" -> ModItems.NETHER_FISHING_ROD.get();
            case "end" -> ModItems.END_FISHING_ROD.get();
            default -> ModItems.DELUXE_FISHING_ROD.get();
        });
    }

    private static void drop(ServerPlayer player) {
        ServerLevel level = (ServerLevel) player.level();
        // Lure 400 ticks, so a bite comes within a few seconds instead of up to 30.
        FishingHook hook = new DeluxeFishingHook(player, level, 0, 400, ItemStack.EMPTY);
        hook.setPos(hx, hy, hz);
        hook.setDeltaMovement(0, 0, 0);
        level.addFreshEntity(hook);
    }

    /** server ...#cast ROD X Y Z : rod in hand, empty inventory otherwise, hook dropped at X Y Z. */
    public static void cast(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, rod(a[0]));
        hx = Double.parseDouble(a[1]); hy = Double.parseDouble(a[2]); hz = Double.parseDouble(a[3]);
        bites = 0;
        drop(player);
    }

    /** server ...#poll : reels in if a fish is biting, then casts again. */
    public static void poll(ServerPlayer player, String args) {
        FishingHook hook = player.fishing;
        if (hook == null) { Playtest.note("POLL no hook"); drop(player); return; }
        if (((FishingHookAccessor) hook).getNibble() > 0) {
            bites++;
            hook.retrieve(player.getMainHandItem()); // playtest-allow: odds: End/void catch batch; real casts and reels are in the release real-play section
            drop(player);
        }
    }

    /** server ...#report LABEL : hook height and what the player has caught. */
    public static void report(ServerPlayer player, String args) {
        Map<String, Integer> counts = new TreeMap<>();
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (!s.isEmpty() && !s.is(player.getMainHandItem().getItem())) {
                counts.merge(BuiltInRegistries.ITEM.getKey(s.getItem()).getPath(), s.getCount(), Integer::sum);
            }
        }
        FishingHook hook = player.fishing;
        Playtest.note("ROD " + args.trim() + " bites=" + bites + " hookY=" + (hook == null ? "none" : String.format("%.2f", hook.getY())) + " caught=" + counts);
    }
}
