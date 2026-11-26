package net.vg.fishingfrenzy.item;

import net.minecraft.core.BlockPos;
//? if >=1.21 {
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
//? }
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//? } else {
/*import net.minecraft.resources.ResourceLocation;
*///? }
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
//? if >=1.21 {
import net.minecraft.world.level.storage.loot.LootTable;
//? }

/**
 * What a rod fishes in. The hook's medium comes from the rod in its owner's hand, which both the
 * server and the client can see, so the bobber floats the same on both sides without syncing.
 */
public enum FishingMedium {
    WATER(null),
    /** Nether lava gives the full pool; lava anywhere else gives a poorer one. */
    LAVA("gameplay/lava_fishing"),
    /** Only the End's void counts, so pearls can't be fished from a tall tower in the Overworld. */
    VOID("gameplay/void_fishing");

    /** The void "surface" sits this many blocks below the angler. */
    private static final int VOID_DEPTH = 4;

    private final String lootTable;

    FishingMedium(String lootTable) {
        this.lootTable = lootTable;
    }

    public static FishingMedium of(ItemStack rod) {
        return rod.getItem() instanceof DeluxeFishingRodItem deluxe ? deluxe.medium() : WATER;
    }

    public static FishingMedium of(Player owner) {
        if (owner == null) return WATER;
        FishingMedium main = of(owner.getMainHandItem());
        return main != WATER ? main : of(owner.getOffhandItem());
    }

    //? if >=26.1 {
    public ResourceKey<LootTable> lootTable(Level level) {
        return ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath("fishingfrenzy", lootPath(level)));
    }
    //? } else if >=1.21 {
    /*public ResourceKey<LootTable> lootTable(Level level) {
        return ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath("fishingfrenzy", lootPath(level)));
    }
    *///? } else {
    /*public ResourceLocation lootTable(Level level) {
        return new ResourceLocation("fishingfrenzy", lootPath(level));
    }
    *///? }

    private String lootPath(Level level) {
        return this == LAVA && level.dimension() != Level.NETHER ? lootTable + "_overworld" : lootTable;
    }

    /**
     * The fluid a hook of this medium sees at a position. Lava counts as water for a Nether rod;
     * for an End rod, open air in the End above a bottomless void (from a few blocks under the angler down)
     * does. Everything else is unchanged, so vanilla's bobbing and bite logic just works.
     */
    public FluidState fluidFor(Level level, BlockPos pos, FluidState real, Player owner) {
        if (this == LAVA && real.is(FluidTags.LAVA) && (level.dimension() == Level.NETHER || net.vg.fishingfrenzy.config.ModConfigs.OVERWORLD_LAVA_FISHING)) {
            return Fluids.WATER.getSource(false);
        }
        if (this == VOID && real.isEmpty() && owner != null && level.dimension() == Level.END && pos.getY() <= owner.getBlockY() - VOID_DEPTH && overVoid(level, pos)) {
            return Fluids.WATER.getSource(false);
        }
        return real;
    }

    private static boolean overVoid(Level level, BlockPos pos) {
        BlockPos.MutableBlockPos cursor = pos.mutable();
        //? if >=26.1 {
        int bottom = level.getMinY();
        //? } else {
        /*int bottom = level.getMinBuildHeight();
        *///? }
        for (int y = pos.getY(); y >= bottom; y--) {
            cursor.setY(y);
            if (!level.getBlockState(cursor).isAir()) {
                return false;
            }
        }
        return true;
    }
}
