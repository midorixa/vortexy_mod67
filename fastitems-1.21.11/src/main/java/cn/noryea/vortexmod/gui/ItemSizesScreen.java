package cn.noryea.vortexmod.gui;

import cn.noryea.vortexmod.config.VortexModConfig;
import cn.noryea.vortexmod.util.ItemLookup;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

/** Individual sizes per item type, e.g. shrink cobblestone and rotten flesh so they stop cluttering the floor. */
public class ItemSizesScreen extends Screen {
    private static final int PANEL_W = 360;
    private static final int PANEL_H = 252;
    private static final int ROWS = 5;
    private static final int ROW_H = 28;

    private final Screen parent;
    private final VortexModConfig config = VortexModConfig.get();
    private final List<String> pageIds = new ArrayList<>();
    private final List<ItemStack> pageStacks = new ArrayList<>();
    private final List<String> pageNames = new ArrayList<>();
    private int page = 0;
    private String focusId;
    private int pageCount = 1;
    private int px;
    private int py;

    public ItemSizesScreen(Screen parent) {
        super(Text.translatable("vortex_mod.sizes.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.px = (this.width - PANEL_W) / 2;
        this.py = Math.max(2, (this.height - PANEL_H) / 2);

        List<String> ids = new ArrayList<>(this.config.itemScales.keySet());
        this.pageCount = Math.max(1, (ids.size() + ROWS - 1) / ROWS);
        if (this.focusId != null) {
            int index = ids.indexOf(this.focusId);
            if (index >= 0) {
                this.page = index / ROWS;
            }
            this.focusId = null;
        }
        this.page = Math.max(0, Math.min(this.page, this.pageCount - 1));

        this.pageIds.clear();
        this.pageStacks.clear();
        this.pageNames.clear();

        this.addDrawable((ctx, mouseX, mouseY, delta) -> this.drawPanel(ctx));

        int start = this.page * ROWS;
        for (int row = 0; row < ROWS && start + row < ids.size(); row++) {
            String id = ids.get(start + row);
            Item item = ItemLookup.find(id);
            ItemStack stack = item == null ? ItemStack.EMPTY : new ItemStack(item);
            this.pageIds.add(id);
            this.pageStacks.add(stack);
            this.pageNames.add(item == null ? id : stack.getName().getString());

            int y = this.py + 46 + row * ROW_H;
            this.addDrawableChild(new ScaleSlider(this.px + 168, y, 142, 20, null,
                    this.config.itemScales.get(id), value -> this.config.setItemScale(id, value)));
            this.addDrawableChild(ButtonWidget.builder(Text.literal("X").formatted(Formatting.RED), button -> {
                        this.config.removeItemScale(id);
                        this.clearAndInit();
                    })
                    .dimensions(this.px + 316, y, 20, 20)
                    .tooltip(Tooltip.of(Text.translatable("vortex_mod.sizes.remove")))
                    .build());
        }

        int pagingY = this.py + 46 + ROWS * ROW_H + 4;
        ButtonWidget previous = this.addDrawableChild(ButtonWidget.builder(Text.literal("<"), button -> {
            this.page--;
            this.clearAndInit();
        }).dimensions(this.px + 10, pagingY, 30, 20).build());
        previous.active = this.page > 0;
        ButtonWidget next = this.addDrawableChild(ButtonWidget.builder(Text.literal(">"), button -> {
            this.page++;
            this.clearAndInit();
        }).dimensions(this.px + PANEL_W - 40, pagingY, 30, 20).build());
        next.active = this.page < this.pageCount - 1;

        int actionsY = pagingY + 26;
        this.addDrawableChild(ButtonWidget.builder(Text.translatable("vortex_mod.sizes.add"),
                        button -> this.client.setScreen(new AddItemScreen(this, this::onItemAdded)))
                .dimensions(this.px + 10, actionsY, 110, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.translatable("vortex_mod.sizes.held"), button -> this.addHeldItem())
                .dimensions(this.px + 125, actionsY, 110, 20)
                .tooltip(Tooltip.of(Text.translatable("vortex_mod.sizes.held.tooltip")))
                .build());
        this.addDrawableChild(ButtonWidget.builder(Text.translatable("vortex_mod.sizes.back"), button -> this.close())
                .dimensions(this.px + 240, actionsY, 110, 20).build());
    }

    private void onItemAdded(String id) {
        this.focusId = id;
    }

    private void addHeldItem() {
        if (this.client == null || this.client.player == null) {
            return;
        }
        ItemStack held = this.client.player.getMainHandStack();
        if (held.isEmpty()) {
            return;
        }
        String id = Registries.ITEM.getId(held.getItem()).toString();
        if (!this.config.itemScales.containsKey(id)) {
            this.config.setItemScale(id, VortexModConfig.DEFAULT_ITEM_SCALE);
        }
        this.focusId = id;
        this.clearAndInit();
    }

    private void drawPanel(DrawContext ctx) {
        Ui.panel(ctx, this.px, this.py, PANEL_W, PANEL_H);
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, this.px + PANEL_W / 2, this.py + 9, Ui.TEXT);
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.translatable("vortex_mod.sizes.info"),
                this.px + PANEL_W / 2, this.py + 28, Ui.MUTED);

        if (this.pageIds.isEmpty()) {
            ctx.drawCenteredTextWithShadow(this.textRenderer, Text.translatable("vortex_mod.sizes.empty"),
                    this.px + PANEL_W / 2, this.py + 46 + ROWS * ROW_H / 2 - 4, Ui.MUTED);
        }

        for (int row = 0; row < this.pageIds.size(); row++) {
            int y = this.py + 46 + row * ROW_H;
            ctx.fill(this.px + 10, y - 3, this.px + PANEL_W - 10, y + 23, Ui.ROW_BG);
            ItemStack stack = this.pageStacks.get(row);
            if (!stack.isEmpty()) {
                ctx.drawItem(stack, this.px + 14, y + 2);
            }
            String name = this.textRenderer.trimToWidth(this.pageNames.get(row), 120);
            ctx.drawTextWithShadow(this.textRenderer, name, this.px + 36, y + 6, Ui.TEXT);
        }

        ctx.drawCenteredTextWithShadow(this.textRenderer,
                Text.translatable("vortex_mod.page", this.page + 1, this.pageCount),
                this.px + PANEL_W / 2, this.py + 46 + ROWS * ROW_H + 10, Ui.MUTED);
    }

    @Override
    public void close() {
        this.client.setScreen(this.parent);
    }

    @Override
    public void removed() {
        VortexModConfig.save();
    }
}
