package net.vg.fishingfrenzy.item.fish;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.vg.fishingfrenzy.config.ModConfigs;
import net.vg.fishingfrenzy.journal.FishJournal;

/**
 * Turns a rod's loot roll into the catch.
 * <p>
 * The fishing loot tables hold one "fish slot" entry (a cod or magma cream marked with
 * {@code fishingfrenzy_slot}) instead of a hand-written entry per fish. When the slot comes up, a
 * fish is picked from the ones whose {@link FishRules} allow it right here and now, by catch
 * weight. Weights add up against {@link #SLOT_WEIGHT}; the unused part rolls the table again, so a
 * fish with weight 15 next to vanilla's 100 points of fish is caught as often as a weight-15
 * loot entry would be.
 * <p>
 * Then the fish settings apply: switched-off fish are never caught, and the catch multiplier
 * makes Fishing Frenzy fish rarer (reroll a fish) or more common (reroll other loot).
 */
public final class FishCatchFilter {
    private static final int MAX_REROLLS = 8;
    /** Weight of the fish slot entry in the loot tables. */
    public static final int SLOT_WEIGHT = 500;
    public static final String SLOT_KEY = "fishingfrenzy_slot";
    private static final int MAX_SLOT_ROLLS = 64;

    private FishCatchFilter() {}

    /** Where the hook is, for picking fish by their rules. */
    public record Spot(ServerLevel level, Vec3 origin, float luck) {}

    private static boolean isFish(List<ItemStack> roll) {
        return roll.stream().anyMatch(stack -> FishJournal.fishFor(stack.getItem()) != null);
    }

    private static boolean allowed(List<ItemStack> roll, Spot spot) {
        return roll.stream().allMatch(stack -> {
            FishRegistry fish = FishJournal.fishFor(stack.getItem());
            if (fish == null) return true;
            return spot == null ? ModConfigs.fishEnabled(fish.getFishName()) : FishRules.of(fish, spot.level()).active(fish);
        });
    }

    // ------------------------------------------------------------------ fish slot

    public static boolean isSlot(ItemStack stack) {
        //? if >=1.21 {
        net.minecraft.world.item.component.CustomData data = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        CompoundTag tag = data == null ? null : data.copyTag();
        //? } else {
        /*CompoundTag tag = stack.getTag();
        *///? }
        return tag != null && tag.contains(SLOT_KEY);
    }

    /** Picks a fish for a slot, or null when the roll should be made again. */
    private static ItemStack pick(boolean lava, Spot spot, RandomSource random) {
        BlockPos pos = BlockPos.containing(spot.origin());
        List<FishRegistry> fish = new ArrayList<>();
        List<Integer> weights = new ArrayList<>();
        int total = 0;
        for (FishRegistry f : FishManager.FISH_REGISTRIES) {
            if (f.isLavaFish() != lava) continue;
            FishRules rules = FishRules.of(f, spot.level());
            if (!rules.bitesAt(f, spot.level(), pos, spot.origin().y)) continue;
            int w = Math.max(0, Mth.floor(rules.catchWeight + rules.catchQuality * spot.luck()));
            if (w == 0) continue;
            fish.add(f);
            weights.add(w);
            total += w;
        }
        int roll = random.nextInt(Math.max(SLOT_WEIGHT, total));
        for (int i = 0; i < fish.size(); i++) {
            roll -= weights.get(i);
            if (roll < 0) return new ItemStack(fish.get(i).getFishRegistry().get());
        }
        return null;
    }

    /** Replaces the fish slot in a roll with a fish, rolling again as the slot weights say. */
    private static List<ItemStack> resolve(List<ItemStack> roll, Supplier<List<ItemStack>> raw, Spot spot, RandomSource random) {
        boolean needFish = false;
        for (int attempt = 0; attempt < MAX_SLOT_ROLLS; attempt++) {
            int slot = -1;
            for (int i = 0; i < roll.size(); i++) {
                if (isSlot(roll.get(i))) { slot = i; break; }
            }
            if (slot < 0) {
                // After an unused water slot, only a vanilla fish may take its place: junk and
                // treasure keep their own odds.
                if (!needFish || roll.stream().anyMatch(s -> s.is(ItemTags.FISHES))) return roll;
            } else {
                boolean lava = roll.get(slot).is(Items.MAGMA_CREAM);
                ItemStack fish = pick(lava, spot, random);
                if (fish != null) {
                    List<ItemStack> out = new ArrayList<>(roll);
                    fish.setCount(roll.get(slot).getCount());
                    out.set(slot, fish);
                    return out;
                }
                needFish |= !lava;
            }
            roll = raw.get();
        }
        List<ItemStack> out = new ArrayList<>(roll);
        out.removeIf(FishCatchFilter::isSlot);
        return out;
    }

    // ------------------------------------------------------------------ settings

    /** A rod catch: fills the fish slot, then applies the fish settings. */
    public static List<ItemStack> filter(List<ItemStack> first, Supplier<List<ItemStack>> raw, RandomSource random, Spot spot) {
        Supplier<List<ItemStack>> reroll = () -> resolve(raw.get(), raw, spot, random);
        return applySettings(resolve(first, raw, spot, random), reroll, random, spot);
    }

    /** @param reroll rolls the same loot table again */
    public static List<ItemStack> filter(List<ItemStack> first, Supplier<List<ItemStack>> reroll, RandomSource random) {
        return applySettings(first, reroll, random, null);
    }

    private static List<ItemStack> applySettings(List<ItemStack> first, Supplier<List<ItemStack>> reroll, RandomSource random, Spot spot) {
        double multiplier = ModConfigs.CATCH_MULTIPLIER;
        List<ItemStack> roll = first;
        int tries = 0;
        // Fewer fish: a fish only stays with probability = multiplier; otherwise roll again.
        while (!allowed(roll, spot) || (multiplier < 1 && isFish(roll) && random.nextDouble() >= multiplier)) {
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
            if (isFish(again) && allowed(again, spot)) roll = again;
            extra -= 1;
        }
        return roll;
    }
}
