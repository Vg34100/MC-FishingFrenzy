package net.vg.fishingfrenzy.block;

import net.minecraft.core.BlockPos;
//? if >=1.21 {
import net.minecraft.core.HolderLookup;
//? }
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
//? if >=26.1 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//? }
import net.vg.fishingfrenzy.item.fish.FishManager;
import net.vg.fishingfrenzy.item.fish.FishRegistry;
import net.vg.fishingfrenzy.registry.ModBlocks;

/** The fish mounted on a trophy plaque: which fish, how long, and who caught it. */
public class TrophyPlaqueBlockEntity extends BlockEntity {
    private String fish = "";
    private int lengthMm;
    private String angler = "";

    public TrophyPlaqueBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.TROPHY_PLAQUE_ENTITY.get(), pos, state);
    }

    public static BlockEntityType<TrophyPlaqueBlockEntity> createType(Block block) {
        //? if >=26.1 {
        return net.vg.fishingfrenzy.util.BlockEntityTypes.create(TrophyPlaqueBlockEntity::new, block);
        //? } else {
        /*return BlockEntityType.Builder.of(TrophyPlaqueBlockEntity::new, block).build(null);
        *///? }
    }

    public boolean isEmpty() {
        return fishRegistry() == null;
    }

    public FishRegistry fishRegistry() {
        if (fish.isEmpty()) return null;
        for (FishRegistry f : FishManager.FISH_REGISTRIES) {
            if (f.getFishName().equals(fish)) return f;
        }
        return null;
    }

    public int lengthMm() {
        return lengthMm;
    }

    public String angler() {
        return angler;
    }

    public void mount(FishRegistry fish, int lengthMm, String angler) {
        this.fish = fish.getFishName();
        this.lengthMm = lengthMm;
        this.angler = angler;
        changed();
    }

    /** Takes the fish off and returns it as an item (empty when there was none). */
    public ItemStack takeDown() {
        FishRegistry f = fishRegistry();
        fish = "";
        lengthMm = 0;
        angler = "";
        changed();
        return f == null ? ItemStack.EMPTY : new ItemStack(f.getFishRegistry().get());
    }

    private void changed() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
    }

    //? if >=26.1 {
    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString("fish", fish);
        output.putInt("length", lengthMm);
        output.putString("angler", angler);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        fish = input.getStringOr("fish", "");
        lengthMm = input.getIntOr("length", 0);
        angler = input.getStringOr("angler", "");
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level != null && !isEmpty()) Block.popResource(level, pos, takeDown());
    }
    //? } else if >=1.21 {
    /*@Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        write(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        read(tag);
    }
    *///? } else {
    /*@Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        write(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        read(tag);
    }
    *///? }

    private void write(CompoundTag tag) {
        tag.putString("fish", fish);
        tag.putInt("length", lengthMm);
        tag.putString("angler", angler);
    }

    private void read(CompoundTag tag) {
        //? if <26.1 {
        /*fish = tag.getString("fish");
        lengthMm = tag.getInt("length");
        angler = tag.getString("angler");
        *///? }
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    //? if >=1.21 {
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
    //? } else {
    /*@Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }
    *///? }
}
