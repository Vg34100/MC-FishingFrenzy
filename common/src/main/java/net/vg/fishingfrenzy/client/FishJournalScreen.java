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
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.gui.screens.Screen;
//? if >=26.1 {
import net.minecraft.client.input.MouseButtonEvent;
//? }
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.vg.fishingfrenzy.item.fish.FishManager;
import net.vg.fishingfrenzy.item.fish.FishRegistry;
import net.vg.fishingfrenzy.journal.FishJournal;
import net.vg.fishingfrenzy.journal.FishHints;
import net.vg.fishingfrenzy.journal.JournalFish;

/**
 * The fish journal, drawn as an open green book: every fish on the left page, and the selected
 * fish's entry (rarity, catches, biggest catch, where and when to look) on the right.
 */
public final class FishJournalScreen extends Screen {
    private static final int W = 300, H = 204, COLUMNS = 6, SLOT = 20;
    private static final int GOLD = 0xFFE3B341, GOLD_DARK = 0xFF9C6F14, GOLD_LIGHT = 0xFFFFE89A;
    private static final int COVER = 0xFF2F5230, COVER_DARK = 0xFF1C331D, COVER_LIGHT = 0xFF44703F;
    private static final int PAPER = 0xFFF3E8CF, PAPER_EDGE = 0xFFDCCBA6, PAPER_LINE = 0xFFC9B68D;
    private static final int INK = 0xFF3B2B1B, FADED = 0xFF9A8769, RED_INK = 0xFF9C2F27, RIBBON = 0xFFA8332B, RIBBON_DARK = 0xFF7A221C;
    private static final int GREEN_INK = 0xFF3F6B37;
    private static final int[] RARITY_COLORS = {0xFF6E6658, 0xFF2D6AA3, 0xFF7B3FA3, 0xFFB37514};

