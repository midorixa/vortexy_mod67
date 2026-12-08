package cn.noryea.vortexmod.gui;

import cn.noryea.vortexmod.config.VortexModConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.Click;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * VORTEX-Hauptmenü im Design der Vorlage. Die vier Eigenen Schalter sind an
 * VortexModConfig gebunden; die übrigen Kacheln zeigen geplante Features.
 */
public class VortexScreen extends Screen {
    private static final float[] PRESETS = {0.25F, 0.5F, 1.0F, 1.5F, 2.0F};
    private static final long ANIM_MS = 250L;
    private static final int SIDE_W = 200;
    private static final int GAP = 10;
    private static final int CARD_H = 62;

    private enum Tab {
        MODS("Ingame Mods", "Gameplay modifications"),
        PHYSICS("Item Physics", "Realistic dropped items"),
        SIZE("Item Drop Size", "Scale dropped items"),
        AUCTION("Auction Sniper", "Filters & watchlist"),
        COSMETICS("Cosmetics", "Wings, hats, pets & capes"),
        THEMES("Themes", "Colors & interface");

        final String label;
        final String sub;

        Tab(String label, String sub) {
            this.label = label;
            this.sub = sub;
        }
    }

    /** Eine Kachel im Mod-Grid. real = true bedeutet: Schalter wirkt wirklich. */
    private record Entry(String name, String desc, String source, int color, boolean real,
                         BooleanSupplier on, Runnable toggle) {
    }

    private final Screen parent;
    private final VortexModConfig config = VortexModConfig.get();
    private final ItemStack[] previewStacks = {
            new ItemStack(Items.DIAMOND), new ItemStack(Items.COBBLESTONE), new ItemStack(Items.ROTTEN_FLESH)
    };
    private final long openedAt = System.currentTimeMillis();
    private final List<Entry> entries = new ArrayList<>();
    private final List<ButtonWidget> sizeWidgets = new ArrayList<>();
    private Tab tab = Tab.MODS;
    private String search = "";
    private TextFieldWidget searchField;
    private ScaleSlider globalSlider;
    private int px;
    private int py;
    private int pw;
    private int ph;

    public VortexScreen(Screen parent) {
        super(Text.literal("VORTEX MOD"));
        this.parent = parent;
        entries.add(real("Item-Modifikation", "Items am Boden als 2D rendern", () -> config.enable,
                () -> config.enable = !config.enable));
        entries.add(real("Item-Schatten", "Schatten unter Items anzeigen", () -> config.castShadows,
                () -> config.castShadows = !config.castShadows));
        entries.add(real("Seiten rendern", "Seiten von Items sichtbar machen", () -> config.renderSidesOfItems,
                () -> config.renderSidesOfItems = !config.renderSidesOfItems));
        entries.add(real("3D-Modelle", "3D-Modelle beibehalten", () -> config.affect3DModels,
                () -> config.affect3DModels = !config.affect3DModels));
        planned("Custom HUD & GUI Editor", "Move and resize every HUD element", "Modrinth: CustomHud", 0xFF2A2A2A);
        planned("Keystrokes & CPS Counter", "WASD, mouse inputs and clicks per second", "Modrinth: Keystrokes", 0xFF2E4A8A);
        planned("Scoreboard Customizer", "Size, position and colors of the scoreboard", "Modrinth: Scoreboard", 0xFF8A3B4A);
        planned("Smooth Zoom", "Smooth, scroll-adjustable zoom", "Modrinth: Zoomify", 0xFF2C3E60);
        planned("In-Game Cosmetics", "Capes and wings", "Modrinth: Cosmetica", 0xFF2A2A2A);
        planned("Performance Boost", "Sodium & Lithium optimizations", "Modrinth: Sodium", 0xFF3E8A4A);
        planned("Discord Rich Presence", "Show what you play on Discord", "Modrinth: Simple Discord RPC", 0xFF2A2A2A);
        planned("Screenshot Manager & Uploader", "Browse, share and upload screenshots", "Modrinth: Screenshot Viewer", 0xFF2A2A2A);
        planned("Music Player", "In-game Spotify and music controls", "Modrinth: Music Player", 0xFF2A2A2A);
        planned("Toggle Sprint", "Sprint without holding the key", "Modrinth: Toggle Sprint", 0xFF2E7A6A);
        planned("Custom Main Menu & Themes", "Restyled title screen", "Modrinth: FancyMenu", 0xFF2A2A2A);
        planned("FPS & Ping Display", "Frame rate and server latency", "Modrinth: FPS Display", 0xFF2A2A2A);
    }

    private Entry real(String name, String desc, BooleanSupplier on, Runnable toggle) {
        Entry e = new Entry(name, desc, "Vortex Mod", 0xFF4F8CFF, true, on, () -> {
            toggle.run();
            VortexModConfig.save();
        });
        return e;
    }

