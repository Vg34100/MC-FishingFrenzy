package net.vg.fishingfrenzy.playtest;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.vg.playtest.Playtest;

/** Opens EMI's or REI's recipe page for an item (test only; reflection so it builds without them). */
public final class ViewerHooks {
    private ViewerHooks() {}

    private static ItemStack stack(String id) {
        for (Item i : BuiltInRegistries.ITEM) if (BuiltInRegistries.ITEM.getKey(i).toString().equals(id.trim())) return new ItemStack(i);
        throw new IllegalArgumentException(id);
    }

    /** client ...#emi ITEM_ID */
    public static void emi(Minecraft mc, String args) throws ReflectiveOperationException {
        Class<?> emiStack = Class.forName("dev.emi.emi.api.stack.EmiStack");
        Object s = emiStack.getMethod("of", ItemStack.class).invoke(null, stack(args));
        Class<?> ingredient = Class.forName("dev.emi.emi.api.stack.EmiIngredient");
        Class.forName("dev.emi.emi.api.EmiApi").getMethod("displayRecipes", ingredient).invoke(null, s);
        Playtest.note("EMI showing " + args.trim());
    }

    /** client ...#rei ITEM_ID */
    public static void rei(Minecraft mc, String args) throws ReflectiveOperationException {
        Class<?> entryStacks = Class.forName("me.shedaniel.rei.api.common.util.EntryStacks");
        Object s = entryStacks.getMethod("of", ItemStack.class).invoke(null, stack(args));
        Class<?> builderType = Class.forName("me.shedaniel.rei.api.client.view.ViewSearchBuilder");
        Object builder = builderType.getMethod("builder").invoke(null);
        Class<?> entryStack = Class.forName("me.shedaniel.rei.api.common.entry.EntryStack");
        builder = builderType.getMethod("addRecipesFor", entryStack).invoke(builder, s);
        // Open on the information page rather than whichever category REI lists first.
        Object info = Class.forName("me.shedaniel.rei.plugin.common.BuiltinPlugin").getField("INFO").get(null);
        Class<?> categoryId = Class.forName("me.shedaniel.rei.api.common.category.CategoryIdentifier");
        builder = builderType.getMethod("setPreferredOpenedCategory", categoryId).invoke(builder, info);
        Object opened = builderType.getMethod("open").invoke(builder);
        Playtest.note("REI showing " + args.trim() + " opened=" + opened);
    }
}