    /** Vanilla fish first, then the mod's. Fish switched off in the settings don't exist in this game, so the journal leaves them out. */
    private final List<JournalFish> fish = new ArrayList<>(JournalFish.all().stream()
            .filter(f -> FishHints.shown(f)).toList());
    private int selected;
    private int left, top;
    /** Fish already looked at in the journal; one caught since then is opened and highlighted. */
    private final java.util.Set<String> seen = JournalSeen.load(Minecraft.getInstance());
    private final long openedAt = System.currentTimeMillis();
    private boolean checkedNew;
    private int highlighted = -1;
    private long highlightUntil;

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
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Opens on the first fish caught since the journal was last looked at: page turn, gold highlight. */
    private void checkNew() {
        if (checkedNew || minecraft.player == null) return;
        for (int i = 0; i < fish.size(); i++) {
            if (stat(fish.get(i), false) > 0 && !seen.contains(fish.get(i).name())) {
                selected = i;
                highlighted = i;
                highlightUntil = System.currentTimeMillis() + 3000;
                checkedNew = true;
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 0.9F));
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 0.8F));
                return;
            }
        }
        // The stats come back from the server a moment after opening; stop looking after that.
        if (System.currentTimeMillis() - openedAt > 1500) checkedNew = true;
    }

    @Override
    public void removed() {
        for (JournalFish entry : fish) if (stat(entry, false) > 0) seen.add(entry.name());
        JournalSeen.save(minecraft, seen);
        super.removed();
    }

    /** 0..1, pulsing while a new entry is highlighted. */
    private float glow() {
        long left = highlightUntil - System.currentTimeMillis();
        if (left <= 0) return 0;
        float pulse = 0.5F + 0.5F * (float) Math.sin(System.currentTimeMillis() / 120.0);
        return Math.min(1.0F, left / 600.0F) * (0.45F + 0.55F * pulse);
    }

    private static int withAlpha(int rgb, float alpha) {
        return ((int) (alpha * 255) << 24) | (rgb & 0xFFFFFF);
    }

    private int gridLeft() {
        return left + W / 4 - (COLUMNS * SLOT) / 2 + 2;
    }

    private int gridTop() {
        return top + 34;
    }

    private int slotAt(double mouseX, double mouseY) {
        int col = (int) Math.floor((mouseX - gridLeft()) / SLOT), row = (int) Math.floor((mouseY - gridTop()) / SLOT);
        if (col < 0 || col >= COLUMNS || row < 0) return -1;
        int index = row * COLUMNS + col;
        return index < fish.size() ? index : -1;
    }

    private boolean click(double mouseX, double mouseY) {
        int index = slotAt(mouseX, mouseY);
        if (index < 0) return false;
        checkedNew = true;
        if (index != selected) {
            selected = index;
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
        }
        return true;
    }

    //? if >=26.1 {
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT && click(event.x(), event.y())) return true;
        return super.mouseClicked(event, doubleClick);
    }
    //? } else {
    /*@Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT && click(mouseX, mouseY)) return true;
        return super.mouseClicked(mouseX, mouseY, button);
    }
    *///? }

    private int stat(JournalFish entry, boolean biggest) {
        if (minecraft.player == null || !FishJournal.registered(entry)) {
            return 0;
        }
        return minecraft.player.getStats().getValue(biggest ? FishJournal.biggest(entry) : FishJournal.caught(entry));
    }

    //? if >=26.1 {
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        drawContents(new Canvas(graphics, font), mouseX, mouseY);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        drawBook(new Canvas(graphics, font));
    }
    //? } else if >=1.21 {
    /*@Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        drawContents(new Canvas(graphics, font), mouseX, mouseY);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        drawBook(new Canvas(graphics, font));
    }
    *///? } else {
    /*@Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        Canvas canvas = new Canvas(graphics, font);
        drawBook(canvas);
        super.render(graphics, mouseX, mouseY, partialTick);
        drawContents(canvas, mouseX, mouseY);
    }
    *///? }

    private int caughtKinds() {
        int n = 0;
        for (JournalFish entry : fish) if (stat(entry, false) > 0) n++;
        return n;
    }

    /** Milestones reached: 0 to 4 (a quarter, half, three quarters, every fish). */
    private int milestones() {
        if (fish.isEmpty()) return 0;
        int caught = caughtKinds(), reached = 0;
        for (int pct : FishJournal.MILESTONES) if (caught * 100 >= pct * fish.size()) reached++;
        return reached;
    }

    /** Cover, page stack, the two pages, spine shading and ribbon bookmarks (one more per milestone, gold trim for a full journal). */
    private void drawBook(Canvas c) {
        int x = left, y = top, mid = left + W / 2;
        int reached = milestones();
        c.fill(x + 3, y + 3, W, H, 0x55000000);
        c.fill(x + 2, y, W - 4, H, COVER_DARK);
        c.fill(x, y + 2, W, H - 4, COVER_DARK);
        c.fill(x + 1, y + 1, W - 2, H - 2, COVER);
        c.fill(x + 2, y + 2, W - 4, 1, COVER_LIGHT);
        c.fill(x + 2, y + 2, 1, H - 4, COVER_LIGHT);
        if (reached >= 4) {
            // Master Angler: gold trim and gold corners on the cover.
            c.outline(x + 1, y + 1, W - 2, H - 2, GOLD);
            for (int[] k : new int[][]{{x, y}, {x + W - 7, y}, {x, y + H - 7}, {x + W - 7, y + H - 7}}) {
                c.fill(k[0], k[1], 7, 7, GOLD_DARK);
                c.fill(k[0] + 1, k[1] + 1, 5, 5, GOLD);
                c.fill(k[0] + 2, k[1] + 2, 2, 2, GOLD_LIGHT);
            }
        }
        // Page edges peeking out under each page.
        for (int i = 0; i < 3; i++) {
            c.fill(x + 6 + i, y + H - 9 + i * 2, mid - x - 7 - i, 1, PAPER_LINE);
            c.fill(x + 6 + i, y + H - 8 + i * 2, mid - x - 7 - i, 1, PAPER_EDGE);
            c.fill(mid + 1, y + H - 9 + i * 2, x + W - 7 - i - mid, 1, PAPER_LINE);
            c.fill(mid + 1, y + H - 8 + i * 2, x + W - 7 - i - mid, 1, PAPER_EDGE);
        }
        c.fill(x + 6, y + 5, mid - x - 7, H - 15, PAPER);
        c.fill(mid + 1, y + 5, x + W - 7 - mid, H - 15, PAPER);
        // Pages curve into the spine.
        int[] shade = {0x38000000, 0x26000000, 0x1A000000, 0x10000000, 0x08000000, 0x04000000};
        for (int i = 0; i < shade.length; i++) {
            c.fill(mid - 1 - i, y + 5, 1, H - 15, shade[i]);
            c.fill(mid + 1 + i, y + 5, 1, H - 15, shade[i]);
        }
        c.fill(mid - 1, y + 3, 2, H - 8, COVER_DARK);
        // Ribbons hanging out of the bottom of the right page: red always, then blue, purple and gold as milestones are reached.
        int[][] ribbons = {{RIBBON, RIBBON_DARK}, {0xFF3A64B8, 0xFF27468A}, {0xFF8A3FB0, 0xFF62287F}, {GOLD, GOLD_DARK}};
        for (int i = 0; i < Math.max(1, reached); i++) {
            int rx = mid + 24 + i * 9, len = 26 - i * 3;
            c.fill(rx, y + H - 18, 6, len, ribbons[i][0]);
            c.fill(rx + 5, y + H - 18, 1, len, ribbons[i][1]);
            c.fill(rx, y + H - 18 + len, 2, 2, ribbons[i][0]);
            c.fill(rx + 4, y + H - 18 + len, 2, 2, ribbons[i][0]);
        }
    }

    private void centered(Canvas c, Component text, int centerX, int y, int color) {
        c.text(text, centerX - font.width(text) / 2, y, color);
    }

    private void rule(Canvas c, int centerX, int y, int halfWidth, int color) {
        c.fill(centerX - halfWidth, y, halfWidth * 2, 1, color);
        c.fill(centerX - 1, y - 1, 2, 3, color);
    }

    private void drawContents(Canvas c, int mouseX, int mouseY) {
        checkNew();
        float glow = glow();
        int leftCenter = left + W / 4 + 2, rightCenter = left + 3 * W / 4 - 2;

        // Left page: the catalogue.
        centered(c, title, leftCenter, top + 13, INK);
        rule(c, leftCenter, top + 25, 40, FADED);
        int hovered = slotAt(mouseX, mouseY);
        int caughtKinds = 0;
        for (int i = 0; i < fish.size(); i++) {
            JournalFish entry = fish.get(i);
            int x = gridLeft() + (i % COLUMNS) * SLOT, y = gridTop() + (i / COLUMNS) * SLOT;
            boolean caught = stat(entry, false) > 0;
            if (caught) caughtKinds++;
            c.fill(x + 1, y + 1, SLOT - 2, SLOT - 2, i == hovered ? 0x22603A1A : 0x123B2B1B);
            c.outline(x + 1, y + 1, SLOT - 2, SLOT - 2, i == selected ? RED_INK : 0x4D3B2B1B);
            if (i == selected) c.outline(x, y, SLOT, SLOT, RED_INK);
            if (i == highlighted && glow > 0) {
                c.fill(x + 1, y + 1, SLOT - 2, SLOT - 2, withAlpha(GOLD_LIGHT, glow * 0.45F));
                c.outline(x - 1, y - 1, SLOT + 2, SLOT + 2, withAlpha(GOLD, glow));
                c.outline(x - 2, y - 2, SLOT + 4, SLOT + 4, withAlpha(GOLD_DARK, glow * 0.6F));
            }
            if (caught) {
                c.item(new ItemStack(entry.item()), x + (SLOT - 16) / 2, y + (SLOT - 16) / 2);
            } else {
                c.text(Component.literal("?"), x + SLOT / 2 - font.width("?") / 2 + 1, y + SLOT / 2 - 4, FADED);
            }
        }
        int barY = top + H - 34;
        centered(c, Component.translatable("journal.fishingfrenzy.progress", caughtKinds, fish.size()), leftCenter, barY - 11, FADED);
        c.fill(leftCenter - 45, barY, 90, 4, 0x223B2B1B);
        c.outline(leftCenter - 46, barY - 1, 92, 6, 0x663B2B1B);
        c.fill(leftCenter - 45, barY, fish.isEmpty() ? 0 : 90 * caughtKinds / fish.size(), 4, caughtKinds == fish.size() && !fish.isEmpty() ? GOLD : GREEN_INK);
        for (int pct : new int[]{25, 50, 75}) c.fill(leftCenter - 45 + 90 * pct / 100, barY - 1, 1, 6, 0x663B2B1B);
        if (!fish.isEmpty() && caughtKinds == fish.size()) {
            centered(c, Component.translatable("journal.fishingfrenzy.master"), leftCenter, barY + 8, 0xFFB8860B);
        }

        // Right page: the selected fish.
        if (fish.isEmpty()) return;
        JournalFish entry = fish.get(selected);
        int caught = stat(entry, false);
        int quality = Math.max(0, Math.min(3, entry.quality()));
        int pageLeft = left + W / 2 + 10, pageWidth = W / 2 - 20, pageRight = pageLeft + pageWidth;
        ItemStack stack = new ItemStack(entry.item());
        centered(c, stack.getHoverName(), rightCenter, top + 13, caught > 0 ? INK : FADED);
        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < 4; i++) stars.append(i <= quality ? '\u2605' : '\u2606');
        Component rarity = Component.literal(stars + " ").append(Component.translatable("journal.fishingfrenzy.rarity." + quality));
        centered(c, rarity, rightCenter, top + 24, RARITY_COLORS[quality]);

        int frame = 38, fx = rightCenter - frame / 2, fy = top + 36;
        c.fill(fx, fy, frame, frame, 0x163B2B1B);
        boolean isNew = selected == highlighted;
        if (isNew && glow > 0) c.fill(fx, fy, frame, frame, withAlpha(GOLD_LIGHT, glow * 0.5F));
        c.corners(fx, fy, frame, frame, 5, isNew ? GOLD_DARK : INK);
        if (isNew) {
            Component label = Component.translatable("journal.fishingfrenzy.new");
            c.text(label, fx + frame + 4, fy + frame / 2 - 4, GOLD_DARK);
        }
        if (caught > 0) {
            c.item(stack, fx + 3, fy + 3, 2.0F);
        } else {
            c.text(Component.literal("?"), fx + frame / 2 - font.width("?"), fy + frame / 2 - 7, FADED, 2.0F);
        }

        int y = fy + frame + 7;
        if (caught > 0) {
            leader(c, Component.translatable("journal.fishingfrenzy.caught_label"), Component.literal(String.valueOf(caught)), pageLeft, pageRight, y);
            leader(c, Component.translatable("journal.fishingfrenzy.biggest_label"),
                    Component.translatable("journal.fishingfrenzy.cm", String.format("%.1f", stat(entry, true) / 10.0)), pageLeft, pageRight, y + 11);
        } else {
            centered(c, Component.translatable("journal.fishingfrenzy.not_caught"), rightCenter, y + 5, FADED);
        }
        y += 27;
        centered(c, Component.translatable("journal.fishingfrenzy.where"), rightCenter, y, RED_INK);
        rule(c, rightCenter, y + 11, 30, 0x809C2F27);
        y += 16;
        for (Component hint : hints(entry)) {
            boolean first = true;
            for (FormattedCharSequence line : font.split(hint, pageWidth - 8)) {
                if (y > top + H - 22) return;
                if (first) c.text(Component.literal("\u2022"), pageLeft, y, RED_INK);
                c.text(line, pageLeft + 8, y, INK);
                y += 10;
                first = false;
            }
        }
    }

    /** "Label ........ value" across the page. */
    private void leader(Canvas c, Component label, Component value, int from, int to, int y) {
        c.text(label, from, y, INK);
        int valueX = to - font.width(value);
        c.text(value, valueX, y, INK);
        for (int x = from + font.width(label) + 3; x < valueX - 3; x += 3) {
            c.fill(x, y + 7, 1, 1, FADED);
        }
    }

    private List<Component> hints(JournalFish entry) {
        return FishHints.lines(entry);
    }

    /** The few drawing calls the journal needs, on either side of 26.1's GUI rename. */
    private static final class Canvas {
        //? if >=26.1 {
        private final GuiGraphicsExtractor g;
        Canvas(GuiGraphicsExtractor g, Font font) { this.g = g; this.font = font; }
        void text(Component text, int x, int y, int color) { g.text(font, text, x, y, color, false); }
        void text(FormattedCharSequence text, int x, int y, int color) { g.text(font, text, x, y, color, false); }
        void item(ItemStack stack, int x, int y) { g.item(stack, x, y); }
        void item(ItemStack stack, int x, int y, float scale) {
            g.pose().pushMatrix();
            g.pose().translate(x, y);
            g.pose().scale(scale, scale);
            g.item(stack, 0, 0);
            g.pose().popMatrix();
        }
        void text(Component text, int x, int y, int color, float scale) {
            g.pose().pushMatrix();
            g.pose().translate(x, y);
            g.pose().scale(scale, scale);
            g.text(font, text, 0, 0, color, false);
            g.pose().popMatrix();
        }
        //? } else {
        /*private final GuiGraphics g;
        Canvas(GuiGraphics g, Font font) { this.g = g; this.font = font; }
        void text(Component text, int x, int y, int color) { g.drawString(font, text, x, y, color, false); }
        void text(FormattedCharSequence text, int x, int y, int color) { g.drawString(font, text, x, y, color, false); }
        void item(ItemStack stack, int x, int y) { g.renderItem(stack, x, y); }
        void item(ItemStack stack, int x, int y, float scale) {
            g.pose().pushPose();
            g.pose().translate(x, y, 0);
            g.pose().scale(scale, scale, 1);
            g.renderItem(stack, 0, 0);
            g.pose().popPose();
        }
        void text(Component text, int x, int y, int color, float scale) {
            g.pose().pushPose();
            g.pose().translate(x, y, 0);
            g.pose().scale(scale, scale, 1);
            g.drawString(font, text, 0, 0, color, false);
            g.pose().popPose();
        }
        *///? }
        private final Font font;
        void fill(int x, int y, int w, int h, int color) { g.fill(x, y, x + w, y + h, color); }
        void outline(int x, int y, int w, int h, int color) {
            fill(x, y, w, 1, color);
            fill(x, y + h - 1, w, 1, color);
            fill(x, y, 1, h, color);
            fill(x + w - 1, y, 1, h, color);
        }
        /** Photo-corner brackets, like a sketch pinned into the journal. */
        void corners(int x, int y, int w, int h, int len, int color) {
            fill(x, y, len, 1, color); fill(x, y, 1, len, color);
            fill(x + w - len, y, len, 1, color); fill(x + w - 1, y, 1, len, color);
            fill(x, y + h - 1, len, 1, color); fill(x, y + h - len, 1, len, color);
            fill(x + w - len, y + h - 1, len, 1, color); fill(x + w - 1, y + h - len, 1, len, color);
        }
    }
}
