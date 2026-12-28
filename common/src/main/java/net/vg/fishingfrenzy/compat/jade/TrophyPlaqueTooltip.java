package net.vg.fishingfrenzy.compat.jade;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//? } else {
/*import net.minecraft.resources.ResourceLocation;
*///? }
import net.minecraft.world.item.ItemStack;
import net.vg.fishingfrenzy.block.TrophyPlaqueBlock;
import net.vg.fishingfrenzy.block.TrophyPlaqueBlockEntity;
import net.vg.fishingfrenzy.journal.FishJournal;
import net.vg.fishingfrenzy.journal.JournalFish;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * A trophy plaque's fish, its length, who caught it, the day it went up and the comparator
 * signal it gives. The plaque already syncs all of this to the client, so no server data.
 */
public enum TrophyPlaqueTooltip implements IBlockComponentProvider {
    INSTANCE;

    //? if >=26.1 {
    @Override
    public Identifier getUid() {
        return FishJournal.id("trophy_plaque");
    }
    //? } else {
    /*@Override
    public ResourceLocation getUid() {
        return FishJournal.id("trophy_plaque");
    }
    *///? }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof TrophyPlaqueBlockEntity plaque)) return;
        JournalFish fish = plaque.fish();
        if (fish == null) {
            tooltip.add(Component.translatable("jade.fishingfrenzy.plaque.empty").withStyle(ChatFormatting.GRAY));
            return;
        }
        tooltip.add(new ItemStack(fish.item()).getHoverName().copy().withStyle(JadeText.RARITY_COLOUR[JadeText.quality(fish)])
                .append(Component.literal("  ")).append(JadeText.rarity(fish)));
        tooltip.add(Component.translatable("jade.fishingfrenzy.plaque.length",
                Component.translatable("journal.fishingfrenzy.cm", String.format("%.1f", plaque.lengthMm() / 10.0)).withStyle(ChatFormatting.WHITE)));
        if (!plaque.angler().isEmpty()) {
            tooltip.add(Component.translatable("jade.fishingfrenzy.plaque.angler", Component.literal(plaque.angler()).withStyle(ChatFormatting.WHITE)));
        }
        if (plaque.day() > 0) {
            tooltip.add(Component.translatable("jade.fishingfrenzy.plaque.day", Component.literal(String.valueOf(plaque.day())).withStyle(ChatFormatting.WHITE)));
        }
        tooltip.add(Component.translatable("jade.fishingfrenzy.plaque.signal",
                Component.literal(String.valueOf(TrophyPlaqueBlock.signalFor(fish))).withStyle(ChatFormatting.RED)));
    }
}
