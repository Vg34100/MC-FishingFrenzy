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
 * Fish are not hand-written loot entries. Each fish's {@code catch_weight} (its rules,
 * {@code data/fishingfrenzy/fish_rules/<fish>.json}) is the only number that sets how often it
 * bites. The loot tables just hold a "fish slot" marker (a cod or magma cream with
 * {@code fishingfrenzy_slot} custom data), and this class turns the marker into a fish picked
 * from the ones whose {@link FishRules} allow it right here and now.
 * <ul>
 * <li><b>Water (vanilla's table):</b> {@link net.vg.fishingfrenzy.loot.FishingLootModifier} adds a
 * pool to vanilla's {@code gameplay/fishing/fish} that rolls a marker ({@link #BESIDE_SLOT}) next
 * to the fish vanilla rolled. With the fish that may bite here weighing {@code T} in total, a
 * Fishing Frenzy fish replaces the vanilla fish {@code T / (100 + T)} of the time, picked by
 * weight: the same odds as if each fish were a loot entry next to vanilla's 100 points of fish.
 * Vanilla's file stays untouched, so other mods' and datapacks' edits to it keep working.</li>
 * <li><b>Lava and the void (the mod's own tables):</b> the marker is an entry inside the pool
 * ({@code 1b}) with weight {@link #SLOT_WEIGHT}. Weights add up against it; the unused part rolls
 * the table again.</li>
 * </ul>
 * Then the fish settings apply: switched-off fish are never caught, and the catch multiplier
 * makes Fishing Frenzy fish rarer (reroll a fish) or more common (reroll other loot).
 */
public final class FishCatchFilter {
    private static final int MAX_REROLLS = 8;
    /** Weight of the fish slot entry in the loot tables. */
    public static final int SLOT_WEIGHT = 500;
    public static final String SLOT_KEY = "fishingfrenzy_slot";
    /** Marker value of the extra pool added to vanilla's fish table: it sits next to the fish vanilla rolled. */
    public static final byte BESIDE_SLOT = 2;
    /** Total weight of vanilla's fish entries (cod 60, salmon 25, pufferfish 13, tropical fish 2). */
    public static final int VANILLA_FISH_WEIGHT = 100;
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
        return slotTag(stack) != null;
    }

    private static CompoundTag slotTag(ItemStack stack) {
        //? if >=1.21 {
        net.minecraft.world.item.component.CustomData data = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        CompoundTag tag = data == null ? null : data.copyTag();
        //? } else {
        /*CompoundTag tag = stack.getTag();
        *///? }
        return tag != null && tag.contains(SLOT_KEY) ? tag : null;
    }

    private static boolean isBesideSlot(ItemStack stack) {
        CompoundTag tag = slotTag(stack);
        if (tag == null) return false;
        //? if >=26.1 {
        return tag.getByteOr(SLOT_KEY, (byte) 0) == BESIDE_SLOT;
        //? } else {
        /*return tag.getByte(SLOT_KEY) == BESIDE_SLOT;
        *///? }
    }

    /** A water fish that bites here, picked by catch weight, or null when vanilla's fish stays. */
    private static ItemStack pickBeside(Spot spot, RandomSource random) {
        BlockPos pos = BlockPos.containing(spot.origin());
        List<FishRegistry> fish = new ArrayList<>();
        List<Integer> weights = new ArrayList<>();
        int total = 0;
        for (FishRegistry f : FishManager.FISH_REGISTRIES) {
            if (f.isLavaFish()) continue;
            FishRules rules = FishRules.of(f, spot.level());
            if (!rules.bitesAt(f, spot.level(), pos, spot.origin().y)) continue;
            int w = Math.max(0, Mth.floor(rules.catchWeight + rules.catchQuality * spot.luck()));
            if (w == 0) continue;
            fish.add(f);
            weights.add(w);
            total += w;
        }
        // A Fishing Frenzy fish takes the vanilla fish's place total / (100 + total) of the time.
        int roll = random.nextInt(VANILLA_FISH_WEIGHT + total);
        for (int i = 0; i < fish.size(); i++) {
            roll -= weights.get(i);
            if (roll < 0) return new ItemStack(fish.get(i).getFishRegistry().get());
        }
        return null;
    }

    /** Vanilla's fish table rolled a fish and the marker next to it: maybe swap the fish for one of ours. */
    private static List<ItemStack> resolveBeside(List<ItemStack> roll, int slot, Spot spot, RandomSource random) {
        List<ItemStack> out = new ArrayList<>(roll);
        out.remove(slot);
        ItemStack fish = spot == null ? null : pickBeside(spot, random);
        if (fish == null) return out;
        for (int i = 0; i < out.size(); i++) {
            if (out.get(i).is(ItemTags.FISHES)) {
                fish.setCount(out.get(i).getCount());
                out.set(i, fish);
                return out;
            }
        }
        // Someone emptied vanilla's fish pool: the marker alone still stands for a fish.
        out.add(fish);
        return out;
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
            } else if (isBesideSlot(roll.get(slot))) {
                return resolveBeside(roll, slot, spot, random);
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
