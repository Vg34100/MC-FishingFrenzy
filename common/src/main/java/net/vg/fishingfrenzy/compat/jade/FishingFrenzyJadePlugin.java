package net.vg.fishingfrenzy.compat.jade;

//? if >=26.1 {
import net.minecraft.world.entity.animal.fish.AbstractFish;
//? } else {
/*import net.minecraft.world.entity.animal.AbstractFish;
*///? }
import net.vg.fishingfrenzy.block.TrophyPlaqueBlock;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/** Optional Jade look-at tooltips: trophy plaques and fish in the water. Never loaded without Jade. */
@WailaPlugin
public final class FishingFrenzyJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerEntityDataProvider(FishData.INSTANCE, AbstractFish.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(TrophyPlaqueTooltip.INSTANCE, TrophyPlaqueBlock.class);
        registration.registerEntityComponent(FishTooltip.INSTANCE, AbstractFish.class);
    }
}
