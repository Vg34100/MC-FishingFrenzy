package net.vg.fishingfrenzy.playtest;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.vg.fishingfrenzy.compat.jei.FishingFrenzyJeiPlugin;
import net.vg.playtest.Playtest;

/** Opens JEI's page for an item (test only; needs JEI in the run). */
public final class JeiHooks {
    private JeiHooks() {}

    /** client ...#show ITEM_ID */
    public static void show(Minecraft mc, String args) {
        var runtime = FishingFrenzyJeiPlugin.runtime;
        if (runtime == null) { Playtest.note("JEI no runtime"); return; }
        Item item = null;
        for (Item i : BuiltInRegistries.ITEM) if (BuiltInRegistries.ITEM.getKey(i).toString().equals(args.trim())) item = i;
        var focus = runtime.getJeiHelpers().getFocusFactory().createFocus(RecipeIngredientRole.OUTPUT, VanillaTypes.ITEM_STACK, new ItemStack(item));
        runtime.getRecipesGui().show(focus);
        Playtest.note("JEI showing " + args.trim());
    }
}
