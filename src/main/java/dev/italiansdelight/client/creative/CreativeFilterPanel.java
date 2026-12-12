package dev.italiansdelight.client.creative;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Screen-local sidebar: five scrollable categories plus the pinned All button. */
public final class CreativeFilterPanel {
    private static final int SIZE = 18;
    private static final int STEP = 19;
    private static final int ARROW_HEIGHT = 10;
    private static final int MAX_ROWS = 5;
    private static final CreativeCategory[] CATEGORIES = CreativeCategory.values();

    private final int x, y, rows, bottom;
    private final Consumer<CreativeCategory> onSelect;
    private final List<FilterButton> filters = new ArrayList<>();
    private final FilterButton all;
    private final Button up, down;
    private CreativeCategory selected;
    private int offset;
    private boolean visible;

    public static boolean fits(int left, int imageHeight) {
        return left >= SIZE + 4 && availableRows(imageHeight) >= 1;
    }

    private static int availableRows(int imageHeight) {
        return Math.min(MAX_ROWS, (imageHeight - STEP - 2 * (ARROW_HEIGHT + 1)) / STEP);
    }

    public CreativeFilterPanel(int left, int top, int imageHeight,
                               CreativeCategory selected, int offset,
                               Consumer<AbstractWidget> add,
                               Consumer<CreativeCategory> onSelect) {
        this.x = left - SIZE - 3;
        this.y = top;
        this.rows = availableRows(imageHeight);
        this.selected = selected;
        this.offset = Math.max(0, Math.min(offset, maxOffset()));
        this.onSelect = onSelect;
        all = new FilterButton(x, y, CreativeCategory.ALL, this::choose);
        add.accept(all);
        int upY = y + STEP;
        up = Button.builder(Component.literal("▲"), b -> scroll(-1))
                .bounds(x, upY, SIZE, ARROW_HEIGHT).build();
        up.setTooltip(Tooltip.create(Component.translatable("creative.italiansdelight.filter.previous")));
        add.accept(up);

        int firstY = upY + ARROW_HEIGHT + 1;
        for (int i = 1; i < CATEGORIES.length; i++) {
            FilterButton button = new FilterButton(x, firstY, CATEGORIES[i], this::choose);
            filters.add(button);
            add.accept(button);
        }
        int downY = firstY + rows * STEP;
        down = Button.builder(Component.literal("▼"), b -> scroll(1))
                .bounds(x, downY, SIZE, ARROW_HEIGHT).build();
        down.setTooltip(Tooltip.create(Component.translatable("creative.italiansdelight.filter.next")));
        add.accept(down);
        bottom = downY + ARROW_HEIGHT;
        refreshWidgets();
    }

    public int offset() {
        return offset;
    }

    private int maxOffset() {
        return Math.max(0, CATEGORIES.length - 1 - rows);
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
        refreshWidgets();
    }

    public boolean contains(double mouseX, double mouseY) {
        return visible && mouseX >= x && mouseX < x + SIZE
                && mouseY >= y && mouseY < bottom;
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (!contains(mouseX, mouseY) || amount == 0) return false;
        scroll(amount > 0 ? -1 : 1);
        return true;
    }

    private void scroll(int delta) {
        offset = Math.max(0, Math.min(maxOffset(), offset + delta));
        refreshWidgets();
    }

    private void choose(CreativeCategory category) {
        if (!visible || selected == category) return;
        selected = category;
        refreshWidgets();
        onSelect.accept(category);
    }

    private void refreshWidgets() {
        all.visible = visible;
        all.active = visible;
        all.selected = selected == CreativeCategory.ALL;
        up.visible = down.visible = visible;
        up.active = visible && offset > 0;
        down.active = visible && offset < maxOffset();
        int firstY = y + STEP + ARROW_HEIGHT + 1;
        for (int i = 0; i < filters.size(); i++) {
            FilterButton button = filters.get(i);
            boolean shown = visible && i >= offset && i < offset + rows;
            button.visible = shown;
            button.active = shown;
            if (!shown) button.setFocused(false);
            button.selected = selected == button.category;
            if (shown) button.setY(firstY + (i - offset) * STEP);
        }
        if (!visible) {
            all.setFocused(false);
            up.setFocused(false);
            down.setFocused(false);
        }
    }

    private static final class FilterButton extends Button {
        private final CreativeCategory category;
        private final ItemStack icon;
        private boolean selected;

        private FilterButton(int x, int y, CreativeCategory category,
                             Consumer<CreativeCategory> select) {
            super(x, y, SIZE, SIZE, category.label(), b -> select.accept(category), DEFAULT_NARRATION);
            this.category = category;
            this.icon = category.icon();
            setTooltip(Tooltip.create(category.label()));
        }

        @Override
        public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
            int x = getX(), y = getY();
            // Original pixel-aligned vanilla-style bevel.
            graphics.fill(x, y, x + SIZE, y + SIZE, selected ? 0xFFE7C16A : 0xFF373737);
            graphics.fill(x + 1, y + 1, x + SIZE - 1, y + SIZE - 1,
                    selected ? 0xFFE8E8E8 : isHoveredOrFocused() ? 0xFFCECECE : 0xFFABABAB);
            graphics.fakeItem(icon, x + 1, y + 1);
        }
    }
}
