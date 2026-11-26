package net.vg.fishingfrenzy.entity.mob;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
//? if >=26.1 {
import net.minecraft.world.entity.EntitySpawnReason;
//? } else {
/*import net.minecraft.world.entity.MobSpawnType;
*///? }
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
//? if >=26.1 {
import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;
//? } else {
/*import net.minecraft.world.entity.animal.AbstractSchoolingFish;
*///? }
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
//? if >=26.1 {
import net.minecraft.world.level.gamerules.GameRules;
//? } else {
/*import net.minecraft.world.level.GameRules;
*///? }
import net.minecraft.world.level.Level;
import net.vg.fishingfrenzy.entity.goal.BreedableSchoolFishMateGoal;
import net.vg.fishingfrenzy.entity.goal.LavaSwimGoal;
//? if >=26.2 {
/*import net.minecraft.advancements.triggers.CriteriaTriggers;
*///? } else {
import net.minecraft.advancements.CriteriaTriggers;
//? }
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemUtils;
import net.vg.fishingfrenzy.item.fish.FishRegistry;

import java.util.Optional;

public class CustomBreedableSchoolingFishEntity extends BreedableSchoolingFishEntity {
    private FishRegistry fishRegistry;

    private final AnimationState idleAnimationState = new AnimationState();
    private int idleAnimationTimeout = 0;

    public CustomBreedableSchoolingFishEntity(EntityType<? extends BreedableSchoolingFishEntity> entityType, Level level, FishRegistry fishRegistry) {
        super(entityType, level);
        this.fishRegistry = fishRegistry;
        this.registerCustomGoals();
    }

    private void registerCustomGoals() {
        //? if >=1.21 {
        this.goalSelector.addGoal(2, new TemptGoal(this, 1.250, arg -> arg.is(fishRegistry.getBreedingItem()), false));
        //? } else {
        /*this.goalSelector.addGoal(2, new TemptGoal(this, 1.250, net.minecraft.world.item.crafting.Ingredient.of(fishRegistry.getBreedingItem()), false));
        *///? }
        this.goalSelector.addGoal(1, new BreedableSchoolFishMateGoal(this, 1.0));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 4f));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, false));
        if (fishRegistry.isLavaFish()) {
            this.goalSelector.addGoal(3, new LavaSwimGoal(this));
        }

        if (fishRegistry.shouldAttack()) {
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, false, false));
        }
    }

    private boolean livesInLava() {
        return fishRegistry != null && fishRegistry.isLavaFish();
    }

    /** Lava fish treat lava the way other fish treat water: they swim, breathe and stay upright in it, and flop in water. */
    @Override
    public boolean isInWater() {
        return livesInLava() ? this.isInLava() : super.isInWater();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (livesInLava()) {
            ItemStack held = player.getItemInHand(hand);
            if (held.is(Items.WATER_BUCKET)) {
                return InteractionResult.PASS;
            }
            if (held.is(Items.LAVA_BUCKET) && this.isAlive()) {
                this.playSound(SoundEvents.BUCKET_FILL_LAVA, 1.0F, 1.0F);
                ItemStack bucket = this.getBucketItemStack();
                this.saveToBucketTag(bucket);
                player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, bucket, false));
                if (player instanceof ServerPlayer serverPlayer) {
                    CriteriaTriggers.FILLED_BUCKET.trigger(serverPlayer, bucket);
                }
                this.discard();
                return InteractionResult.SUCCESS;
            }
        }
        return super.mobInteract(player, hand);
    }

    public void setFishRegistry(FishRegistry fishRegistry) {
        this.fishRegistry = fishRegistry;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
    }

    @Override
    //? if >=26.1 {
    protected void dropFromLootTable(ServerLevel serverLevel, DamageSource damageSource, boolean bl) {
        super.dropFromLootTable(serverLevel, damageSource, bl);
        this.spawnAtLocation(serverLevel, fishRegistry.getFishName().equals("cobblestone_fish")
    //? } else {
    /*protected void dropFromLootTable(DamageSource damageSource, boolean bl) {
        super.dropFromLootTable(damageSource, bl);
        this.spawnAtLocation(fishRegistry.getFishName().equals("cobblestone_fish")
    *///? }
                ? Items.COBBLESTONE
                : fishRegistry.getFishRegistry().get());

        for (Item item : fishRegistry.getAdditionalDrops()) {
            //? if >=26.1 {
            this.spawnAtLocation(serverLevel, item);
            //? } else {
            /*this.spawnAtLocation(item);
            *///? }
        }
    }

    //? if >=1.21 {
    //? } else {
