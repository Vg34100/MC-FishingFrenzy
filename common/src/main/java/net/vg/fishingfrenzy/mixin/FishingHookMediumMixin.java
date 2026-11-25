package net.vg.fishingfrenzy.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.vg.fishingfrenzy.item.FishingMedium;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Lets Nether rods fish in lava and End rods fish the void, by showing the hook water there. */
@Mixin(FishingHook.class)
public abstract class FishingHookMediumMixin {
    @Redirect(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getFluidState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/FluidState;"))
    private FluidState fishingfrenzy$mediumFluid(Level level, BlockPos pos) {
        FluidState real = level.getFluidState(pos);
        FishingHook self = (FishingHook) (Object) this;
        var owner = self.getPlayerOwner();
        return FishingMedium.of(owner).fluidFor(level, pos, real, owner);
    }
}
