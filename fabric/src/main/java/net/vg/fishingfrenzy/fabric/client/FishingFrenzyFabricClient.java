package net.vg.fishingfrenzy.fabric.client;

import net.fabricmc.api.ClientModInitializer;
//? if >=26.1 {
//? } else {
/*import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.world.item.Item;
import net.vg.fishingfrenzy.item.bait.targetbait.TargetBaitItem;
import net.vg.fishingfrenzy.item.fish.FishManager;
*///? }
import net.vg.fishingfrenzy.client.ModClientEvents;
import net.vg.fishingfrenzy.registry.DynamicFishSystem;

public final class FishingFrenzyFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // This entrypoint is suitable for setting up client-specific logic, such as rendering.
        ModClientEvents.registerClient();
        //? if >=26.1 {
        //? } else if >=1.21 {
        /*registerLegacyItemColors();
        *///? } else {
        /*net.vg.fishingfrenzy.client.LegacyItemVisuals.register();
        registerLegacyItemColors();
        *///? }
        DynamicFishSystem.registerAllFish();
        dev.architectury.registry.client.rendering.BlockEntityRendererRegistry.register(
                net.vg.fishingfrenzy.registry.ModBlocks.TROPHY_PLAQUE_ENTITY.get(), net.vg.fishingfrenzy.client.TrophyPlaqueRenderer::new);

    }
    //? if >=26.1 {
    //? } else {
/*
    private static void registerLegacyItemColors() {
        Item[] targetedBaits = FishManager.getItemsByType(FishManager.ItemType.BAIT).stream()
                .map(supplier -> supplier.get())
                .toArray(Item[]::new);
        ColorProviderRegistry.ITEM.register((stack, tintIndex) -> stack.getItem() instanceof TargetBaitItem bait
                ? 0xFF000000 | bait.getColor(tintIndex) : 0xFFFFFFFF, targetedBaits);

        Item[] spawnEggs = FishManager.getItemsByType(FishManager.ItemType.SPAWN_EGG).stream()
                .map(supplier -> supplier.get())
                .toArray(Item[]::new);
        ColorProviderRegistry.ITEM.register((stack, tintIndex) -> 0xFFFFFFFF, spawnEggs);
    }
    *///? }
}
