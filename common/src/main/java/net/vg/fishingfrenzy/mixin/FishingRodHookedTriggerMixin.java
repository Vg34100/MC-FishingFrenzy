package net.vg.fishingfrenzy.mixin;

import java.util.Collection;
//? if >=26.2 {
/*import net.minecraft.advancements.triggers.FishingRodHookedTrigger;
*///? } else if >=26.1 {
import net.minecraft.advancements.criterion.FishingRodHookedTrigger;
//? } else {
/*import net.minecraft.advancements.critereon.FishingRodHookedTrigger;
*///? }
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.vg.fishingfrenzy.journal.FishJournal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Every rod (vanilla and the mod's) fires this trigger with what it reeled in: record it in the journal. */
@Mixin(FishingRodHookedTrigger.class)
public class FishingRodHookedTriggerMixin {
    @Inject(method = "trigger", at = @At("HEAD"))
    private void fishingfrenzy$recordCatch(ServerPlayer player, ItemStack rod, FishingHook hook, Collection<ItemStack> items, CallbackInfo ci) {
        FishJournal.record(player, items);
        net.vg.fishingfrenzy.feel.CatchTrail.follow(hook, items);
    }
}
