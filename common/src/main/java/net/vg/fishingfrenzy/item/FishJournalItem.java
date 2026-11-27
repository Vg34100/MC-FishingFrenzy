package net.vg.fishingfrenzy.item;

import net.minecraft.world.InteractionHand;
//? if >=26.1 {
import net.minecraft.world.InteractionResult;
//? } else {
/*import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
*///? }
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.vg.fishingfrenzy.client.FishJournalScreen;

/** Opens the fish journal screen. All data lives in the player's statistics, not in the item. */
public class FishJournalItem extends Item {
    public FishJournalItem(Properties properties) {
        super(properties);
    }

    @Override
    //? if >=26.1 {
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            FishJournalScreen.open();
        }
        return InteractionResult.SUCCESS;
    }
    //? } else {
    /*public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            FishJournalScreen.open();
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }
    *///? }
}
