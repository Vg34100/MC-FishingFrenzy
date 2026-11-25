package net.vg.fishingfrenzy.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21 {
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
//? } else {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.OptionsSubScreen;
*///? }
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.vg.fishingfrenzy.config.ModConfigs;

/**
 * Fishing Frenzy's settings on the suite's vanilla options-screen standard, shared by Mod Menu,
 * NeoForge and Forge. Toggles are a draft: Done saves the config file, Cancel discards.
 */
public final class FishingFrenzySettingsScreen extends OptionsSubScreen {
    private boolean easyMode = ModConfigs.EASY_MODE;
    private boolean fishingReal = ModConfigs.FISHINGREAL_COMPAT_ENABLED;
    //? if <1.21 {
    /*private OptionsList list;
    *///? }

    public FishingFrenzySettingsScreen(Screen parent) {
        super(parent, Minecraft.getInstance().options, Component.translatable("config.fishingfrenzy.title"));
    }

    private OptionInstance<?>[] options() {
        return new OptionInstance<?>[]{
                OptionInstance.createBoolean("config.fishingfrenzy.easy_mode",
                        OptionInstance.cachedConstantTooltip(Component.translatable("config.fishingfrenzy.easy_mode.tooltip")),
                        easyMode, value -> easyMode = value),
                OptionInstance.createBoolean("config.fishingfrenzy.fishingreal",
                        OptionInstance.cachedConstantTooltip(Component.translatable("config.fishingfrenzy.fishingreal.tooltip")),
                        fishingReal, value -> fishingReal = value)};
    }

    //? if >=1.21 {
    @Override
    protected void addOptions() {
        list.addSmall(options());
    }

    @Override
    protected void addFooter() {
        var footer = layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.addChild(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).width(150).build());
        footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, button -> cancel()).width(150).build());
    }
    //? } else {
    /*@Override
    protected void init() {
        list = new OptionsList(minecraft, width, height, 32, height - 32, 25);
        list.addSmall(options());
        addWidget(list);
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(width / 2 - 155, height - 27, 150, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> cancel())
                .bounds(width / 2 + 5, height - 27, 150, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        basicListRender(graphics, list, mouseX, mouseY, delta);
    }
    *///? }

    @Override
    public void onClose() {
        //? if >=1.21 {
        if (list != null) list.applyUnsavedChanges();
        //? }
        ModConfigs.EASY_MODE = easyMode;
        ModConfigs.FISHINGREAL_COMPAT_ENABLED = fishingReal;
        ModConfigs.saveConfigs();
        super.onClose();
    }

    private void cancel() {
        super.onClose();
    }
}
