package net.vg.fishingfrenzy.compat.jade;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.vg.fishingfrenzy.journal.JournalFish;

/** Shared bits of the Jade lines: rarity stars and the version-neutral tag reads. */
final class JadeText {
    static final ChatFormatting[] RARITY_COLOUR = {ChatFormatting.GRAY, ChatFormatting.BLUE, ChatFormatting.LIGHT_PURPLE, ChatFormatting.GOLD};

    private JadeText() {}

    static int quality(JournalFish fish) {
        return Math.max(0, Math.min(3, fish.quality()));
    }

    /** "★★☆☆ Rare" in the rarity's colour. */
    static MutableComponent rarity(JournalFish fish) {
        int q = quality(fish);
        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < 4; i++) stars.append(i <= q ? '★' : '☆');
        return Component.literal(stars + " ").append(Component.translatable("journal.fishingfrenzy.rarity." + q))
                .withStyle(RARITY_COLOUR[q]);
    }

    static int integer(CompoundTag tag, String key, int fallback) {
        //? if >=26.1 {
        return tag.getIntOr(key, fallback);
        //? } else {
        /*return tag.contains(key) ? tag.getInt(key) : fallback;
        *///? }
    }
}