    private void planned(String name, String desc, String source, int color) {
        entries.add(new Entry(name, desc, source, color, false, () -> false, () -> { }));
    }

    @Override
    protected void init() {
        pw = Math.min(this.width - 40, 820);
        ph = Math.min(this.height - 40, 560);
        px = (this.width - pw) / 2;
        py = (this.height - ph) / 2;
        int cx = px + SIDE_W + 20;
        int cw = pw - SIDE_W - 40;

        searchField = new TextFieldWidget(this.textRenderer, cx, py + 72, cw - 170, 22, Text.literal("Suche"));
        searchField.setDrawsBackground(false);
        searchField.setChangedListener(s -> search = s);
        this.addDrawableChild(searchField);
        this.setInitialFocus(searchField);

        globalSlider = this.addDrawableChild(new ScaleSlider(cx, py + 80, cw, 20, null,
                config.globalScale, v -> {
            config.globalScale = VortexModConfig.snap(v);
            VortexModConfig.save();
        }));
        int presetW = (cw - 4 * 6) / 5;
        for (int i = 0; i < PRESETS.length; i++) {
            final float p = PRESETS[i];
            sizeWidgets.add(this.addDrawableChild(ButtonWidget.builder(Text.literal(Ui.percent(p)), b -> {
                config.globalScale = p;
                globalSlider.setScale(p);
                VortexModConfig.save();
            }).dimensions(cx + i * (presetW + 6), py + 116, presetW, 20).build()));
        }
        sizeWidgets.add(this.addDrawableChild(ButtonWidget.builder(Text.literal("Individuelle Größen"),
                b -> this.client.setScreen(new ItemSizesScreen(this)))
                .dimensions(cx, py + 150, cw, 20).build()));
        updateVisibility();
    }

    private void updateVisibility() {
        boolean mods = tab == Tab.MODS;
        searchField.visible = mods;
        searchField.active = mods;
        globalSlider.visible = tab == Tab.SIZE;
        for (ButtonWidget w : sizeWidgets) w.visible = tab == Tab.SIZE;
    }

    private List<Entry> visibleEntries() {
        List<Entry> out = new ArrayList<>();
        String q = search.trim().toLowerCase();
        for (Entry e : entries) {
            if (q.isEmpty() || e.name().toLowerCase().contains(q)) out.add(e);
        }
        return out;
    }

