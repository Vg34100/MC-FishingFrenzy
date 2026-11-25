package net.vg.fishingfrenzy.item.bait;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.storage.loot.LootTable;
//? if >=26.1 {
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.TooltipDisplay;
//? } else if >=1.21 {
/*import net.minecraft.world.item.Item.TooltipContext;
*///? } else {
/*
*///? }
import java.util.List;
//? if >=26.1 {
import java.util.function.Consumer;
//? } else {
//? }
import java.util.function.Supplier;

public class BaitItem extends Item implements BaitProperties {
    private final int lureBonus;
    private final int luckBonus;
    private final float useChance;
    private final int multiCatchAmount;
    private final float multiCatchChance;
    //? if >=1.21 {
    private final ResourceKey<LootTable> lootTable;
    //? } else {
    /*private final net.minecraft.resources.ResourceLocation lootTable;
    *///? }
    private final Supplier<Item> targetedFishSupplier;


    public BaitItem(Properties pProperties, BaitProperties bProperties) {
        super(pProperties);

        this.lureBonus = bProperties.getLureBonus();
        this.luckBonus = bProperties.getLuckBonus();

        this.useChance = bProperties.getUseChance();
        this.multiCatchAmount = bProperties.getMultiCatchAmount();
        this.multiCatchChance = bProperties.getMultiCatchChance();
        this.lootTable = bProperties.getLootTable();
        this.targetedFishSupplier = bProperties.getTargetedFishSupplier();
    }

    @Override
    public int getLureBonus() {
        return lureBonus;
    }

    @Override
    public int getLuckBonus() {
        return luckBonus;
    }

    @Override
    public float getUseChance() {
        return useChance;
    }

    @Override
    public int getMultiCatchAmount() {
        return multiCatchAmount;
    }

    @Override
    public float getMultiCatchChance() {
        return multiCatchChance;
    }

    @Override
    //? if >=1.21 {
    public ResourceKey<LootTable> getLootTable() {
    //? } else {
    /*public net.minecraft.resources.ResourceLocation getLootTable() {
    *///? }
        return lootTable;
    }

    @Override
    public Item getTargetedFish() {
        return targetedFishSupplier.get();
    }

    @Override
    //? if >=26.1 {
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> addLine, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, addLine, tooltipFlag);
        addLine.accept(Component.translatable(this.getDescriptionId() + ".hint").withStyle(ChatFormatting.DARK_GRAY));
    //? } else if >=1.21 {
    /*public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltip, tooltipFlag);
        tooltip.add(Component.translatable(this.getDescriptionId() + ".hint").withStyle(ChatFormatting.DARK_GRAY));
    *///? } else {
    /*public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltip, tooltipFlag);
        tooltip.add(Component.translatable(this.getDescriptionId() + ".hint").withStyle(ChatFormatting.DARK_GRAY));
    *///? }
    }

}
