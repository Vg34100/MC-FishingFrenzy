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
import net.vg.fishingfrenzy.journal.JournalFish;
import net.vg.fishingfrenzy.registry.ModBlocks;

/** The fish mounted on a trophy plaque: which fish, how long, and who caught it. */
public class TrophyPlaqueBlockEntity extends BlockEntity {
    private String fish = "";
    private int lengthMm;
    private String angler = "";
    /** World day the fish went up (1 = the world's first day), 0 for plaques mounted before this was stored. */
    private long day;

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
        return fish() == null;
    }

    /** The mounted fish (vanilla or the mod's), or null. */
    public JournalFish fish() {
        return fish.isEmpty() ? null : JournalFish.byName(fish);
    }

    public int lengthMm() {
        return lengthMm;
    }

    public String angler() {
        return angler;
    }

    public long day() {
        return day;
    }

    public void mount(JournalFish fish, int lengthMm, String angler) {
        this.fish = fish.name();
        this.lengthMm = lengthMm;
        this.angler = angler;
        this.day = level == null ? 0 : level.getGameTime() / 24000L + 1;
        changed();
    }

    /** Takes the fish off and returns it as an item (empty when there was none). */
    public ItemStack takeDown() {
        JournalFish f = fish();
        fish = "";
        lengthMm = 0;
        angler = "";
        day = 0;
        changed();
        return f == null ? ItemStack.EMPTY : new ItemStack(f.item());
    }

    private void changed() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
            // Comparators read the fish's rarity (also through the wall the plaque hangs on).
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    //? if >=26.1 {
    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString("fish", fish);
        output.putInt("length", lengthMm);
        output.putString("angler", angler);
        output.putLong("day", day);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        fish = input.getStringOr("fish", "");
        lengthMm = input.getIntOr("length", 0);
        angler = input.getStringOr("angler", "");
        day = input.getLongOr("day", 0L);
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
        tag.putLong("day", day);
    }

    private void read(CompoundTag tag) {
        //? if <26.1 {
        /*fish = tag.getString("fish");
        lengthMm = tag.getInt("length");
        angler = tag.getString("angler");
        day = tag.getLong("day");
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
