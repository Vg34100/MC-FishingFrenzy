package net.vg.fishingfrenzy.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.vg.fishingfrenzy.item.fish.FishManager;
import net.vg.fishingfrenzy.item.fish.FishRegistry;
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
    private boolean overworldLava = ModConfigs.OVERWORLD_LAVA_FISHING;
    private int spawnRate = (int) Math.round(ModConfigs.SPAWN_MULTIPLIER * 10);
    private int catchRate = (int) Math.round(ModConfigs.CATCH_MULTIPLIER * 10);
    private int netherCap = ModConfigs.NETHER_FISH_CAP;
    private final Map<String, Boolean> fishOn = new HashMap<>();
    //? if <1.21 {
    /*private OptionsList list;
    *///? }

    public FishingFrenzySettingsScreen(Screen parent) {
        super(parent, Minecraft.getInstance().options, Component.translatable("config.fishingfrenzy.title"));
    }

    private static OptionInstance<Integer> slider(String key, int min, int max, int value, java.util.function.IntFunction<String> label,
                                                  java.util.function.IntConsumer set) {
        return new OptionInstance<>(key, OptionInstance.cachedConstantTooltip(Component.translatable(key + ".tooltip")),
                (caption, v) -> Options.genericValueLabel(caption, Component.literal(label.apply(v))),
                new OptionInstance.IntRange(min, max), value, v -> set.accept(v));
    }

    private OptionInstance<?>[] options() {
        List<OptionInstance<?>> out = new ArrayList<>(List.of(
                OptionInstance.createBoolean("config.fishingfrenzy.easy_mode",
                        OptionInstance.cachedConstantTooltip(Component.translatable("config.fishingfrenzy.easy_mode.tooltip")),
                        easyMode, value -> easyMode = value),
                OptionInstance.createBoolean("config.fishingfrenzy.fishingreal",
                        OptionInstance.cachedConstantTooltip(Component.translatable("config.fishingfrenzy.fishingreal.tooltip")),
                        fishingReal, value -> fishingReal = value),
                OptionInstance.createBoolean("config.fishingfrenzy.overworld_lava",
                        OptionInstance.cachedConstantTooltip(Component.translatable("config.fishingfrenzy.overworld_lava.tooltip")),
                        overworldLava, value -> overworldLava = value),
                slider("config.fishingfrenzy.nether_cap", 0, 16, netherCap, v -> Integer.toString(v), v -> netherCap = v),
                slider("config.fishingfrenzy.spawn_rate", 0, 30, spawnRate, v -> String.format("%.1fx", v / 10.0), v -> spawnRate = v),
                slider("config.fishingfrenzy.catch_rate", 0, 30, catchRate, v -> String.format("%.1fx", v / 10.0), v -> catchRate = v)));
        for (FishRegistry fish : FishManager.FISH_REGISTRIES) {
            String name = fish.getFishName();
            fishOn.putIfAbsent(name, ModConfigs.fishEnabled(name));
            out.add(OptionInstance.createBoolean("item.fishingfrenzy." + name,
                    OptionInstance.cachedConstantTooltip(Component.translatable("config.fishingfrenzy.fish.tooltip")),
                    fishOn.get(name), value -> fishOn.put(name, value)));
        }
        return out.toArray(new OptionInstance<?>[0]);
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
        ModConfigs.OVERWORLD_LAVA_FISHING = overworldLava;
        ModConfigs.SPAWN_MULTIPLIER = spawnRate / 10.0;
        ModConfigs.CATCH_MULTIPLIER = catchRate / 10.0;
        ModConfigs.NETHER_FISH_CAP = netherCap;
        fishOn.forEach(ModConfigs::setFishEnabled);
        ModConfigs.saveConfigs();
        super.onClose();
    }

    private void cancel() {
        super.onClose();
    }
}
