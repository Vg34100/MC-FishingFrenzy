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
 * cod and salmon, so there the same tag files are read here, for isFood and for the tempt goal
 * (following the player, and the ocelot's trust check, which needs the tempt goal running).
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

    //? if <1.21 {
    /*// 1.20.1 cats and ocelots only follow (and ocelots only start trusting) a player holding cod or
    // salmon, from a hardcoded tempt ingredient. Widen it to the same tag files. require = 0 because
    // each handler matches only one of the two target classes.
    @org.spongepowered.asm.mixin.injection.Redirect(method = "registerGoals", require = 0, at = @At(value = "FIELD", opcode = org.objectweb.asm.Opcodes.GETSTATIC,
            target = "Lnet/minecraft/world/entity/animal/Cat;TEMPT_INGREDIENT:Lnet/minecraft/world/item/crafting/Ingredient;"))
    private net.minecraft.world.item.crafting.Ingredient fishingfrenzy$catTempt() {
        return fishingfrenzy$tempt("cat_food");
    }

    @org.spongepowered.asm.mixin.injection.Redirect(method = "registerGoals", require = 0, at = @At(value = "FIELD", opcode = org.objectweb.asm.Opcodes.GETSTATIC,
            target = "Lnet/minecraft/world/entity/animal/Ocelot;TEMPT_INGREDIENT:Lnet/minecraft/world/item/crafting/Ingredient;"))
    private net.minecraft.world.item.crafting.Ingredient fishingfrenzy$ocelotTempt() {
        return fishingfrenzy$tempt("ocelot_food");
    }

    @org.spongepowered.asm.mixin.Unique
    private static net.minecraft.world.item.crafting.Ingredient fishingfrenzy$tempt(String tag) {
        // Built per mob as it spawns, when tags are already loaded.
        net.minecraft.tags.TagKey<net.minecraft.world.item.Item> key = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,
                new net.minecraft.resources.ResourceLocation("minecraft", tag));
        java.util.stream.Stream<ItemStack> fromTag = java.util.stream.StreamSupport.stream(
                net.minecraft.core.registries.BuiltInRegistries.ITEM.getTagOrEmpty(key).spliterator(), false).map(h -> new ItemStack(h.value()));
        return net.minecraft.world.item.crafting.Ingredient.of(java.util.stream.Stream.concat(
                java.util.stream.Stream.of(new ItemStack(net.minecraft.world.item.Items.COD), new ItemStack(net.minecraft.world.item.Items.SALMON)), fromTag));
    }
    *///? }
}
