package net.vg.fishingfrenzy.playtest;

import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.vg.fishingfrenzy.journal.FishJournal;
import net.vg.fishingfrenzy.journal.JournalFish;
import net.vg.playtest.Playtest;

/** Hooks for filming the catch fanfare: one catch of a fish of each rarity. */
public final class FeelHooks {
    private FeelHooks() {}

    /** server ...#rarity Q : forget the first fish of quality Q, then record one catch of it (plays the first-catch fanfare). */
    public static void rarity(ServerPlayer player, String args) {
        int q = Integer.parseInt(args.trim());
        JournalFish fish = JournalFish.all().stream().filter(f -> f.quality() == q && !f.vanilla()).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("no fish of quality " + q));
        var stat = FishJournal.caught(fish);
        player.getStats().setValue(player, stat, 0);
        FishJournal.record(player, List.of(new ItemStack(fish.item())));
        Playtest.note("FANFARE " + fish.name() + " q=" + q);
    }

    /** server ...#record NAME : setup: the fish is already in the journal with a 0.1 cm best, then one catch beats it (record sound). */
    public static void record(ServerPlayer player, String args) { // playtest-allow: setup: a journal entry with a tiny best, so the next catch is a record
        JournalFish fish = JournalFish.byName(args.trim());
        player.getStats().setValue(player, FishJournal.caught(fish), 1);
        player.getStats().setValue(player, FishJournal.biggest(fish), 1);
        FishJournal.record(player, List.of(new ItemStack(fish.item())));
        Playtest.note("RECORD " + fish.name() + " best=" + player.getStats().getValue(FishJournal.biggest(fish)));
    }

    /** client ...#subtitles on : setup: show subtitles in the film. */
    public static void subtitles(net.minecraft.client.Minecraft mc, String args) { // playtest-allow: setup: subtitles shown for the film
        mc.options.showSubtitles().set(args.trim().equals("on"));
    }
}
