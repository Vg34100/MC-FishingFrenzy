package net.vg.fishingfrenzy.mixin;

import net.minecraft.world.item.ItemStack;
//? if >=26.1 {
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.feline.Ocelot;
//? } else {
/*import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Ocelot;
*///? }
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Cats and ocelots take Fishing Frenzy's raw fish for taming and breeding. From 1.21 on that is
 * just the #minecraft:cat_food / #minecraft:ocelot_food tags this mod adds to; 1.20.1 hardcodes
 * cod and salmon, so there the same tag files are read here. (1.20.1 cats still only follow
 * cod and salmon, their tempt goal is separate.)
 */
@Mixin({Cat.class, Ocelot.class})
public abstract class CatFoodMixin {
    @Inject(method = "isFood", at = @At("HEAD"), cancellable = true)
    private void fishingfrenzy$modFish(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        //? if <1.21 {
        /*String tag = ((Object) this) instanceof Ocelot ? "ocelot_food" : "cat_food";
        if (stack.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,
                new net.minecraft.resources.ResourceLocation("minecraft", tag)))) {
            cir.setReturnValue(true);
        }
        *///? }
    }
}
