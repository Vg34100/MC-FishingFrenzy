package net.vg.fishingfrenzy.journal;

import dev.architectury.event.events.common.TickEvent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

/**
 * Prototype: a catch sounds like its rarity. A short note-block arpeggio (longer, higher and
 * brighter the rarer the fish), a burst of particles, and a line over the hotbar the first
 * time a fish goes in the journal. Vanilla sounds only.
 */
public final class CatchFanfare {
    /** Semitones of a major arpeggio, from the root up. */
    private static final int[] ARPEGGIO = {0, 4, 7, 12, 16};
    private static final ChatFormatting[] RARITY_COLOUR = {ChatFormatting.GRAY, ChatFormatting.BLUE, ChatFormatting.LIGHT_PURPLE, ChatFormatting.GOLD};

    private record Note(ServerPlayer player, SoundEvent sound, float volume, float pitch, int tick) {}

    private static final List<Note> NOTES = new ArrayList<>();
    private static int now;

    private CatchFanfare() {}

    public static void init() {
        TickEvent.SERVER_POST.register(server -> tick());
    }

    public static void play(ServerPlayer player, JournalFish fish, boolean firstCatch) {
        ServerLevel level = (ServerLevel) player.level();
        int rarity = Math.max(0, Math.min(3, fish.quality()));
        // Common: one soft chime. Rare: three notes. Epic: four, on bells. Legendary: five, an octave up.
        int notes = new int[]{1, 3, 4, 5}[rarity];
        SoundEvent voice = rarity >= 2 ? SoundEvents.NOTE_BLOCK_BELL.value() : SoundEvents.NOTE_BLOCK_CHIME.value();
        float root = rarity == 3 ? 1.0F : 0.7F;
        for (int i = 0; i < notes; i++) {
            float pitch = root * (float) Math.pow(2, ARPEGGIO[i] / 12.0);
            schedule(player, voice, rarity == 0 ? 0.35F : 0.7F, pitch, i * 2);
        }
        if (rarity >= 2) schedule(player, SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 1.2F, notes * 2);
        if (rarity == 3) schedule(player, SoundEvents.PLAYER_LEVELUP, 0.6F, 1.3F, notes * 2 + 1);

        ParticleOptions sparkle = new ParticleOptions[]{ParticleTypes.SPLASH, ParticleTypes.END_ROD, ParticleTypes.WITCH, ParticleTypes.TOTEM_OF_UNDYING}[rarity];
        int count = new int[]{6, 10, 24, 60}[rarity];
        level.sendParticles(sparkle, player.getX(), player.getY() + 1.2D, player.getZ(), count, 0.4D, 0.4D, 0.4D, rarity == 3 ? 0.4D : 0.05D);

        if (firstCatch) {
            schedule(player, net.vg.fishingfrenzy.registry.ModSounds.JOURNAL_PAGE.get(), 1.0F, 1.0F, 0);
            StringBuilder stars = new StringBuilder();
            for (int i = 0; i < 4; i++) stars.append(i <= rarity ? '★' : '☆');
            Component name = new ItemStack(fish.item()).getHoverName().copy().withStyle(RARITY_COLOUR[rarity]);
            player.sendSystemMessage(Component.translatable("journal.fishingfrenzy.new_entry", name,
                    Component.literal(stars.toString()).withStyle(RARITY_COLOUR[rarity])), true);
        }
    }

    /** A new biggest catch of a fish already in the journal: three rising plings, then an experience ding. */
    public static void record(ServerPlayer player) {
        for (int i = 0; i < 3; i++) schedule(player, net.vg.fishingfrenzy.registry.ModSounds.RECORD_CATCH.get(), 0.6F, (float) Math.pow(2, new int[]{0, 4, 7}[i] / 12.0), 12 + i * 3);
        schedule(player, SoundEvents.EXPERIENCE_ORB_PICKUP, 0.5F, 1.4F, 22);
        ServerLevel level = (ServerLevel) player.level();
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.2D, player.getZ(), 8, 0.4D, 0.3D, 0.4D, 0.0D);
    }

    private static void schedule(ServerPlayer player, SoundEvent sound, float volume, float pitch, int delay) {
        synchronized (NOTES) {
            NOTES.add(new Note(player, sound, volume, pitch, now + delay));
        }
    }

    private static void tick() {
        List<Note> due = new ArrayList<>();
        synchronized (NOTES) {
            now++;
            NOTES.removeIf(n -> {
                if (n.tick() > now) return false;
                due.add(n);
                return true;
            });
        }
        for (Note n : due) {
            if (n.player().isRemoved()) continue;
            n.player().level().playSound(null, n.player().getX(), n.player().getY(), n.player().getZ(), n.sound(), SoundSource.PLAYERS, n.volume(), n.pitch());
        }
    }
}
