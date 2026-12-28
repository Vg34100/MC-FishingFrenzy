package net.vg.fishingfrenzy.journal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.vg.fishingfrenzy.item.fish.FishManager;
import net.vg.fishingfrenzy.item.fish.FishRegistry;

/**
 * One fish the journal and trophy plaque know about: the four vanilla fish first, then the
 * mod's own. Vanilla fish bite in any water, so they have no rules and can't be switched off.
 */
public final class JournalFish {
    private final String name;
    private final Supplier<Item> item;
    private final int quality;
    private final int typicalLengthMm;
    private final FishRegistry mod;

    private JournalFish(String name, Supplier<Item> item, int quality, int typicalLengthMm, FishRegistry mod) {
        this.name = name;
        this.item = item;
        this.quality = quality;
        this.typicalLengthMm = typicalLengthMm;
        this.mod = mod;
    }

    private static List<JournalFish> all;

    /** Vanilla fish, then every mod fish, in the journal's order. */
    public static List<JournalFish> all() {
        if (all != null) return all;
        List<JournalFish> list = new ArrayList<>();
        list.add(new JournalFish("cod", () -> Items.COD, 0, 500, null));
        list.add(new JournalFish("salmon", () -> Items.SALMON, 0, 700, null));
        list.add(new JournalFish("pufferfish", () -> Items.PUFFERFISH, 0, 400, null));
        list.add(new JournalFish("tropical_fish", () -> Items.TROPICAL_FISH, 1, 300, null));
        for (FishRegistry fish : FishManager.FISH_REGISTRIES) {
            list.add(new JournalFish(fish.getFishName(), () -> fish.getFishRegistry().get(), fish.getQuality(),
                    Math.round(fish.getEntityWidth() * 1000), fish));
        }
        // Only keep the list once the mod's fish are in it.
        if (!FishManager.FISH_REGISTRIES.isEmpty()) all = Collections.unmodifiableList(list);
        return list;
    }

    public static JournalFish byName(String name) {
        for (JournalFish fish : all()) if (fish.name.equals(name)) return fish;
        return null;
    }

    public static JournalFish forItem(Item item) {
        for (JournalFish fish : all()) if (fish.item() == item) return fish;
        return null;
    }

    /** The fish an entity is (vanilla cod, salmon, pufferfish, tropical fish or a mod fish), or null. */
    public static JournalFish forEntity(net.minecraft.world.entity.EntityType<?> type) {
        var key = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type);
        if (key != null && key.getNamespace().equals("minecraft")) {
            JournalFish vanilla = byName(key.getPath());
            return vanilla != null && vanilla.vanilla() ? vanilla : null;
        }
        for (FishRegistry fish : FishManager.FISH_REGISTRIES) {
            if (fish.hasFishEntityType() && fish.getFishEntityTypeDirectly() == type) return of(fish);
        }
        return null;
    }

    public static JournalFish of(FishRegistry mod) {
        return byName(mod.getFishName());
    }

    /** Stat and plaque id, e.g. "cod" or "largemouth_bass". */
    public String name() {
        return name;
    }

    public Item item() {
        return item.get();
    }

    /** 0 common to 3 legendary. */
    public int quality() {
        return quality;
    }

    public int typicalLengthMm() {
        return typicalLengthMm;
    }

    /** The mod fish behind this entry, or null for a vanilla fish. */
    public FishRegistry mod() {
        return mod;
    }

    public boolean vanilla() {
        return mod == null;
    }
}