    private int activeCount() {
        int n = 0;
        for (Entry e : entries) if (e.real() && e.on().getAsBoolean()) n++;
        return n;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        float t = Math.min(1f, (System.currentTimeMillis() - openedAt) / (float) ANIM_MS);
        float ease = 1f - (1f - t) * (1f - t);
        int lift = (int) ((1f - ease) * 10f);
        int y0 = py + lift;

        ctx.fill(0, 0, this.width, this.height, (int) (0x90 * ease) << 24);
        Ui.panel(ctx, px, y0, pw, ph);
        ctx.fill(px, y0, px + SIDE_W, y0 + ph, Ui.SIDE_BG);

        // Logo
        ctx.fill(px + 18, y0 + 18, px + 38, y0 + 38, Ui.ACCENT);
        ctx.drawText(this.textRenderer, "VORTEX", px + 46, y0 + 20, Ui.TEXT, false);
        ctx.drawText(this.textRenderer, "MOD", px + 46 + 40, y0 + 20, Ui.ACCENT, false);

        // Seitenleiste
        int ty = y0 + 60;
        for (Tab t2 : Tab.values()) {
            boolean active = t2 == tab;
            boolean hover = Ui.inside(mouseX, mouseY, px + 12, ty, SIDE_W - 24, 30);
            if (active) ctx.fill(px + 12, ty, px + SIDE_W - 12, ty + 30, Ui.CARD_BG);
            else if (hover) ctx.fill(px + 12, ty, px + SIDE_W - 12, ty + 30, 0x14FFFFFF);
            if (active) ctx.fill(px + 12, ty, px + 14, ty + 30, Ui.ACCENT);
            ctx.drawStrokedRectangle(px + 26, ty + 9, 12, 12, active ? Ui.ACCENT : Ui.MUTED);
            ctx.drawText(this.textRenderer, t2.label, px + 48, ty + 11, active ? Ui.TEXT : Ui.MUTED, false);
            ty += 36;
        }

        // Fußzeile: Tasten
        ctx.drawText(this.textRenderer, "Right Ctrl", px + 24, y0 + ph - 22, Ui.MUTED, false);
        ctx.drawText(this.textRenderer, "ESC", px + SIDE_W - 42, y0 + ph - 22, Ui.MUTED, false);

        // Kopfzeile
        int cx = px + SIDE_W + 20;
        int cw = pw - SIDE_W - 40;
        ctx.drawText(this.textRenderer, tab.label, cx, y0 + 18, Ui.TEXT, false);
        ctx.drawText(this.textRenderer, tab.sub, cx, y0 + 32, Ui.MUTED, false);
        ctx.drawText(this.textRenderer, "x", px + pw - 24, y0 + 18, Ui.MUTED, false);

        if (tab == Tab.MODS) {
            renderMods(ctx, mouseX, mouseY, cx, cw, y0);
        } else if (tab == Tab.SIZE) {
            renderSize(ctx, cx, cw, y0);
        } else {
            ctx.drawCenteredTextWithShadow(this.textRenderer, "Noch nicht verfügbar", px + SIDE_W + pw / 2 - SIDE_W / 2,
                    y0 + ph / 2, Ui.MUTED);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    private void renderMods(DrawContext ctx, int mouseX, int mouseY, int cx, int cw, int y0) {
        // Suchfeld-Rahmen und Chips
        int sy = y0 + 72;
        ctx.fill(cx, sy, cx + cw - 110, sy + 22, Ui.CARD_BG);
        if (search.isEmpty()) ctx.drawText(this.textRenderer, "Search mods...", cx + 8, sy + 7, Ui.MUTED, false);
        String chip = activeCount() + " active";
        int chipX = cx + cw - 170 - 6 - this.textRenderer.getWidth(chip) - 12;
        ctx.fill(chipX, sy + 4, chipX + this.textRenderer.getWidth(chip) + 12, sy + 18, Ui.CHIP_BG);
        ctx.drawText(this.textRenderer, chip, chipX + 6, sy + 7, Ui.ACCENT, false);
        ctx.fill(cx + cw - 104, sy, cx + cw, sy + 22, Ui.CARD_BG);
        ctx.drawText(this.textRenderer, "HUD editor", cx + cw - 96, sy + 7, Ui.MUTED, false);

        // Kacheln
        int cardW = (cw - 2 * GAP) / 3;
        List<Entry> list = visibleEntries();
        for (int i = 0; i < list.size(); i++) {
            Entry e = list.get(i);
            int x = cx + (i % 3) * (cardW + GAP);
            int y = y0 + 108 + (i / 3) * (CARD_H + GAP);
            boolean hover = Ui.inside(mouseX, mouseY, x, y, cardW, CARD_H);
            boolean on = e.on().getAsBoolean();
            ctx.fill(x, y, x + cardW, y + CARD_H, hover ? Ui.CARD_HOVER : Ui.CARD_BG);
            ctx.drawStrokedRectangle(x, y, cardW, CARD_H, on ? Ui.ACCENT : Ui.BORDER);
            ctx.fill(x + 10, y + 10, x + 30, y + 30, e.color());
            ctx.drawText(this.textRenderer, e.name().substring(0, 1), x + 16, y + 15, Ui.TEXT, false);
            if (e.real()) {
                Ui.toggle(ctx, x + cardW - 36, y + 10, on);
            } else {
                ctx.drawText(this.textRenderer, "bald", x + cardW - 30, y + 12, Ui.MUTED, false);
            }
            ctx.drawText(this.textRenderer, e.name(), x + 10, y + 36, Ui.TEXT, false);
            ctx.drawText(this.textRenderer, e.desc(), x + 10, y + 46, Ui.MUTED, false);
        }
    }

    private void renderSize(DrawContext ctx, int cx, int cw, int y0) {
        ctx.fill(cx, y0 + 60, cx + cw, y0 + 100, Ui.PREVIEW_BG);
        ctx.fill(cx, y0 + 88, cx + cw, y0 + 100, Ui.GROUND);
        int slot = cw / 3;
        for (int i = 0; i < previewStacks.length; i++) {
            ctx.drawItem(previewStacks[i], cx + i * slot + slot / 2 - 8, y0 + 72);
        }
        ctx.drawText(this.textRenderer, "Global: " + Ui.percent(config.globalScale), cx, y0 + 176, Ui.MUTED, false);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x();
        double my = click.y();
        int y0 = py;
        int ty = y0 + 60;
        for (Tab t2 : Tab.values()) {
            if (Ui.inside(mx, my, px + 12, ty, SIDE_W - 24, 30)) {
                tab = t2;
                updateVisibility();
                return true;
            }
            ty += 36;
        }
        if (Ui.inside(mx, my, px + pw - 30, y0 + 12, 20, 20)) {
            this.close();
            return true;
        }
        if (tab == Tab.MODS) {
            int cx = px + SIDE_W + 20;
            int cw = pw - SIDE_W - 40;
            int cardW = (cw - 2 * GAP) / 3;
            List<Entry> list = visibleEntries();
            for (int i = 0; i < list.size(); i++) {
                Entry e = list.get(i);
                int x = cx + (i % 3) * (cardW + GAP);
                int y = y0 + 108 + (i / 3) * (CARD_H + GAP);
                if (e.real() && Ui.inside(mx, my, x, y, cardW, CARD_H)) {
                    e.toggle().run();
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
