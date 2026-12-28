package net.vg.fishingfrenzy.compat.rei;

//? if fabric || forge || <26.1 || >=26.1.2 {
import java.util.ArrayList;
import java.util.List;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.plugin.client.BuiltinClientPlugin;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.vg.fishingfrenzy.config.ModConfigs;
import net.vg.fishingfrenzy.item.fish.FishManager;
import net.vg.fishingfrenzy.item.fish.FishRegistry;
import net.vg.fishingfrenzy.registry.ModItems;

/** REI information pages, the same text as JEI's. */
//? if !fabric {
/*@me.shedaniel.rei.forge.REIPluginClient
*///? }
public class FishingFrenzyReiPlugin implements REIClientPlugin {
    @Override
    public void registerDisplays(DisplayRegistry registry) {
        for (net.vg.fishingfrenzy.journal.JournalFish fish : net.vg.fishingfrenzy.journal.JournalFish.all()) {
            if (!net.vg.fishingfrenzy.journal.FishHints.shown(fish)) continue;
            List<ItemStack> stacks = new ArrayList<>();
            stacks.add(new ItemStack(fish.item()));
            if (fish.mod() != null && fish.mod().getBucketItemRegistry() != null) stacks.add(new ItemStack(fish.mod().getBucketItemRegistry().get()));
            List<Component> lines = net.vg.fishingfrenzy.journal.FishHints.viewerInfo(fish);
            BuiltinClientPlugin.getInstance().registerInformation(EntryIngredients.ofItemStacks(stacks),
                    new ItemStack(fish.item()).getHoverName(), list -> { list.addAll(lines); return list; });
        }
        BuiltinClientPlugin.getInstance().registerInformation(
                EntryIngredients.ofItemStacks(List.of(new ItemStack(ModItems.RAW_FISH_FILLET.get()), new ItemStack(ModItems.COOKED_FISH_FILLET.get()))),
                Component.translatable("item.fishingfrenzy.raw_fish_fillet"),
                list -> { list.add(Component.translatable("jei.fishingfrenzy.fillet")); return list; });
    }
}
//? } else {
/*/^* REI has no release for this NeoForge version; nothing to register. *^/
public class FishingFrenzyReiPlugin {
}
*///? }
