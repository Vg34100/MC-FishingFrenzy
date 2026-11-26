package net.vg.fishingfrenzy.compat.emi;

//? if <26.1 {
/*import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.vg.fishingfrenzy.compat.jei.FishingFrenzyJeiPlugin;
import net.vg.fishingfrenzy.config.ModConfigs;
import net.vg.fishingfrenzy.item.fish.FishManager;
import net.vg.fishingfrenzy.item.fish.FishRegistry;
import net.vg.fishingfrenzy.registry.ModItems;

/^* EMI information pages, the same text as JEI's. EMI only exists up to 1.21.1. *^/
@EmiEntrypoint
public class FishingFrenzyEmiPlugin implements EmiPlugin {
    private static ResourceLocation id(String path) {
        //? if >=1.21 {
        return ResourceLocation.fromNamespaceAndPath("fishingfrenzy", path);
        //? } else {
        /^return new ResourceLocation("fishingfrenzy", path);
        ^///? }
    }

    @Override
    public void register(EmiRegistry registry) {
        for (FishRegistry fish : FishManager.FISH_REGISTRIES) {
            if (!ModConfigs.fishEnabled(fish.getFishName())) continue;
            List<EmiIngredient> stacks = new ArrayList<>();
            stacks.add(EmiStack.of(new ItemStack(fish.getFishRegistry().get())));
            if (fish.getBucketItemRegistry() != null) stacks.add(EmiStack.of(new ItemStack(fish.getBucketItemRegistry().get())));
            registry.addRecipe(new EmiInfoRecipe(stacks, FishingFrenzyJeiPlugin.info(fish), id("/info/" + fish.getFishName())));
        }
        registry.addRecipe(new EmiInfoRecipe(List.of(EmiStack.of(ModItems.RAW_FISH_FILLET.get()), EmiStack.of(ModItems.COOKED_FISH_FILLET.get())),
                List.of(Component.translatable("jei.fishingfrenzy.fillet")), id("/info/fish_fillet")));
    }
}
*///? } else {
/** EMI has no 26.x release; nothing to register. */
public class FishingFrenzyEmiPlugin {
}
//? }
