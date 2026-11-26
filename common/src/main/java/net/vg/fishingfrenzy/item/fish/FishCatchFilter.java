package net.vg.fishingfrenzy.item.fish;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.vg.fishingfrenzy.config.ModConfigs;
import net.vg.fishingfrenzy.journal.FishJournal;

/**
 * Applies the fish settings to a rod catch: switched-off fish are never caught, and the catch
 * multiplier makes Fishing Frenzy fish rarer (reroll a fish) or more common (reroll other loot).
 */
public final class FishCatchFilter {
    private static final int MAX_REROLLS = 8;

    private FishCatchFilter() {}

    private static boolean isFish(List<ItemStack> roll) {
        return roll.stream().anyMatch(stack -> FishJournal.fishFor(stack.getItem()) != null);
    }

    private static boolean allowed(List<ItemStack> roll) {
        return roll.stream().allMatch(stack -> {
            FishRegistry fish = FishJournal.fishFor(stack.getItem());
            return fish == null || ModConfigs.fishEnabled(fish.getFishName());
        });
    }

    /** @param reroll rolls the same loot table again */
    public static List<ItemStack> filter(List<ItemStack> first, Supplier<List<ItemStack>> reroll, RandomSource random) {
        double multiplier = ModConfigs.CATCH_MULTIPLIER;
        List<ItemStack> roll = first;
        int tries = 0;
        // Fewer fish: a fish only stays with probability = multiplier; otherwise roll again.
        while (!allowed(roll) || (multiplier < 1 && isFish(roll) && random.nextDouble() >= multiplier)) {
            if (tries++ >= MAX_REROLLS) {
                return new ArrayList<>();   // nothing on the line this time
            }
            roll = reroll.get();
        }
        // More fish: other loot gets up to (multiplier - 1) extra chances to turn into a fish.
        double extra = multiplier - 1;
        while (extra > 0 && !isFish(roll) && tries < MAX_REROLLS) {
            if (extra < 1 && random.nextDouble() >= extra) break;
            List<ItemStack> again = reroll.get();
            tries++;
            if (isFish(again) && allowed(again)) roll = again;
            extra -= 1;
        }
        return roll;
    }
}
