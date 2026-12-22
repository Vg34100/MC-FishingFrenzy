package net.vg.fishingfrenzy.playtest;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.vg.playtest.Playtest;

/** Showcase footage helpers (test only). */
public final class ShowcaseHooks {
    private ShowcaseHooks() {}

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.stream().filter(i -> BuiltInRegistries.ITEM.getKey(i).toString().equals(id)).findFirst().orElseThrow();
    }

    /** client ...#aim : what the crosshair is on and what the hand holds. */
    public static void aim(net.minecraft.client.Minecraft mc, String args) {
        Playtest.note("AIM " + mc.hitResult + " " + (mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult b ? b.getBlockPos() + " " + mc.level.getBlockState(b.getBlockPos()) : "")
                + " hand=" + mc.player.getMainHandItem());
    }

    /** server ...#craft a b c d e f g h i ('-' = empty): fills the open crafting table grid. */
    public static void craft(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        AbstractContainerMenu menu = player.containerMenu;
        if (!(menu instanceof CraftingMenu)) { Playtest.note("craft: no crafting menu"); return; }
        for (int i = 0; i < 9; i++) menu.getSlot(i + 1).set(a[i].equals("-") ? ItemStack.EMPTY : new ItemStack(item(a[i]))); // playtest-allow: showcase footage only
        menu.slotsChanged(menu.getSlot(1).container);
        Playtest.note("craft -> " + BuiltInRegistries.ITEM.getKey(menu.getSlot(0).getItem().getItem()));
    }
}
