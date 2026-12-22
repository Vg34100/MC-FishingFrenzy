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

    /** client ...#settings : opens the settings screen. playtest-allow: the real entry is the loader's mod list (Mods > Fishing Frenzy > Config), not mod code; everything inside is clicked for real. */
    public static void settings(Minecraft mc, String args) {
        //#if >=26.2
        //mc.setScreenAndShow(new net.vg.fishingfrenzy.client.FishingFrenzySettingsScreen(null)); // playtest-allow: loader mod list entry
        //#else
        mc.setScreen(new net.vg.fishingfrenzy.client.FishingFrenzySettingsScreen(null)); // playtest-allow: loader mod list entry
        //#endif
    }

    /** move/click @...#slot N : GUI position of the centre of the Nth fish slot in the open journal. */
    public static int[] slot(Minecraft mc, String args) throws ReflectiveOperationException {
        Object screen = journal(mc);
        int n = Integer.parseInt(args.trim());
        int gridLeft = (int) call(screen, "gridLeft"), gridTop = (int) call(screen, "gridTop");
        int slot = constant("SLOT"), columns = constant("COLUMNS");
        return new int[]{gridLeft + (n % columns) * slot + slot / 2, gridTop + (n / columns) * slot + slot / 2};
    }

    /** expect ...#selected N : the open journal shows the Nth fish. */
    public static boolean selected(Minecraft mc, String args) throws ReflectiveOperationException {
        var field = FishJournalScreen.class.getDeclaredField("selected");
        field.setAccessible(true);
        int now = field.getInt(journal(mc));
        Playtest.note("journal selected " + now);
        return now == Integer.parseInt(args.trim());
    }

    /** expect ...#isOpen yes|no : whether the journal screen is open. */
    public static boolean isOpen(Minecraft mc, String args) {
        boolean open = Playtest.screen(mc) instanceof FishJournalScreen;
        Playtest.note("journal open: " + open + " (screen " + Playtest.screen(mc) + ")");
        return open == args.trim().equals("yes");
    }

    private static Object journal(Minecraft mc) {
        Object screen = Playtest.screen(mc);
        if (!(screen instanceof FishJournalScreen)) throw new IllegalStateException("the journal is not open: " + screen);
        return screen;
    }
    private static Object call(Object target, String name) throws ReflectiveOperationException {
        var method = target.getClass().getDeclaredMethod(name);
        method.setAccessible(true);
        return method.invoke(target);
    }
    private static int constant(String name) throws ReflectiveOperationException {
        var field = FishJournalScreen.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.getInt(null);
    }
}
