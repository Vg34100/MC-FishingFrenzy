package net.vg.fishingfrenzy.journal;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.vg.fishingfrenzy.item.fish.FishRegistry;

/** The "where and when" text for a fish, shared by the Fish Journal and recipe viewers. */
public final class FishHints {
    private FishHints() {}

    private static Component hint(String key, Object... args) {
        return Component.translatable("journal.fishingfrenzy.hint." + key, args);
    }

    /** Where and when a fish bites, as shown in the Fish Journal and in JEI. */
    public static List<Component> lines(FishRegistry entry) {
        List<Component> out = new ArrayList<>();
        List<ResourceKey<Biome>> biomes = entry.getBiomes();
        if (biomes.isEmpty()) {
            out.add(hint("anywhere"));
        } else {
            List<Component> names = new ArrayList<>();
            for (int i = 0; i < Math.min(3, biomes.size()); i++) {
                //? if >=26.1 {
                var id = biomes.get(i).identifier();
                //? } else {
                /*var id = biomes.get(i).location();
                *///? }
                names.add(Component.translatable("biome." + id.getNamespace() + "." + id.getPath()));
            }
            Component list = names.get(0);
            for (int i = 1; i < names.size(); i++) {
                list = Component.translatable("journal.fishingfrenzy.list", list, names.get(i));
            }
            out.add(biomes.size() > names.size() ? hint("biomes_more", list, biomes.size() - names.size()) : hint("biomes", list));
        }
        int min = entry.getMinTime(), max = entry.getMaxTime();
        if (!(min <= 0 && max >= 24000)) {
            if (min > max) out.add(hint("dawn"));
            else if (max <= 12500) out.add(hint("day"));
            else if (min >= 11000 && min < 12500 && max <= 14500) out.add(hint("dusk"));
            else if (min >= 12000) out.add(hint("night"));
            else if (min >= 11000) out.add(hint("dusk_night"));
        }
        if (entry.isWeatherDependent()) {
            out.add(hint(entry.isThundering() ? "thunder" : entry.isRaining() ? "rain" : "clear"));
        }
        if (!entry.getYRange().matches(63)) {
            out.add(hint(entry.getYRange().matches(-50) && !entry.getYRange().matches(0) ? "deep" : "caves"));
        }
        String extra = "journal.fishingfrenzy.hint.extra." + entry.getFishName();
        if (Language.getInstance().has(extra)) {
            out.add(Component.translatable(extra));
        }
        return out;
    }
}
