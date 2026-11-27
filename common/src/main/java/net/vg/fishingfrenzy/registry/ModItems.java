package net.vg.fishingfrenzy.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
//? if >=1.21 {
import net.minecraft.core.component.DataComponents;
//? } else {
/*
*///? }
import net.minecraft.core.registries.Registries;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//? } else {
/*import net.minecraft.resources.ResourceLocation;
*///? }
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
//? if >=1.21 {
import net.minecraft.world.item.component.BundleContents;
//? } else {
/*
*///? }
import net.minecraft.world.level.ItemLike;
import net.vg.fishingfrenzy.Constants;
import net.vg.fishingfrenzy.item.DeluxeFishingRodItem;
import net.vg.fishingfrenzy.item.bait.BaitItem;
import net.vg.fishingfrenzy.item.bait.BaitManager;
import net.vg.fishingfrenzy.item.bait.BaitPropertiesBuilder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Constants.MOD_ID, Registries.ITEM);

    public static final List<RegistrySupplier<Item>> FISHING_RODS = new ArrayList<>();
    public static final List<RegistrySupplier<Item>> BAIT_ITEMS = new ArrayList<>();

//    public static final RegistrySupplier<Item> DELUXE_FISHING_ROD = registerItem("deluxe_fishing_rod",
//            () -> new DeluxeFishingRodItem(new Item.Properties()
//                    .durability(64).component(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY)),
//            FISHING_RODS);
    public static final RegistrySupplier<Item> DELUXE_FISHING_ROD = registerItem("deluxe_fishing_rod",
            () -> new DeluxeFishingRodItem(itemProperties("deluxe_fishing_rod")
                    .durability(64)
                    //? if >=26.1 {
                    .enchantable(1)
                    .component(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY)),
                    //? } else if >=1.21 {
                    /*
                    .component(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY)),
                    *///? } else {
                    /*
                    ),
                    *///? }
            FISHING_RODS);

    public static final RegistrySupplier<Item> NETHER_FISHING_ROD = registerItem("nether_fishing_rod",
            () -> new DeluxeFishingRodItem(itemProperties("nether_fishing_rod").fireResistant()
                    .durability(64)
                    //? if >=26.1 {
                    .enchantable(1)
                    .component(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY), net.vg.fishingfrenzy.item.FishingMedium.LAVA),
                    //? } else if >=1.21 {
                    /*
                    .component(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY), net.vg.fishingfrenzy.item.FishingMedium.LAVA),
                    *///? } else {
                    /*
                    , net.vg.fishingfrenzy.item.FishingMedium.LAVA),
                    *///? }
            FISHING_RODS);

    public static final RegistrySupplier<Item> END_FISHING_ROD = registerItem("end_fishing_rod",
            () -> new DeluxeFishingRodItem(itemProperties("end_fishing_rod")
                    .durability(64)
                    //? if >=26.1 {
                    .enchantable(1)
                    .component(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY), net.vg.fishingfrenzy.item.FishingMedium.VOID),
                    //? } else if >=1.21 {
                    /*
                    .component(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY), net.vg.fishingfrenzy.item.FishingMedium.VOID),
                    *///? } else {
                    /*
                    , net.vg.fishingfrenzy.item.FishingMedium.VOID),
                    *///? }
            FISHING_RODS);

    public static final RegistrySupplier<Item> FISH_JOURNAL = registerItem("fish_journal",
            () -> new net.vg.fishingfrenzy.item.FishJournalItem(itemProperties("fish_journal").stacksTo(1)));

    /** Any fish slices into two fillets: they stack to 64 and are quick to eat. */
    public static final RegistrySupplier<Item> RAW_FISH_FILLET = registerItem("raw_fish_fillet",
            () -> new Item(net.vg.fishingfrenzy.item.fish.FishRegistry.withFood(itemProperties("raw_fish_fillet"),
                    com.mojang.datafixers.util.Pair.of(1, 0.1F), true, java.util.List.of())));

    public static final RegistrySupplier<Item> COOKED_FISH_FILLET = registerItem("cooked_fish_fillet",
            () -> new Item(net.vg.fishingfrenzy.item.fish.FishRegistry.withFood(itemProperties("cooked_fish_fillet"),
                    com.mojang.datafixers.util.Pair.of(3, 0.6F), true, java.util.List.of())));

//    public static final RegistrySupplier<Item> WORM_BAIT = registerItem("worm_bait",
//            () -> new BaitItem(new Item.Properties(), new BaitPropertiesBuilder()
//                    .setLuckBonus(1)
//                    .setLureBonus(2)
//                    .setMultiCatchAmount(20)
//                    .setMultiCatchChance(1.0f)),
//            BAIT_ITEMS);


    @SafeVarargs
    public static RegistrySupplier<Item> registerItem(String name, Supplier<Item> itemSupplier, List<RegistrySupplier<Item>>... optionalLists) {
        RegistrySupplier<Item> registeredItem = ITEMS.register(name, itemSupplier);
        for (List<RegistrySupplier<Item>> optionalList : optionalLists) {
            if (optionalList != null) {
                optionalList.add(registeredItem);
            }
        }
        return registeredItem;
    }

    public static Item.Properties itemProperties(String name) {
        //? if >=26.1 {
        return new Item.Properties().setId(ResourceKey.create(
                Registries.ITEM,
                Identifier.fromNamespaceAndPath(Constants.MOD_ID, name)
        ));
        //? } else {
        /*return new Item.Properties();
        *///? }
    }

    public static void register() {
        Constants.LOGGER.info("Registering ModItems");
        BaitManager.registerBait();
        ITEMS.register();
    }
}
