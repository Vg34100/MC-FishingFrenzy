package net.vg.fishingfrenzy.compat.jei;

import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//? } else {
/*import net.minecraft.resources.ResourceLocation;
*///? }
import net.minecraft.world.item.ItemStack;
import net.vg.fishingfrenzy.config.ModConfigs;
import net.vg.fishingfrenzy.item.fish.FishManager;
import net.vg.fishingfrenzy.item.fish.FishRegistry;
import net.vg.fishingfrenzy.journal.FishHints;
import net.vg.fishingfrenzy.registry.ModItems;

/** JEI information pages: where and when each fish bites (the Fish Journal's text), and how fillets are made. */
@JeiPlugin
public class FishingFrenzyJeiPlugin implements IModPlugin {
    /** Set once JEI is running; lets tests open a page. */
    public static IJeiRuntime runtime;

    @Override
    //? if >=26.1 {
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath("fishingfrenzy", "jei");
    }
    //? } else if >=1.21 {
    /*public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath("fishingfrenzy", "jei");
    }
    *///? } else {
    /*public ResourceLocation getPluginUid() {
        return new ResourceLocation("fishingfrenzy", "jei");
    }
    *///? }

    /** The info text for one fish: rarity, then the journal's where-and-when lines. */
    public static List<Component> info(FishRegistry fish) {
        List<Component> out = new ArrayList<>();
        int quality = Math.max(0, Math.min(3, fish.getQuality()));
        out.add(Component.translatable("journal.fishingfrenzy.rarity." + quality).withStyle(ChatFormatting.BOLD));
        out.add(Component.translatable("journal.fishingfrenzy.where").withStyle(ChatFormatting.DARK_RED));
        for (Component line : FishHints.lines(fish)) {
            out.add(Component.literal("- ").append(line));
        }
        return out;
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        for (FishRegistry fish : FishManager.FISH_REGISTRIES) {
            if (!ModConfigs.fishEnabled(fish.getFishName())) continue;
            List<ItemStack> stacks = new ArrayList<>();
            stacks.add(new ItemStack(fish.getFishRegistry().get()));
            if (fish.getBucketItemRegistry() != null) stacks.add(new ItemStack(fish.getBucketItemRegistry().get()));
            registration.addItemStackInfo(stacks, info(fish).toArray(new Component[0]));
        }
        registration.addItemStackInfo(List.of(new ItemStack(ModItems.RAW_FISH_FILLET.get()), new ItemStack(ModItems.COOKED_FISH_FILLET.get())),
                Component.translatable("jei.fishingfrenzy.fillet"));
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
    }
}
