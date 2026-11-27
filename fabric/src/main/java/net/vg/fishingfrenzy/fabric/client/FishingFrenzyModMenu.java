package net.vg.fishingfrenzy.fabric.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.vg.fishingfrenzy.client.FishingFrenzySettingsScreen;

public final class FishingFrenzyModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return FishingFrenzySettingsScreen::new;
    }
}
