package net.vg.fishingfrenzy.client;

// ColorHandlerRegistry.registerItemColors was removed in Architectury 20.x.
// Bait tint registration is handled per-platform (Fabric/NeoForge) via their own APIs.
public class ModClientEvents {
    /** 26.1+ items/*.json pick the cast model themselves; older versions need the "cast" item property. */
    public static void registerCastTexture() {
        //? if >=1.21 && <26.1 {
        /*var cast = net.minecraft.resources.ResourceLocation.withDefaultNamespace("cast");
        *///? } else if <26.1 {
        /*var cast = new net.minecraft.resources.ResourceLocation("cast");
        *///? }
        //? if <26.1 {
        /*for (var rod : net.vg.fishingfrenzy.registry.ModItems.FISHING_RODS) {
            net.minecraft.client.renderer.item.ItemProperties.register(rod.get(), cast, (stack, level, entity, seed) -> {
                if (entity == null) return 0.0F;
                boolean main = entity.getMainHandItem() == stack;
                boolean off = entity.getOffhandItem() == stack;
                if (entity.getMainHandItem().getItem() instanceof net.minecraft.world.item.FishingRodItem) off = false;
                return (main || off) && entity instanceof net.minecraft.world.entity.player.Player player && player.fishing != null ? 1.0F : 0.0F;
            });
        }
        *///? }
    }

    public static void registerBaitColors() {
        // Moved to platform-specific modules — Architectury 20 dropped item color API
    }

    public static void registerClient() {
        registerCastTexture();
        registerBaitColors();
    }
}
