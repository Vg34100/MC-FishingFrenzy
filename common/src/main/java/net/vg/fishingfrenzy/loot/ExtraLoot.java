package net.vg.fishingfrenzy.loot;

import dev.architectury.event.events.common.LootEvent;
import dev.architectury.registry.registries.RegistrySupplier;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.vg.fishingfrenzy.config.ModConfigs;
import net.vg.fishingfrenzy.item.fish.FishManager;
import net.vg.fishingfrenzy.item.fish.FishRegistry;
import net.vg.fishingfrenzy.registry.ModItems;

/**
 * One extra pool added to a few vanilla loot tables, the same additive way as the fishing loot:
 * vanilla's own pools stay as they are.
 * <ul>
 * <li>shipwreck supply chests: bait, now and then targeted bait, very rarely a Deluxe Fishing Rod;</li>
 * <li>buried treasure: Magic or Wild Bait, sometimes a Deluxe Fishing Rod;</li>
 * <li>guardians: sometimes an ocean fish (Tuna, Albacore or Dorado) on top of their cod;</li>
 * <li>drowned killed by a player in a river: sometimes a Carp or Bream (like their rare copper
 * ingot). This one is a death event, not a table pool, because the river check is a biome tag
 * whose loot-table form differs on every version.</li>
 * </ul>
 * Fish switched off in the settings are left out.
 */
public final class ExtraLoot {
    private ExtraLoot() {}

    private record Entry(String item, int weight, int min, int max) {}

    public static void init() {
        //? if >=26.3 || <1.21 {
        /*LootEvent.MODIFY_LOOT_TABLE.register((registries, key, context, builtin) -> {
        *///? } else {
        LootEvent.MODIFY_LOOT_TABLE.register((key, context, builtin) -> {
        //? }
            if (!builtin) return;
            List<Entry> entries = entries(String.valueOf(key));
            if (entries == null) return;
            LootPool.Builder pool = LootPool.lootPool().setRolls(oneRoll());
            int empty = 0;
            for (Entry e : entries) {
                if (e.item() == null) { empty = e.weight(); continue; }
                Item item = item(e.item());
                if (item != null) pool.add(entry(item, e.weight(), e.min(), e.max()));
            }
            if (empty > 0) pool.add(empty(empty));
            context.addPool(pool);
        });
        dev.architectury.event.events.common.EntityEvent.LIVING_DEATH.register((entity, source) -> {
            //? if >=26.1 {
            if (entity instanceof net.minecraft.world.entity.monster.zombie.Drowned drowned
            //? } else {
            /*if (entity instanceof net.minecraft.world.entity.monster.Drowned drowned
            *///? }
                    && drowned.level() instanceof net.minecraft.server.level.ServerLevel level
                    && source.getEntity() instanceof net.minecraft.world.entity.player.Player
                    && level.getBiome(drowned.blockPosition()).is(net.minecraft.tags.BiomeTags.IS_RIVER)
                    && level.getRandom().nextFloat() < 0.11F) {
                Item fish = item(level.getRandom().nextBoolean() ? "carp" : "bream");
                if (fish != null) {
                    //? if >=26.1 {
                    drowned.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(fish));
                    //? } else {
                    /*drowned.spawnAtLocation(new net.minecraft.world.item.ItemStack(fish));
                    *///? }
                }
            }
            return dev.architectury.event.EventResult.pass();
        });
    }

    /** "minecraft:chests/x" on 1.20.1, "ResourceKey[minecraft:loot_table / minecraft:chests/x]" after. */
    private static boolean is(String key, String path) {
        return key.equals("minecraft:" + path) || key.endsWith(" / minecraft:" + path + "]");
    }

    private static List<Entry> entries(String key) {
        if (is(key, "chests/shipwreck_supply")) {
            return List.of(new Entry(null, 60, 0, 0),
                    new Entry("worm_bait", 14, 3, 6), new Entry("wild_bait", 10, 2, 4), new Entry("magic_bait", 4, 1, 2),
                    new Entry("tuna_bait", 3, 1, 3), new Entry("albacore_bait", 3, 1, 3), new Entry("dorado_bait", 3, 1, 3),
                    new Entry("anchovy_bait", 3, 1, 3), new Entry("deluxe_fishing_rod", 1, 1, 1));
        }
        if (is(key, "chests/buried_treasure")) {
            return List.of(new Entry(null, 50, 0, 0),
                    new Entry("magic_bait", 10, 1, 3), new Entry("wild_bait", 10, 2, 5), new Entry("deluxe_fishing_rod", 3, 1, 1));
        }
        if (is(key, "entities/guardian")) {
            return List.of(new Entry(null, 6, 0, 0),
                    new Entry("tuna", 1, 1, 1), new Entry("albacore", 1, 1, 1), new Entry("dorado", 1, 1, 1));
        }
        return null;
    }

    /** A Fishing Frenzy item by name, or null when it is a fish that is switched off. */
    static Item item(String name) {
        FishRegistry fish = FishManager.FISH_REGISTRY_MAP.get(name);
        if (fish != null) return ModConfigs.fishEnabled(name) ? fish.getFishRegistry().get() : null;
        if (name.endsWith("_bait")) {
            FishRegistry target = FishManager.FISH_REGISTRY_MAP.get(name.substring(0, name.length() - "_bait".length()));
            if (target != null) return ModConfigs.fishEnabled(target.getFishName()) && target.getTargetBaitRegistry() != null
                    ? target.getTargetBaitRegistry().get() : null;
        }
        List<RegistrySupplier<Item>> all = new ArrayList<>(ModItems.BAIT_ITEMS);
        all.add(ModItems.DELUXE_FISHING_ROD);
        for (RegistrySupplier<Item> supplier : all) {
            if (supplier.getId().getPath().equals(name)) return supplier.get();
        }
        return null;
    }

    //? if >=26.3 {
    /*private static LootPoolEntryContainer.Builder<?> entry(Item item, int weight, int min, int max) {
        var builder = LootItem.lootTableItem(item).setWeight(weight);
        if (max > 1) {
            builder.apply(net.minecraft.core.Holder.direct(SetItemCountFunction.setCount(net.minecraft.core.Holder.direct(
                    new net.minecraft.world.level.storage.loot.providers.number.ints.UniformGenerator(constant(min), constant(max)))).build()));
        }
        return builder;
    }

    private static net.minecraft.core.Holder<net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider> constant(int n) {
        return net.minecraft.core.Holder.direct(new net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue(n));
    }

    private static LootPoolEntryContainer.Builder<?> empty(int weight) {
        return EmptyLootItem.emptyItem().setWeight(weight);
    }

    private static net.minecraft.core.Holder<net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider> oneRoll() {
        return constant(1);
    }
    *///? } else {
    private static LootPoolEntryContainer.Builder<?> entry(Item item, int weight, int min, int max) {
        var builder = LootItem.lootTableItem(item).setWeight(weight);
        if (max > 1) builder.apply(SetItemCountFunction.setCount(
                net.minecraft.world.level.storage.loot.providers.number.UniformGenerator.between(min, max)));
        return builder;
    }

    private static LootPoolEntryContainer.Builder<?> empty(int weight) {
        return EmptyLootItem.emptyItem().setWeight(weight);
    }

    private static net.minecraft.world.level.storage.loot.providers.number.ConstantValue oneRoll() {
        return net.minecraft.world.level.storage.loot.providers.number.ConstantValue.exactly(1);
    }
    //? }
}
