package net.vg.fishingfrenzy.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
//? if >=26.1 {
import net.minecraft.world.entity.animal.feline.Cat;
//? } else {
/*import net.minecraft.world.entity.animal.Cat;
*///? }
import net.vg.fishingfrenzy.journal.FishJournal;
import net.vg.fishingfrenzy.journal.JournalFish;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** "Cat Person": a stray cat tamed with one of this mod's fish. */
@Mixin(Cat.class)
public abstract class CatTameMixin {
    @Unique private boolean fishingfrenzy$tamingWithModFish;

    @Inject(method = "mobInteract", at = @At("HEAD"))
    private void fishingfrenzy$before(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        Cat cat = (Cat) (Object) this;
        ItemStack held = player.getItemInHand(hand);
        JournalFish fish = JournalFish.forItem(held.getItem());
        fishingfrenzy$tamingWithModFish = !cat.isTame() && fish != null && !fish.vanilla();
    }

    @Inject(method = "mobInteract", at = @At("RETURN"))
    private void fishingfrenzy$after(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (fishingfrenzy$tamingWithModFish && ((Cat) (Object) this).isTame() && player instanceof ServerPlayer angler) {
            FishJournal.award(angler, "husbandry/cat_person");
        }
        fishingfrenzy$tamingWithModFish = false;
    }
}
