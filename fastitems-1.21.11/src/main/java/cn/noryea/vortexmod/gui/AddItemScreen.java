package cn.noryea.vortexmod.gui;

import cn.noryea.vortexmod.config.VortexModConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/** Search all items by name or id and add one to the individual size list. */
public class AddItemScreen extends Screen {
    private static final int PANEL_W = 360;
    private static final int PANEL_H = 252;
    private static final int SLOTS = 7;
    private static final int SLOT_Y = 56;
    private static final int SLOT_H = 22;

    private record Entry(String id, String name, String searchText, ItemStack stack) {
    }

    private final Screen parent;
    private final Consumer<String> onPicked;
    private final VortexModConfig config = VortexModConfig.get();
    private final List<Entry> all = new ArrayList<>();
    private List<Entry> filtered = List.of();
    private final ButtonWidget[] slots = new ButtonWidget[SLOTS];
    private ButtonWidget previous;
    private ButtonWidget next;
    private TextFieldWidget search;
    private String query = "";
    private int page = 0;
    private int px;
    private int py;

    public AddItemScreen(Screen parent, Consumer<String> onPicked) {
        super(Text.translatable("vortex_mod.add.title"));
        this.parent = parent;
        this.onPicked = onPicked;
        for (Item item : Registries.ITEM) {
            if (item == Items.AIR) {
                continue;
            }
            String id = Registries.ITEM.getId(item).toString();
            ItemStack stack = new ItemStack(item);
            String name = stack.getName().getString();
            this.all.add(new Entry(id, name, (name + " " + id).toLowerCase(Locale.ROOT), stack));
        }
        this.all.sort(Comparator.comparing(Entry::name, String.CASE_INSENSITIVE_ORDER));
    }

    @Override
    protected void init() {
        this.px = (this.width - PANEL_W) / 2;
        this.py = Math.max(2, (this.height - PANEL_H) / 2);

        this.addDrawable((ctx, mouseX, mouseY, delta) -> this.drawPanel(ctx));

        this.search = new TextFieldWidget(this.textRenderer, this.px + 10, this.py + 30, PANEL_W - 20, 20,
                Text.translatable("vortex_mod.add.search"));
        this.search.setPlaceholder(Text.translatable("vortex_mod.add.search"));
        this.search.setMaxLength(64);
        this.search.setText(this.query);
        this.search.setChangedListener(text -> {
            this.query = text;
            this.page = 0;
            this.refresh();
        });
        this.addDrawableChild(this.search);
        this.setInitialFocus(this.search);

        for (int i = 0; i < SLOTS; i++) {
            int slot = i;
            this.slots[i] = this.addDrawableChild(ButtonWidget.builder(Text.empty(), button -> this.pick(slot))
                    .dimensions(this.px + 10, this.py + SLOT_Y + i * SLOT_H, PANEL_W - 20, 20)
                    .build());
        }

        int bottomY = this.py + 224;
        this.previous = this.addDrawableChild(ButtonWidget.builder(Text.literal("<"), button -> {
            this.page--;
            this.refresh();
        }).dimensions(this.px + 10, bottomY, 40, 20).build());
        this.next = this.addDrawableChild(ButtonWidget.builder(Text.literal(">"), button -> {
            this.page++;
            this.refresh();
        }).dimensions(this.px + PANEL_W - 50, bottomY, 40, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.translatable("vortex_mod.add.cancel"), button -> this.close())
                .dimensions(this.px + 120, bottomY, PANEL_W - 240, 20).build());

        // item icons go on top of the slot buttons
        this.addDrawable((ctx, mouseX, mouseY, delta) -> this.drawIcons(ctx));

        this.refresh();
    }

    private int pageCount() {
        return Math.max(1, (this.filtered.size() + SLOTS - 1) / SLOTS);
    }

    private void refresh() {
        String q = this.query.trim().toLowerCase(Locale.ROOT);
        List<Entry> result = new ArrayList<>();
        for (Entry entry : this.all) {
            if (this.config.itemScales.containsKey(entry.id())) {
                continue; // already in the list
            }
            if (q.isEmpty() || entry.searchText().contains(q)) {
                result.add(entry);
            }
        }
        this.filtered = result;
        this.page = Math.max(0, Math.min(this.page, this.pageCount() - 1));

        for (int i = 0; i < SLOTS; i++) {
            int index = this.page * SLOTS + i;
            ButtonWidget button = this.slots[i];
            if (index < this.filtered.size()) {
                Entry entry = this.filtered.get(index);
                button.visible = true;
                button.setMessage(Text.literal(entry.name())
                        .append(Text.literal("   " + entry.id()).formatted(Formatting.DARK_GRAY)));
            } else {
                button.visible = false;
            }
        }
        this.previous.active = this.page > 0;
        this.next.active = this.page < this.pageCount() - 1;
    }

    private void pick(int slot) {
        int index = this.page * SLOTS + slot;
        if (index >= this.filtered.size()) {
            return;
        }
        String id = this.filtered.get(index).id();
        this.config.setItemScale(id, VortexModConfig.DEFAULT_ITEM_SCALE);
        this.onPicked.accept(id);
        this.close();
    }

    private void drawPanel(DrawContext ctx) {
        Ui.panel(ctx, this.px, this.py, PANEL_W, PANEL_H);
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, this.px + PANEL_W / 2, this.py + 9, Ui.TEXT);
        if (this.filtered.isEmpty()) {
            ctx.drawCenteredTextWithShadow(this.textRenderer, Text.translatable("vortex_mod.add.none"),
                    this.px + PANEL_W / 2, this.py + SLOT_Y + 40, Ui.MUTED);
        }
        ctx.drawCenteredTextWithShadow(this.textRenderer,
                Text.translatable("vortex_mod.page", this.page + 1, this.pageCount()),
                this.px + PANEL_W / 2, this.py + 212, Ui.MUTED);
    }

    private void drawIcons(DrawContext ctx) {
        for (int i = 0; i < SLOTS; i++) {
            int index = this.page * SLOTS + i;
            if (index < this.filtered.size()) {
                ctx.drawItem(this.filtered.get(index).stack(), this.px + 14, this.py + SLOT_Y + i * SLOT_H + 2);
            }
        }
    }

    @Override
    public void close() {
        this.client.setScreen(this.parent);
    }
}
