package net.vg.fishingfrenzy.journal;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.vg.fishingfrenzy.item.fish.FishRegistry;
import net.vg.fishingfrenzy.item.fish.FishRules;

/** The "where and when" text for a fish, shared by the Fish Journal and recipe viewers. */
public final class FishHints {
    private FishHints() {}

    private static Component hint(String key, Object... args) {
        return Component.translatable("journal.fishingfrenzy.hint." + key, args);
    }

    /** Where and when a fish bites, as shown in the Fish Journal and in JEI. */
    public static List<Component> lines(FishRegistry entry) {
        List<Component> out = new ArrayList<>();
        FishRules rules = rules(entry);
        List<ResourceKey<Biome>> biomes = biomes(entry);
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
        int min = rules.minTime, max = rules.maxTime;
        if (!(min <= 0 && max >= 24000)) {
            if (min > max) out.add(hint("dawn"));
            else if (max <= 12500) out.add(hint("day"));
            else if (min >= 11000 && min < 12500 && max <= 14500) out.add(hint("dusk"));
            else if (min >= 12000) out.add(hint("night"));
            else if (min >= 11000) out.add(hint("dusk_night"));
        }
        if (rules.weather != FishRules.Weather.ANY) {
            out.add(hint(rules.weather == FishRules.Weather.THUNDER ? "thunder" : rules.weather == FishRules.Weather.RAIN ? "rain" : "clear"));
        }
        if (!rules.heightMatches(63)) {
            out.add(hint(rules.heightMatches(-50) && !rules.heightMatches(0) ? "deep" : "caves"));
        }
        String extra = "journal.fishingfrenzy.hint.extra." + entry.getFishName();
        if (Language.getInstance().has(extra)) {
            out.add(Component.translatable(extra));
        }
        return out;
    }

    /** Where and when any journal fish bites. Vanilla fish: any water, plus a line of their own. */
    public static List<Component> lines(JournalFish fish) {
        if (!fish.vanilla()) return lines(fish.mod());
        List<Component> out = new ArrayList<>();
        out.add(hint("anywhere"));
        String extra = "journal.fishingfrenzy.hint.extra." + fish.name();
        if (Language.getInstance().has(extra)) out.add(Component.translatable(extra));
        return out;
    }

    public static List<Component> viewerInfo(FishRegistry fish) {
        return viewerInfo(JournalFish.of(fish));
    }

    /**
     * The JEI/EMI/REI info text for one fish: rarity, then the where-and-when lines. Kept here,
     * not in a viewer's plugin class, so each viewer works without the others installed.
     */
    public static List<Component> viewerInfo(JournalFish fish) {
        List<Component> out = new ArrayList<>();
        int quality = Math.max(0, Math.min(3, fish.quality()));
        out.add(Component.translatable("journal.fishingfrenzy.rarity." + quality).withStyle(net.minecraft.ChatFormatting.BOLD));
        out.add(Component.translatable("journal.fishingfrenzy.where").withStyle(net.minecraft.ChatFormatting.DARK_RED));
        for (Component line : lines(fish)) {
            out.add(Component.literal("- ").append(line));
        }
        return out;
    }

    /** Shown in the journal and recipe viewers: not switched off in the settings or by a data pack. */
    public static boolean shown(FishRegistry entry) {
        return rules(entry).active(entry);
    }

    /** Vanilla fish are always shown. */
    public static boolean shown(JournalFish fish) {
        return fish.vanilla() || shown(fish.mod());
    }

    /** In single player the world's data pack rules; on a server the built-in ones. */
    private static FishRules rules(FishRegistry entry) {
        return FishRules.of(entry, net.minecraft.client.Minecraft.getInstance().getSingleplayerServer());
    }

    /** The biomes in the fish's biome tag as the server sent it, else the built-in list. */
    private static List<ResourceKey<Biome>> biomes(FishRegistry entry) {
        var level = net.minecraft.client.Minecraft.getInstance().level;
        if (level != null) {
            var tag = level.registryAccess().lookupOrThrow(Registries.BIOME).get(FishRules.biomeTag(entry));
            if (tag.isPresent()) {
                List<ResourceKey<Biome>> keys = new ArrayList<>();
                for (Holder<Biome> holder : tag.get()) holder.unwrapKey().ifPresent(keys::add);
                if (!keys.isEmpty()) return keys;
            }
        }
        return entry.getBiomes();
    }
}