/*
    @Override
    public void playSound(SoundEvent sound, float volume, float pitch) {
        if (sound != null) super.playSound(sound, volume, pitch);
    }
    *///? }

    @Override
    protected SoundEvent getFlopSound() {
        return null;
    }

    @Override
    public ItemStack getBucketItemStack() {
        if (fishRegistry != null && fishRegistry.getBucketItemRegistry() != null) {
            return new ItemStack(fishRegistry.getBucketItemRegistry().get());
        }
        return new ItemStack(Items.WATER_BUCKET);
    }

    private void setupAnimationStates() {
        if (this.idleAnimationTimeout <= 0) {
            this.idleAnimationTimeout = RandomSource.create().nextInt(40) + 80;
            this.idleAnimationState.start(this.tickCount);
        } else {
            --this.idleAnimationTimeout;
        }
    }

    @Override
    protected void updateWalkAnimation(float f) {
        float g = this.getPose() == Pose.SWIMMING ? Math.min(f * 6.0f, 1.0f) : 0.0f;
        //? if >=26.1 {
        this.walkAnimation.update(f, 0.2f, 1.0f);
        //? } else {
        /*this.walkAnimation.update(f, 0.2f);
        *///? }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            setupAnimationStates();
        }
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack.is(fishRegistry.getBreedingItem());
    }

    @Override
    public BreedableSchoolingFishEntity createChild(ServerLevel level, BreedableSchoolingFishEntity entity) {
        //? if >=26.1 {
        CustomBreedableSchoolingFishEntity baby = (CustomBreedableSchoolingFishEntity) this.getType().create(level, EntitySpawnReason.BREEDING);
        //? } else {
        /*CustomBreedableSchoolingFishEntity baby = (CustomBreedableSchoolingFishEntity) this.getType().create(level);
        *///? }
        if (baby != null) {
            baby.setBaby(true);
        }
        return baby;
    }

    @Override
    public void breed(ServerLevel level, BreedableSchoolingFishEntity other) {
        BreedableSchoolingFishEntity baby = this.createChild(level, other);
        if (baby != null) {
            baby.setBaby(true);
            //? if >=26.1 {
            baby.snapTo(this.getX(), this.getY(), this.getZ(), 0.0F, 0.0F);
            //? } else {
            /*baby.moveTo(this.getX(), this.getY(), this.getZ(), 0.0F, 0.0F);
            *///? }
            this.breed(level, other, baby);
            level.addFreshEntityWithPassengers(baby);
        }
    }

    @Override
    public void breed(ServerLevel level, BreedableSchoolingFishEntity other, BreedableSchoolingFishEntity baby) {
        if (baby != null) {
            Optional.ofNullable(this.getLovingPlayer()).or(() -> Optional.ofNullable(other.getLovingPlayer())).ifPresent(player -> {
                player.awardStat(Stats.ANIMALS_BRED);
            });
            this.setBreedingAge(6000);
            other.setBreedingAge(6000);
            this.resetLoveTicks();
            other.resetLoveTicks();
            this.level().broadcastEntityEvent(this, (byte)18);
            //? if >=26.1 {
            if (level.getGameRules().get(GameRules.MOB_DROPS)) {
            //? } else {
            /*if (level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
            *///? }
                level.addFreshEntity(new ExperienceOrb(level, this.getX(), this.getY(), this.getZ(), RandomSource.create().nextInt(7) + 1));
            }
        }
    }
}
