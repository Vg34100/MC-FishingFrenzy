package net.vg.fishingfrenzy.playtest;

import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.vg.fishingfrenzy.client.FishJournalScreen;
import net.vg.fishingfrenzy.item.fish.FishManager;
import net.vg.fishingfrenzy.item.fish.FishRegistry;
import net.vg.fishingfrenzy.journal.FishJournal;
import net.vg.playtest.Playtest;

/** Fish journal checks (test only). */
public final class JournalHooks {
    private JournalHooks() {}

    /** server ...#stats : logs the journal stats the server holds for the player. */
    public static void stats(ServerPlayer player, String args) {
        StringBuilder sb = new StringBuilder("JOURNAL");
        for (FishRegistry fish : FishManager.FISH_REGISTRIES) {
            if (!FishJournal.registered(fish)) { sb.append(' ').append(fish.getFishName()).append("=UNREGISTERED"); continue; }
            int caught = player.getStats().getValue(FishJournal.caught(fish));
            if (caught > 0) sb.append(' ').append(fish.getFishName()).append('=').append(caught).append('/').append(player.getStats().getValue(FishJournal.biggest(fish))).append("mm");
        }
        Playtest.note(sb.toString());
    }

    /** client ...#open : opens the journal screen. */
    public static void open(Minecraft mc, String args) {
        FishJournalScreen.open();
    }

    /** client ...#settings : opens the settings screen. */
    public static void settings(Minecraft mc, String args) {
        //#if >=26.2
        //mc.setScreenAndShow(new net.vg.fishingfrenzy.client.FishingFrenzySettingsScreen(null));
        //#else
        mc.setScreen(new net.vg.fishingfrenzy.client.FishingFrenzySettingsScreen(null));
        //#endif
    }

    /** client ...#select N : selects the Nth fish in the open journal. */
    public static void select(Minecraft mc, String args) throws ReflectiveOperationException {
        Object screen = Playtest.screen(mc);
        var field = FishJournalScreen.class.getDeclaredField("selected");
        field.setAccessible(true);
        field.setInt(screen, Integer.parseInt(args.trim()));
    }
}
