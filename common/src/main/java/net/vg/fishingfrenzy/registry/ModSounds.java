package net.vg.fishingfrenzy.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.vg.fishingfrenzy.Constants;
import net.vg.fishingfrenzy.journal.FishJournal;

/**
 * Fishing Frenzy's own sound events, so each one gets a subtitle. Every event points at vanilla
 * sounds (sounds.json), pitched or layered; the mod ships no audio of its own.
 */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Constants.MOD_ID, Registries.SOUND_EVENT);

    public static final RegistrySupplier<SoundEvent> JOURNAL_OPEN = register("item.fish_journal.open");
    public static final RegistrySupplier<SoundEvent> JOURNAL_PAGE = register("item.fish_journal.page_turn");
    public static final RegistrySupplier<SoundEvent> JOURNAL_NEW_ENTRY = register("item.fish_journal.new_entry");
    public static final RegistrySupplier<SoundEvent> RECORD_CATCH = register("entity.fishing_bobber.record_catch");
    public static final RegistrySupplier<SoundEvent> HEAVY_SPLASH = register("entity.fishing_bobber.heavy_splash");
    public static final RegistrySupplier<SoundEvent> LEGENDARY_BITE = register("entity.fishing_bobber.legendary_bite");
    public static final RegistrySupplier<SoundEvent> LAVA_SPLASH = register("entity.fishing_bobber.lava_splash");
    public static final RegistrySupplier<SoundEvent> VOID_SPLASH = register("entity.fishing_bobber.void_splash");
    public static final RegistrySupplier<SoundEvent> REEL = register("item.deluxe_fishing_rod.reel");
    public static final RegistrySupplier<SoundEvent> BAIT_LOAD = register("item.deluxe_fishing_rod.bait_load");
    public static final RegistrySupplier<SoundEvent> BAIT_REMOVE = register("item.deluxe_fishing_rod.bait_remove");
    public static final RegistrySupplier<SoundEvent> PLAQUE_MOUNT = register("block.trophy_plaque.mount");
    public static final RegistrySupplier<SoundEvent> PLAQUE_TAKE = register("block.trophy_plaque.take");

    private ModSounds() {}

    private static RegistrySupplier<SoundEvent> register(String path) {
        return SOUNDS.register(path, () -> SoundEvent.createVariableRangeEvent(FishJournal.id(path)));
    }

    public static void register() {
        SOUNDS.register();
    }
}
