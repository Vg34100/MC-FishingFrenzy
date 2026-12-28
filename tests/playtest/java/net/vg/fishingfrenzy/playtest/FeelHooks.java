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
}
