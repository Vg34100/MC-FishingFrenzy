package net.vg.fishingfrenzy.compat.jade;

import net.minecraft.nbt.CompoundTag;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//? } else {
/*import net.minecraft.resources.ResourceLocation;
*///? }
import net.minecraft.server.level.ServerPlayer;
import net.vg.fishingfrenzy.journal.FishJournal;
import net.vg.fishingfrenzy.journal.JournalFish;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IServerDataProvider;

/**
 * Server side of the fish tooltip: how many of this fish the looking player has caught. Jade
 * needs data providers apart from tooltip providers.
 */
public enum FishData implements IServerDataProvider<EntityAccessor> {
    INSTANCE;

    static final String CAUGHT = "FishingFrenzyCaught";

    //? if >=26.1 {
    @Override
    public Identifier getUid() {
        return FishJournal.id("fish");
    }
    //? } else {
    /*@Override
    public ResourceLocation getUid() {
        return FishJournal.id("fish");
    }
    *///? }

    @Override
    public void appendServerData(CompoundTag data, EntityAccessor accessor) {
        JournalFish fish = JournalFish.forEntity(accessor.getEntity().getType());
        if (fish == null || !FishJournal.registered(fish) || !(accessor.getPlayer() instanceof ServerPlayer player)) return;
        data.putInt(CAUGHT, player.getStats().getValue(FishJournal.caught(fish)));
    }
}
