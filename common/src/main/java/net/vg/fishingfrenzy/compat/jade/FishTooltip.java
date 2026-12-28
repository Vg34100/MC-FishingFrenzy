package net.vg.fishingfrenzy.compat.jade;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//? } else {
/*import net.minecraft.resources.ResourceLocation;
*///? }
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.vg.fishingfrenzy.journal.FishJournal;
import net.vg.fishingfrenzy.journal.JournalFish;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * A fish in the water: its rarity stars, whether you have caught one yet (read from your journal
 * stats on the server, see FishData) and, for the mod's fish, what it breeds with.
 */
public enum FishTooltip implements IEntityComponentProvider {
    INSTANCE;


    //? if >=26.1 {
    @Override
    public Identifier getUid() {
        return FishJournal.id("fish");
    }
    //? } else {
    /*@Override
    public ResourceLocation getUid() {
        return FishJournal.id("fish");
    }
    *///? }

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        JournalFish fish = JournalFish.forEntity(accessor.getEntity().getType());
        if (fish == null) return;
        tooltip.add(JadeText.rarity(fish));
        int caught = JadeText.integer(accessor.getServerData(), FishData.CAUGHT, -1);
        if (caught > 0) {
            tooltip.add(Component.translatable("jade.fishingfrenzy.fish.caught", Component.literal(String.valueOf(caught)).withStyle(ChatFormatting.WHITE))
                    .withStyle(ChatFormatting.GREEN));
        } else if (caught == 0) {
            tooltip.add(Component.translatable("jade.fishingfrenzy.fish.not_caught").withStyle(ChatFormatting.YELLOW));
        }
        if (fish.mod() != null) {
            Item food = fish.mod().getBreedingItem();
            if (food != null) {
                tooltip.add(Component.translatable("jade.fishingfrenzy.fish.breeds", new ItemStack(food).getHoverName().copy().withStyle(ChatFormatting.WHITE))
                        .withStyle(ChatFormatting.GRAY));
            }
        }
    }
}
