package net.vg.fishingfrenzy.world;

import dev.architectury.event.events.common.LifecycleEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//? } else {
/*import net.minecraft.resources.ResourceLocation;
*///? }
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.vg.fishingfrenzy.Constants;
import net.vg.fishingfrenzy.mixin.StructureTemplatePoolAccessor;

/**
 * Adds a fishing hut to each village type's house pool, built in that village's own style
 * (data/fishingfrenzy/structure/village/&lt;type&gt;/fishing_hut.nbt): a small room with a barrel
 * (the fisherman's workstation), a chest of bait and fish, an empty Trophy Plaque on the wall,
 * and a plank deck around a little pond. Vanilla's pool files stay untouched.
 */
public final class VillageHut {
    private static final String[] VILLAGES = {"plains", "desert", "savanna", "snowy", "taiga"};
    /** About as common as vanilla's fisher cottage in the same pool. */
    private static final int WEIGHT = 2;

    private VillageHut() {}

    public static void init() {
        LifecycleEvent.SERVER_BEFORE_START.register(server -> {
            var pools = server.registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL);
            for (String village : VILLAGES) {
                pools.get(ResourceKey.create(Registries.TEMPLATE_POOL, id("minecraft:village/" + village + "/houses")))
                        .ifPresent(holder -> add(holder.value(), Constants.MOD_ID + ":village/" + village + "/fishing_hut"));
            }
        });
    }

    private static void add(StructureTemplatePool pool, String template) {
        var templates = ((StructureTemplatePoolAccessor) pool).fishingfrenzy$templates();
        for (StructurePoolElement element : templates) {
            if (element.toString().contains(template)) return;   // already added (same registry reused)
        }
        StructurePoolElement hut = StructurePoolElement.single(template).apply(StructureTemplatePool.Projection.RIGID);
        for (int i = 0; i < WEIGHT; i++) templates.add(hut);
    }

    //? if >=26.1 {
    private static Identifier id(String s) { return Identifier.parse(s); }
    //? } else if >=1.21 {
    /*private static ResourceLocation id(String s) { return ResourceLocation.parse(s); }
    *///? } else {
    /*private static ResourceLocation id(String s) { return new ResourceLocation(s); }
    *///? }
}
