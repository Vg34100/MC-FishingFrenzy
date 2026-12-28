package net.vg.fishingfrenzy.loot;

import dev.architectury.event.events.common.LootEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
//? if <26.3 {
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
//? }
import net.vg.fishingfrenzy.item.fish.FishCatchFilter;

/**
 * Adds Fishing Frenzy's fish to vanilla's fishing loot instead of replacing the table file.
 * <p>
 * Vanilla's {@code gameplay/fishing/fish} table (cod, salmon, pufferfish, tropical fish, plus
 * whatever other mods and datapacks put there) stays as it is. This adds one extra pool to it
 * that always rolls a single "fish slot" marker (a cod tagged {@code fishingfrenzy_slot:2b}).
 * When a rod reels in, {@link FishCatchFilter} sees the marker next to the fish the table rolled
 * and decides, from the fish rules' catch weights, whether a Fishing Frenzy fish takes that
 * fish's place. The marker never reaches the player.
 * <p>
 * Weights live in one place only: {@code catch_weight} in each fish's rules
 * ({@code data/fishingfrenzy/fish_rules/<fish>.json}, defaults from its rarity preset). Nothing
 * here needs to change when a fish is added or rebalanced.
 */
public final class FishingLootModifier {
    private FishingLootModifier() {}

    public static void init() {
        //? if >=26.3 || <1.21 {
        /*LootEvent.MODIFY_LOOT_TABLE.register((registries, key, context, builtin) -> {
        *///? } else {
        LootEvent.MODIFY_LOOT_TABLE.register((key, context, builtin) -> {
        //? }
            if (!key.equals(BuiltInLootTables.FISHING_FISH)) return;
            context.addPool(LootPool.lootPool().setRolls(oneRoll()).add(slotEntry()));
        });
    }

    private static CompoundTag slotTag() {
        CompoundTag tag = new CompoundTag();
        tag.putByte(FishCatchFilter.SLOT_KEY, FishCatchFilter.BESIDE_SLOT);
        return tag;
    }

    //? if >=26.3 {
    /*private static net.minecraft.world.level.storage.loot.entries.UniformContainerBase.Builder<?> slotEntry() {
        return LootItem.lootTableItem(Items.COD).apply(net.minecraft.core.Holder.direct(
                net.minecraft.world.level.storage.loot.functions.SetCustomDataFunction.setCustomData(slotTag()).build()));
    }

    private static net.minecraft.core.Holder<net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider> oneRoll() {
        return net.minecraft.core.Holder.direct(new net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue(1));
    }
    *///? } else if >=1.21 {
    private static net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder<?> slotEntry() {
        return LootItem.lootTableItem(Items.COD).apply(
                net.minecraft.world.level.storage.loot.functions.SetCustomDataFunction.setCustomData(slotTag()));
    }

    private static ConstantValue oneRoll() { return ConstantValue.exactly(1); }
    //? } else {
    /*private static net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder<?> slotEntry() {
        return LootItem.lootTableItem(Items.COD).apply(
                net.minecraft.world.level.storage.loot.functions.SetNbtFunction.setTag(slotTag()));
    }

    private static ConstantValue oneRoll() { return ConstantValue.exactly(1); }
    *///? }
}
