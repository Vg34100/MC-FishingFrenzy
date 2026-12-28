package net.vg.fishingfrenzy.entity;

import java.util.List;
import net.minecraft.world.item.ItemStack;

/**
 * Every fishing hook (vanilla's and the mod's) rolls its catch the moment a fish bites, so the
 * bite can already sound and look like what is on the line. Reeling in then hands over that
 * same catch instead of rolling again.
 */
public interface HookedCatch {
    /** What is on the line right now, or null when nothing bites. */
    List<ItemStack> fishingfrenzy$onLine();

    /** Hands over what is on the line (null when nothing was rolled) and clears it. */
    List<ItemStack> fishingfrenzy$takeCatch();
}
