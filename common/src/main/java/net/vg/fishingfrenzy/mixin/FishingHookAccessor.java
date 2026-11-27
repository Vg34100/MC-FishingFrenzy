package net.vg.fishingfrenzy.mixin;

import net.minecraft.world.entity.projectile.FishingHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(FishingHook.class)
public interface FishingHookAccessor {
    //? if >=1.21 {
    //? } else {
    /*@Accessor("timeUntilLured")
    int fishingfrenzy$getTimeUntilLured();

    @Accessor("timeUntilLured")
    void fishingfrenzy$setTimeUntilLured(int ticks);

    *///? }
    @Accessor("nibble")
    int getNibble();
}
