package com.mobmoney;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class ShopScreen extends Screen {
    private static final int COLS = 9, ROWS = 5, CELL = 20;

    private final List<Integer> filtered = new ArrayList<>();
    private EditBox search;
    private boolean selling;
    private int page;
    private int left, top;

    public ShopScreen() {
        super(Component.translatable("mobmoney.shop"));
    }

    @Override
    protected void init() {
        left = (width - COLS * CELL) / 2;
        top = Math.max(60, (height - ROWS * CELL) / 2);
        addRenderableWidget(Button.builder(Component.translatable("mobmoney.buy_tab"), b -> switchTab(false))
                .bounds(left, top - 46, 88, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("mobmoney.sell_tab"), b -> switchTab(true))
                .bounds(left + 92, top - 46, 88, 20).build());
        search = new EditBox(font, left, top - 22, COLS * CELL, 18, Component.translatable("mobmoney.search"));
        search.setHint(Component.translatable("mobmoney.search"));
        search.setResponder(s -> filter());
        addRenderableWidget(search);
        addRenderableWidget(Button.builder(Component.literal("<"), b -> turn(-1))
                .bounds(left, top + ROWS * CELL + 4, 30, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> turn(1))
                .bounds(left + COLS * CELL - 30, top + ROWS * CELL + 4, 30, 20).build());
        filter();
    }

    private void switchTab(boolean sell) {
        selling = sell;
        page = 0;
        search.visible = !sell;
    }

    private void filter() {
        filtered.clear();
        page = 0;
        String q = search.getValue().toLowerCase(Locale.ROOT).trim();
        for (int i = 0; i < ClientData.entries.size(); i++) {
            ItemStack s = ClientData.entries.get(i).stack();
            String text = s.getHoverName().getString() + " " + BuiltInRegistries.ITEM.getKey(s.getItem());
            // الجرعات وكتب التطوير: البحث أيضا في الوصف
            if (!q.isEmpty() && !text.toLowerCase(Locale.ROOT).contains(q) && !tooltipContains(s, q)) continue;
            filtered.add(i);
        }
    }

    private boolean tooltipContains(ItemStack stack, String q) {
        if (!stack.is(net.minecraft.world.item.Items.ENCHANTED_BOOK)) return false;
        for (Component line : getTooltipFromItem(minecraft, stack)) {
            if (line.getString().toLowerCase(Locale.ROOT).contains(q)) return true;
        }
        return false;
    }

    /** خانات المخزون (تبويب البيع) أو أرقام السلع (تبويب الشراء). */
    private List<Integer> shown() {
        if (!selling) return filtered;
        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < minecraft.player.getInventory().getContainerSize(); i++) {
            if (!minecraft.player.getInventory().getItem(i).isEmpty()) slots.add(i);
        }
        return slots;
    }

    private int pages() {
        return Math.max(1, (shown().size() + COLS * ROWS - 1) / (COLS * ROWS));
    }

    private void turn(int d) {
        page = Math.floorMod(page + d, pages());
    }

    private int indexAt(double mx, double my) {
        if (mx < left || my < top || mx >= left + COLS * CELL || my >= top + ROWS * CELL) return -1;
        int cell = (int) ((my - top) / CELL) * COLS + (int) ((mx - left) / CELL);
        int i = page * COLS * ROWS + cell;
        List<Integer> list = shown();
        return i < list.size() ? list.get(i) : -1;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        page = Math.min(page, pages() - 1);
        g.drawCenteredString(font, Component.translatable("mobmoney.hud",
                MobValues.money(ClientData.money), MobValues.money(ClientData.income)), width / 2, top - 58, 0xFFD700);

        List<Integer> list = shown();
        for (int cell = 0; cell < COLS * ROWS; cell++) {
            int x = left + cell % COLS * CELL;
            int y = top + cell / COLS * CELL;
            g.fill(x + 1, y + 1, x + CELL - 1, y + CELL - 1, 0x80000000);
            int i = page * COLS * ROWS + cell;
            if (i >= list.size()) continue;
            ItemStack stack = selling
                    ? minecraft.player.getInventory().getItem(list.get(i))
                    : ClientData.entries.get(list.get(i)).stack();
            g.renderItem(stack, x + 2, y + 2);
            g.renderItemDecorations(font, stack, x + 2, y + 2);
        }
        g.drawCenteredString(font, (page + 1) + " / " + pages(), width / 2, top + ROWS * CELL + 10, 0xFFFFFF);
        g.drawCenteredString(font, Component.translatable(selling ? "mobmoney.sell_help" : "mobmoney.buy_help"),
                width / 2, top + ROWS * CELL + 28, 0xAAAAAA);

        int hovered = indexAt(mouseX, mouseY);
        if (hovered >= 0) {
            ItemStack stack = selling
                    ? minecraft.player.getInventory().getItem(hovered)
                    : ClientData.entries.get(hovered).stack();
            List<Component> lines = new ArrayList<>(getTooltipFromItem(minecraft, stack));
            if (selling) {
                lines.add(Component.translatable("mobmoney.sell_price",
                        MobValues.money(ShopEntry.sellValue(ClientData.entries, stack))).withStyle(ChatFormatting.GREEN));
            } else {
                lines.add(Component.translatable("mobmoney.buy_price",
                        MobValues.money(ClientData.entries.get(hovered).buy())).withStyle(ChatFormatting.YELLOW));
            }
            g.renderComponentTooltip(font, lines, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int i = indexAt(mx, my);
        if (i >= 0 && button == 0) {
            if (selling) PacketDistributor.sendToServer(new Network.Sell(i, hasShiftDown()));
            else PacketDistributor.sendToServer(new Network.Buy(i, hasShiftDown()));
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        turn(scrollY > 0 ? -1 : 1);
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
