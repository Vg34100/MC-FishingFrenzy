package net.vg.fishingfrenzy.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? } else {
/*import net.minecraft.client.gui.GuiGraphics;
*///? }
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.vg.fishingfrenzy.item.fish.FishManager;
import net.vg.fishingfrenzy.item.fish.FishRegistry;
import net.vg.fishingfrenzy.journal.FishJournal;

/** The fish journal: every fish, whether it has been caught, the biggest catch and where to look. */
public final class FishJournalScreen extends Screen {
    private static final int W = 236, H = 214, COLUMNS = 7, SLOT = 24;
    private static final int PANEL = 0xE8201A14, BORDER = 0xFF8B6F47, TEXT = 0xFFE8E0D0, DIM = 0xFF9A9080, GOLD = 0xFFFFC857;
    private static final int[] RARITY_COLORS = {0xFFD0D0D0, 0xFF55FFFF, 0xFFD070FF, 0xFFFFAA00};

    private final List<FishRegistry> fish = new ArrayList<>(FishManager.FISH_REGISTRIES);
    private int selected;
    private int left, top;

    public FishJournalScreen() {
        super(Component.translatable("journal.fishingfrenzy.title"));
    }

    public static void open() {
        Minecraft minecraft = Minecraft.getInstance();
        //? if >=26.2 {
        /*minecraft.setScreenAndShow(new FishJournalScreen());
        *///? } else {
        minecraft.setScreen(new FishJournalScreen());
        //? }
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        // Vanilla sends the player's statistics back; the journal reads them every frame.
        if (minecraft.getConnection() != null) {
            minecraft.getConnection().send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.REQUEST_STATS));
        }
        int gridLeft = left + (W - (COLUMNS * SLOT - 2)) / 2;
        for (int i = 0; i < fish.size(); i++) {
            int index = i;
            addRenderableWidget(Button.builder(Component.empty(), button -> selected = index)
                    .bounds(gridLeft + (i % COLUMNS) * SLOT, top + 22 + (i / COLUMNS) * SLOT, 22, 22)
                    .build());
        }
    }

    private int stat(FishRegistry entry, boolean biggest) {
        if (minecraft.player == null || !FishJournal.registered(entry)) {
            return 0;
        }
        return minecraft.player.getStats().getValue(biggest ? FishJournal.biggest(entry) : FishJournal.caught(entry));
    }

    //? if >=26.1 {
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        drawContents(new Canvas(graphics, font));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        new Canvas(graphics, font).panel(left, top, W, H);
    }
    //? } else if >=1.21 {
    /*@Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        Canvas canvas = new Canvas(graphics, font);
        drawContents(canvas);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        new Canvas(graphics, font).panel(left, top, W, H);
    }
    *///? } else {
    /*@Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        Canvas canvas = new Canvas(graphics, font);
        canvas.panel(left, top, W, H);
        super.render(graphics, mouseX, mouseY, partialTick);
        drawContents(canvas);
    }
    *///? }

    private void drawContents(Canvas canvas) {
        int caughtKinds = 0;
        for (FishRegistry entry : fish) {
            if (stat(entry, false) > 0) caughtKinds++;
        }
        canvas.text(title, left + 8, top + 8, GOLD);
        Component progress = Component.translatable("journal.fishingfrenzy.progress", caughtKinds, fish.size());
        canvas.text(progress, left + W - 8 - font.width(progress), top + 8, DIM);

        int gridLeft = left + (W - (COLUMNS * SLOT - 2)) / 2;
        for (int i = 0; i < fish.size(); i++) {
            int x = gridLeft + (i % COLUMNS) * SLOT, y = top + 22 + (i / COLUMNS) * SLOT;
            if (i == selected) {
                canvas.outline(x - 1, y - 1, 24, 24, GOLD);
            }
            if (stat(fish.get(i), false) > 0) {
                canvas.item(new ItemStack(fish.get(i).getFishRegistry().get()), x + 3, y + 3);
            } else {
                canvas.text(Component.literal("?"), x + 11 - font.width("?") / 2, y + 7, DIM);
            }
        }

        FishRegistry entry = fish.get(selected);
        int quality = Math.max(0, Math.min(3, entry.getQuality()));
        int y = top + 22 + 3 * SLOT + 6;
        canvas.text(new ItemStack(entry.getFishRegistry().get()).getHoverName(), left + 8, y, TEXT);
        Component rarity = Component.translatable("journal.fishingfrenzy.rarity." + quality);
        canvas.text(rarity, left + W - 8 - font.width(rarity), y, RARITY_COLORS[quality]);
        y += 14;
        int caught = stat(entry, false);
        if (caught > 0) {
            canvas.text(Component.translatable("journal.fishingfrenzy.caught", caught), left + 8, y, TEXT);
            int mm = stat(entry, true);
            canvas.text(Component.translatable("journal.fishingfrenzy.biggest", String.format("%.1f", mm / 10.0)), left + 120, y, TEXT);
        } else {
            canvas.text(Component.translatable("journal.fishingfrenzy.not_caught"), left + 8, y, DIM);
        }
        y += 14;
        canvas.text(Component.translatable("journal.fishingfrenzy.where"), left + 8, y, GOLD);
        y += 11;
        for (Component hint : hints(entry)) {
            for (FormattedCharSequence line : font.split(hint, W - 20)) {
                if (y > top + H - 12) return;
                canvas.text(line, left + 12, y, TEXT);
                y += 10;
            }
        }
    }

    private static Component hints(String key, Object... args) {
        return Component.translatable("journal.fishingfrenzy.hint." + key, args);
    }

    private List<Component> hints(FishRegistry entry) {
        List<Component> out = new ArrayList<>();
        List<ResourceKey<Biome>> biomes = entry.getBiomes();
        if (biomes.isEmpty()) {
            out.add(hints("anywhere"));
        } else {
            List<Component> names = new ArrayList<>();
            for (int i = 0; i < Math.min(4, biomes.size()); i++) {
                //? if >=26.1 {
                var id = biomes.get(i).identifier();
                //? } else {
                /*var id = biomes.get(i).location();
                *///? }
                names.add(Component.translatable("biome." + id.getNamespace() + "." + id.getPath()));
            }
            Component list = names.get(0);
            for (int i = 1; i < names.size(); i++) {
                list = Component.translatable("journal.fishingfrenzy.list", list, names.get(i));
            }
            out.add(biomes.size() > names.size() ? hints("biomes_more", list, biomes.size() - names.size()) : hints("biomes", list));
        }
        int min = entry.getMinTime(), max = entry.getMaxTime();
        if (!(min <= 0 && max >= 24000)) {
            if (min > max) out.add(hints("dawn"));
            else if (max <= 12500) out.add(hints("day"));
            else if (min >= 11000 && min < 12500 && max <= 14500) out.add(hints("dusk"));
            else if (min >= 12000) out.add(hints("night"));
            else if (min >= 11000) out.add(hints("dusk_night"));
        }
        if (entry.isWeatherDependent()) {
            out.add(hints(entry.isThundering() ? "thunder" : entry.isRaining() ? "rain" : "clear"));
        }
        if (!entry.getYRange().matches(63)) {
            out.add(hints(entry.getYRange().matches(-50) && !entry.getYRange().matches(0) ? "deep" : "caves"));
        }
        String extra = "journal.fishingfrenzy.hint.extra." + entry.getFishName();
        if (Language.getInstance().has(extra)) {
            out.add(Component.translatable(extra));
        }
        return out;
    }

    /** The few drawing calls the journal needs, on either side of 26.1's GUI rename. */
    private static final class Canvas {
        //? if >=26.1 {
        private final GuiGraphicsExtractor g;
        Canvas(GuiGraphicsExtractor g, Font font) { this.g = g; this.font = font; }
        void text(Component text, int x, int y, int color) { g.text(font, text, x, y, color, false); }
        void text(FormattedCharSequence text, int x, int y, int color) { g.text(font, text, x, y, color, false); }
        void item(ItemStack stack, int x, int y) { g.item(stack, x, y); }
        //? } else {
        /*private final GuiGraphics g;
        Canvas(GuiGraphics g, Font font) { this.g = g; this.font = font; }
        void text(Component text, int x, int y, int color) { g.drawString(font, text, x, y, color, false); }
        void text(FormattedCharSequence text, int x, int y, int color) { g.drawString(font, text, x, y, color, false); }
        void item(ItemStack stack, int x, int y) { g.renderItem(stack, x, y); }
        *///? }
        private final Font font;
        void fill(int x, int y, int w, int h, int color) { g.fill(x, y, x + w, y + h, color); }
        void outline(int x, int y, int w, int h, int color) {
            fill(x, y, w, 1, color);
            fill(x, y + h - 1, w, 1, color);
            fill(x, y, 1, h, color);
            fill(x + w - 1, y, 1, h, color);
        }
        void panel(int x, int y, int w, int h) {
            fill(x, y, w, h, PANEL);
            outline(x, y, w, h, BORDER);
        }
    }
}
