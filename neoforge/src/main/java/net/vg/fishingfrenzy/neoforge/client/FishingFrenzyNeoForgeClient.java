package net.vg.fishingfrenzy.neoforge.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.vg.fishingfrenzy.client.FishingFrenzySettingsScreen;
//? if >=26.1 {
//? } else {
/*import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.minecraft.world.item.Item;
import net.vg.fishingfrenzy.item.bait.targetbait.TargetBaitItem;
import net.vg.fishingfrenzy.item.fish.FishManager;
*///? }
import net.vg.fishingfrenzy.Constants;
import net.vg.fishingfrenzy.registry.DynamicFishSystem;

//? if >=26.1 {
@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
//? } else {
/*@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
*///? }
public final class FishingFrenzyNeoForgeClient {
    private FishingFrenzyNeoForgeClient() {
    }

    @SubscribeEvent
    public static void registerSettingsScreen(FMLClientSetupEvent event) {
        ModList.get().getModContainerById(Constants.MOD_ID).orElseThrow()
                .registerExtensionPoint(IConfigScreenFactory.class,
                        (container, parent) -> new FishingFrenzySettingsScreen(parent));
    }

    @SubscribeEvent
    public static void registerModelLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        DynamicFishSystem.getFishRenderDefinitions().forEach(definition ->
                event.registerLayerDefinition(definition.getModelLayer(), definition::createLayerDefinition)
        );
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        DynamicFishSystem.getFishRenderDefinitions().forEach(definition ->
                event.registerEntityRenderer(definition.getEntityType(), definition::createRenderer)
        );
        event.registerBlockEntityRenderer(net.vg.fishingfrenzy.registry.ModBlocks.TROPHY_PLAQUE_ENTITY.get(), net.vg.fishingfrenzy.client.TrophyPlaqueRenderer::new);
    }
    //? if >=26.1 {
    //? } else {
/*
    @SubscribeEvent
    public static void registerLegacyItemColors(RegisterColorHandlersEvent.Item event) {
        Item[] targetedBaits = FishManager.getItemsByType(FishManager.ItemType.BAIT).stream()
                .map(supplier -> supplier.get())
                .toArray(Item[]::new);
        event.register((stack, tintIndex) -> stack.getItem() instanceof TargetBaitItem bait
                ? 0xFF000000 | bait.getColor(tintIndex) : 0xFFFFFFFF, targetedBaits);

        Item[] spawnEggs = FishManager.getItemsByType(FishManager.ItemType.SPAWN_EGG).stream()
                .map(supplier -> supplier.get())
                .toArray(Item[]::new);
        // Fish-textured eggs must not inherit SpawnEggItem's egg-shell tint.
        event.register((stack, tintIndex) -> 0xFFFFFFFF, spawnEggs);
    }
    *///? }
}
