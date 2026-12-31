package net.vg.fishingfrenzy.block;

//? if >=1.21 && <26.3 {
import com.mojang.serialization.MapCodec;
//? }
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if >=1.21 && <26.1 {
/*import net.minecraft.world.ItemInteractionResult;
*///? }
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
//? if <26.1 {
/*import net.minecraft.world.level.block.state.properties.DirectionProperty;
*///? }
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.vg.fishingfrenzy.item.fish.FishRegistry;
import net.vg.fishingfrenzy.journal.FishJournal;

/**
 * A wooden plaque that hangs on a wall. Use a Fishing Frenzy fish on it to mount that fish, with
 * a brass nameplate showing your biggest catch of that kind; use it with an empty hand to take
 * the fish back.
 */
public class TrophyPlaqueBlock extends Block implements EntityBlock {
    //? if >=26.1 {
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    //? } else {
    /*public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    *///? }

    // Authored facing south (hung on a wall to the north).
    private static final VoxelShape SOUTH = Block.box(1, 2, 0, 15, 14, 2);
    private static final VoxelShape NORTH = Block.box(1, 2, 14, 15, 14, 16);
    private static final VoxelShape EAST = Block.box(0, 2, 1, 2, 14, 15);
    private static final VoxelShape WEST = Block.box(14, 2, 1, 16, 14, 15);

    public TrophyPlaqueBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH));
    }

    //? if >=1.21 && <26.3 {
    private static final MapCodec<TrophyPlaqueBlock> CODEC = simpleCodec(TrophyPlaqueBlock::new);

    @Override
    public MapCodec<TrophyPlaqueBlock> codec() {
        return CODEC;
    }
    //? }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case NORTH -> NORTH;
            case EAST -> EAST;
            case WEST -> WEST;
            default -> SOUTH;
        };
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        for (Direction look : context.getNearestLookingDirections()) {
            if (!look.getAxis().isHorizontal()) continue;
            BlockState state = defaultBlockState().setValue(FACING, look.getOpposite());
            if (canSurvive(state, context.getLevel(), context.getClickedPos())) return state;
        }
        return null;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        return level.getBlockState(pos.relative(facing.getOpposite())).isSolid();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TrophyPlaqueBlockEntity(pos, state);
    }

    // ------------------------------------------------------------------ use

    /** Mounts the held fish. Returns false when there is nothing to do. */
    private static boolean tryMount(Level level, BlockPos pos, Player player, ItemStack held) {
        if (!(level.getBlockEntity(pos) instanceof TrophyPlaqueBlockEntity plaque) || !plaque.isEmpty()) return false;
        net.vg.fishingfrenzy.journal.JournalFish fish = net.vg.fishingfrenzy.journal.JournalFish.forItem(held.getItem());
        if (fish == null) return false;
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            int biggest = FishJournal.registered(fish) ? serverPlayer.getStats().getValue(FishJournal.biggest(fish)) : 0;
            plaque.mount(fish, biggest > 0 ? biggest : fish.typicalLengthMm(), player.getName().getString());
            serverPlayer.awardStat(net.vg.fishingfrenzy.journal.FishJournal.mountedStat());
            if (fish.quality() >= 3) FishJournal.award(serverPlayer, "husbandry/hall_of_fame");
            if (!player.getAbilities().instabuild) held.shrink(1);
            level.playSound(null, pos, net.vg.fishingfrenzy.registry.ModSounds.PLAQUE_MOUNT.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            thunk(level, pos, 0.75F, 14);
        }
        return true;
    }

    /** Takes the mounted fish back with an empty hand. */
    private static boolean tryTakeDown(Level level, BlockPos pos, Player player) {
        if (!player.getMainHandItem().isEmpty()) return false;
        if (!(level.getBlockEntity(pos) instanceof TrophyPlaqueBlockEntity plaque) || plaque.isEmpty()) return false;
        if (!level.isClientSide()) {
            ItemStack fish = plaque.takeDown();
            if (!player.getInventory().add(fish)) Block.popResource(level, pos, fish);
            level.playSound(null, pos, net.vg.fishingfrenzy.registry.ModSounds.PLAQUE_TAKE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            thunk(level, pos, 1.1F, 6);
        }
        return true;
    }

    /** A wooden knock and a puff of sawdust off the board as a fish goes up (or comes down). */
    private static void thunk(Level level, BlockPos pos, float pitch, int dust) {
        level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.0F, pitch);
        level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.8F, pitch * 0.8F);
        if (level instanceof net.minecraft.server.level.ServerLevel server) {
            BlockState planks = net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS.defaultBlockState();
            Direction facing = level.getBlockState(pos).getValue(FACING);
            double x = pos.getX() + 0.5D - facing.getStepX() * 0.35D, z = pos.getZ() + 0.5D - facing.getStepZ() * 0.35D;
            server.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, planks),
                    x, pos.getY() + 0.5D, z, dust, 0.3D, 0.3D, 0.3D, 0.05D);
        }
    }

    // ------------------------------------------------------------------ comparator

    /** Comparator signal by the mounted fish's rarity: empty 0, common 3, uncommon 6, rare 10, legendary 15. */
    public static int signalFor(net.vg.fishingfrenzy.journal.JournalFish fish) {
        if (fish == null) return 0;
        return new int[]{3, 6, 10, 15}[Math.max(0, Math.min(3, fish.quality()))];
    }

    //? if >=1.21 {
    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }
    //? } else {
    /*@Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }
    *///? }

    //? if >=26.1 {
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return level.getBlockEntity(pos) instanceof TrophyPlaqueBlockEntity plaque ? signalFor(plaque.fish()) : 0;
    }
    //? } else if >=1.21 {
    /*@Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof TrophyPlaqueBlockEntity plaque ? signalFor(plaque.fish()) : 0;
    }
    *///? } else {
    /*@Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof TrophyPlaqueBlockEntity plaque ? signalFor(plaque.fish()) : 0;
    }
    *///? }

    //? if >=26.1 {
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return tryMount(level, pos, player, stack) ? InteractionResult.SUCCESS : InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return tryTakeDown(level, pos, player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }
    //? } else if >=1.21 {
    /*@Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return tryMount(level, pos, player, stack) ? ItemInteractionResult.sidedSuccess(level.isClientSide()) : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return tryTakeDown(level, pos, player) ? InteractionResult.sidedSuccess(level.isClientSide()) : InteractionResult.PASS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        dropFish(state, level, pos, newState);
        super.onRemove(state, level, pos, newState, moved);
    }
    *///? } else {
    /*@Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (tryMount(level, pos, player, player.getItemInHand(hand)) || (hand == InteractionHand.MAIN_HAND && tryTakeDown(level, pos, player))) {
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return InteractionResult.PASS;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        dropFish(state, level, pos, newState);
        super.onRemove(state, level, pos, newState, moved);
    }
    *///? }

    private static void dropFish(BlockState state, Level level, BlockPos pos, BlockState newState) {
        if (state.is(newState.getBlock())) return;
        if (level.getBlockEntity(pos) instanceof TrophyPlaqueBlockEntity plaque && !plaque.isEmpty()) {
            Block.popResource(level, pos, plaque.takeDown());
        }
    }
}
