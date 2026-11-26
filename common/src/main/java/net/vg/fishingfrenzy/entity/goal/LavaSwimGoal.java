package net.vg.fishingfrenzy.entity.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Vanilla fish find their way with water-only pathfinding, which treats lava as a wall. Lava fish
 * instead pick a nearby lava block and steer straight at it. Some trips end just under the surface,
 * so their fins show above the lava and players can spot them.
 */
public class LavaSwimGoal extends Goal {
    private final PathfinderMob fish;
    private Vec3 target;
    private int timer;

    public LavaSwimGoal(PathfinderMob fish) {
        this.fish = fish;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return this.fish.isInLava();
    }

    @Override
    public boolean canContinueToUse() {
        return this.fish.isInLava();
    }

    @Override
    public void stop() {
        this.target = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (this.target == null || --this.timer <= 0 || this.fish.position().distanceToSqr(this.target) < 0.5) {
            this.pickTarget();
        }
        if (this.target == null) {
            return;
        }
        Vec3 delta = this.target.subtract(this.fish.position());
        double length = delta.length();
        if (length < 1.0E-3) {
            return;
        }
        // Vanilla fish slowly sink while they have no attack target; cancel that so they hold depth.
        this.fish.setDeltaMovement(this.fish.getDeltaMovement().add(delta.x * 0.014 / length, delta.y * 0.014 / length + 0.005, delta.z * 0.014 / length));
        float yaw = (float) (Mth.atan2(delta.z, delta.x) * 57.2957763671875) - 90.0F;
        this.fish.setYRot(Mth.approachDegrees(this.fish.getYRot(), yaw, 12.0F));
        this.fish.yBodyRot = this.fish.getYRot();
        this.fish.yHeadRot = this.fish.getYRot();
    }

    private void pickTarget() {
        RandomSource random = this.fish.getRandom();
        BlockPos origin = this.fish.blockPosition();
        for (int attempt = 0; attempt < 12; attempt++) {
            BlockPos pos = origin.offset(random.nextInt(13) - 6, random.nextInt(5) - 2, random.nextInt(13) - 6);
            if (this.fish.level().getFluidState(pos).is(FluidTags.LAVA)) {
                this.target = Vec3.atCenterOf(pos);
                if (random.nextFloat() < 0.75F) {
                    BlockPos top = pos;
                    for (int up = 0; up < 4 && this.fish.level().getFluidState(top.above()).is(FluidTags.LAVA); up++) {
                        top = top.above();
                    }
                    if (!this.fish.level().getFluidState(top.above()).is(FluidTags.LAVA)) {
                        this.target = new Vec3(top.getX() + 0.5, top.getY() + 0.78, top.getZ() + 0.5);
                    }
                }
                this.timer = 80 + random.nextInt(60);
                return;
            }
        }
        this.target = null;
        this.timer = 20;
    }
}
