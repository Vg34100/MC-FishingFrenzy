package net.vg.fishingfrenzy.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
//? }
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.vg.fishingfrenzy.Constants;
import net.vg.fishingfrenzy.block.TrophyPlaqueBlock;
import net.vg.fishingfrenzy.block.TrophyPlaqueBlockEntity;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Constants.MOD_ID, Registries.BLOCK);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Constants.MOD_ID, Registries.BLOCK_ENTITY_TYPE);

    public static final RegistrySupplier<Block> TROPHY_PLAQUE = BLOCKS.register("trophy_plaque",
            () -> new TrophyPlaqueBlock(blockProperties("trophy_plaque")
                    .mapColor(MapColor.WOOD).strength(1.0F).sound(SoundType.WOOD).noOcclusion().ignitedByLava()));

    public static final RegistrySupplier<BlockEntityType<TrophyPlaqueBlockEntity>> TROPHY_PLAQUE_ENTITY = BLOCK_ENTITIES.register("trophy_plaque",
            () -> TrophyPlaqueBlockEntity.createType(TROPHY_PLAQUE.get()));

    public static final RegistrySupplier<Item> TROPHY_PLAQUE_ITEM = ModItems.registerItem("trophy_plaque",
            () -> new BlockItem(TROPHY_PLAQUE.get(), ModItems.itemProperties("trophy_plaque")
                    //? if >=26.1 {
                    .useBlockDescriptionPrefix()
                    //? }
            ));

    private ModBlocks() {}

    private static BlockBehaviour.Properties blockProperties(String name) {
        //? if >=26.1 {
        return BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Constants.MOD_ID, name)));
        //? } else {
        /*return BlockBehaviour.Properties.of();
        *///? }
    }

    /** Must run before {@link ModItems#register()}: the plaque's item is queued there. */
    public static void register() {
        BLOCKS.register();
        BLOCK_ENTITIES.register();
    }
}
