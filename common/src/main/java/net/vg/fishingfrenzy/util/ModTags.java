package net.vg.fishingfrenzy.util;

import net.minecraft.core.registries.Registries;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//? } else {
/*import net.minecraft.resources.ResourceLocation;
*///? }
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.vg.fishingfrenzy.Constants;

public class ModTags {

    public static class Blocks {
        private static TagKey<Block> createTag(String name) {
            //? if >=26.1 {
            return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Constants.MOD_ID, name));
            //? } else if >=1.21 {
            /*return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, name));
            *///? } else {
            /*return TagKey.create(Registries.BLOCK, new ResourceLocation(Constants.MOD_ID, name));
            *///? }
        }
    }

    public static class Items {
        public static final TagKey<Item> BAIT =
                createTag("bait");

        public static final TagKey<Item> TARGET_BAIT =
                createTag("target_bait");


        private static TagKey<Item> createTag(String name) {
            //? if >=26.1 {
            return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID, name));
            //? } else if >=1.21 {
            /*return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, name));
            *///? } else {
            /*return TagKey.create(Registries.ITEM, new ResourceLocation(Constants.MOD_ID, name));
            *///? }
        }
    }
}
