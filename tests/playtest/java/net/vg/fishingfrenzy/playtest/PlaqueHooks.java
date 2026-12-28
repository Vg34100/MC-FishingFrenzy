package net.vg.fishingfrenzy.playtest;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.vg.fishingfrenzy.block.TrophyPlaqueBlock;
import net.vg.fishingfrenzy.block.TrophyPlaqueBlockEntity;
import net.vg.fishingfrenzy.item.fish.FishManager;
import net.vg.fishingfrenzy.item.fish.FishRegistry;
import net.vg.fishingfrenzy.journal.FishJournal;
import net.vg.playtest.Playtest;

/** Trophy plaque checks: mount and take down fish through the real block use path (test only). */
public final class PlaqueHooks {
    private PlaqueHooks() {}

    private static BlockPos pos(String[] a) {
        return new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
    }

    private static net.vg.fishingfrenzy.journal.JournalFish fish(String name) {
        var f = net.vg.fishingfrenzy.journal.JournalFish.byName(name);
        if (f == null) throw new IllegalArgumentException("no fish " + name);
        return f;
    }

    private static void use(ServerPlayer player, BlockPos pos, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        Direction face = player.level().getBlockState(pos).getValue(TrophyPlaqueBlock.FACING);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), face, pos, false);
        player.gameMode.useItemOn(player, player.level(), stack, InteractionHand.MAIN_HAND, hit); // playtest-allow: showcase scenarios only; the release check mounts plaques with real clicks
    }

    /** "x y z fish": catch the fish (so the journal has a biggest size), then use it on the plaque. */
    public static void mount(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        var fish = fish(a[3]);
        ItemStack stack = new ItemStack(fish.item());
        for (int i = 0; i < 5; i++) FishJournal.record(player, List.of(stack.copy()));
        use(player, pos(a), stack);
        Playtest.note("mounted " + a[3] + " biggest=" + player.getStats().getValue(FishJournal.biggest(fish)) + " hand left=" + player.getMainHandItem().getCount());
    }

    /** "x y z": use the plaque with an empty hand. */
    public static void take(ServerPlayer player, String args) {
        use(player, pos(args.trim().split("\\s+")), ItemStack.EMPTY);
        int fish = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (net.vg.fishingfrenzy.journal.JournalFish.forItem(player.getInventory().getItem(i).getItem()) != null) fish += player.getInventory().getItem(i).getCount();
        }
        Playtest.note("took down, fish in inventory: " + fish);
    }

    /** "x y z fish|empty": what the client sees on the plaque. */
    public static boolean holds(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        if (!(mc.level.getBlockEntity(pos(a)) instanceof TrophyPlaqueBlockEntity plaque)) {
            Playtest.note("no plaque at " + args);
            return false;
        }
        var f = plaque.fish();
        String seen = f == null ? "empty" : f.name();
        Playtest.note("plaque " + args + " -> " + seen + " " + plaque.lengthMm() + "mm by " + plaque.angler());
        return seen.equals(a[3]);
    }
}
