package com.swordex;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public final class GrandForgeScreen extends AbstractContainerScreen<GrandForgeMenu> {
    private int selectedRecipe = 70;
    private SwordexUi.ModernButton recipeButton;

    public GrandForgeScreen(GrandForgeMenu menu, Inventory inventory,
            Component title) {
        super(menu, inventory, title);
        imageWidth = 405;
        imageHeight = 220;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(SwordexUi.flag(leftPos + imageWidth - 92,
                topPos + 9, false, this::rebuildWidgets));
        addRenderableWidget(SwordexUi.flag(leftPos + imageWidth - 48,
                topPos + 9, true, this::rebuildWidgets));
        addRenderableWidget(SwordexUi.secondary(leftPos + 226, topPos + 76,
                20, 18, Component.literal("‹"), () -> selectRecipe(-1)));
        recipeButton = addRenderableWidget(SwordexUi.accent(leftPos + 249,
                topPos + 76, 122, 18, recipeButtonLabel(), this::autoFill,
                SwordRarity.of(selectedRecipe).color()));
        addRenderableWidget(SwordexUi.secondary(leftPos + 374, topPos + 76,
                20, 18, Component.literal("›"), () -> selectRecipe(1)));
    }

    private Component recipeButtonLabel() {
        return Component.literal(SwordexLanguage.text("Авто: меч ", "Auto: sword ")
                + String.format("%03d", selectedRecipe + 1));
    }

    private void selectRecipe(int direction) {
        selectedRecipe = Math.max(70, Math.min(99, selectedRecipe + direction));
        rebuildWidgets();
    }

    private void autoFill() {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,
                    selectedRecipe);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick,
            int mouseX, int mouseY) {
        SwordexUi.panel(graphics, leftPos, topPos, imageWidth, imageHeight,
                Component.literal(SwordexLanguage.text(
                        "ВЕЛИКАЯ КУЗНЯ 9×9", "GRAND FORGE 9×9")),
                SwordexLanguage.text("Сложные рецепты клинков 071–100",
                        "Advanced recipes for blades 071–100"));
        SwordexUi.card(graphics, leftPos + 8, topPos + 42, 171, 170,
                SwordexUi.PURPLE);
        SwordexUi.card(graphics, leftPos + 218, topPos + 42, 179, 54,
                SwordexUi.CYAN);
        SwordexUi.card(graphics, leftPos + 218, topPos + 102, 179, 110,
                SwordexUi.GOLD);
        SwordexUi.slot(graphics, leftPos + 180, topPos + 108, 24, true);

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                SwordexUi.slot(graphics, leftPos + 12 + col * 18,
                        topPos + 47 + row * 18, 18, false);
            }
        }
        drawRecipeValidation(graphics);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                SwordexUi.slot(graphics, leftPos + 226 + col * 18,
                        topPos + 127 + row * 18, 18, false);
            }
        }
        for (int col = 0; col < 9; col++) {
            SwordexUi.slot(graphics, leftPos + 226 + col * 18,
                    topPos + 185, 18, false);
        }
        graphics.drawString(font, Component.literal("→"), leftPos + 166,
                topPos + 116, SwordexUi.PURPLE_BRIGHT);
        graphics.drawString(font, Component.literal(SwordexLanguage.text(
                        "ТОЧНАЯ СБОРКА", "PRECISE ASSEMBLY")),
                leftPos + 228, topPos + 50, SwordexUi.CYAN);
        graphics.drawString(font, Component.literal(forgeStatus()),
                leftPos + 228, topPos + 65, 0xFFAAB5BE);
        graphics.drawString(font, Component.literal(SwordexLanguage.text(
                        "ИНВЕНТАРЬ", "INVENTORY")),
                leftPos + 228, topPos + 106, SwordexUi.GOLD);
        drawForgeProgress(graphics);
    }

    private String forgeStatus() {
        if (matchesSelected()) {
            return menu.craftProgress() >= 100
                    ? SwordexLanguage.text("МЕЧ ГОТОВ", "SWORD READY")
                    : SwordexLanguage.text("КОВКА: ", "FORGING: ")
                    + menu.craftProgress() + "%";
        }
        if (hasWrongIngredients()) {
            return SwordexLanguage.text("ЕСТЬ ОШИБКИ В СХЕМЕ",
                    "RECIPE HAS ERRORS");
        }
        return SwordexLanguage.text("Выберите схему или заполните вручную",
                "Select a layout or fill it manually");
    }

    private boolean matchesSelected() {
        SwordDefinition definition = SwordexMod.DEFINITIONS.get(selectedRecipe);
        for (int cell = 0; cell < GrandForgeMenu.GRID_SIZE; cell++) {
            ItemStack stack = menu.getSlot(cell).getItem();
            var required = definition.ingredientAt(cell);
            if (required == net.minecraft.world.item.Items.AIR) {
                if (!stack.isEmpty()) return false;
            } else if (!stack.is(required)) {
                return false;
            }
        }
        return true;
    }

    private boolean hasWrongIngredients() {
        SwordDefinition definition = SwordexMod.DEFINITIONS.get(selectedRecipe);
        for (int cell = 0; cell < GrandForgeMenu.GRID_SIZE; cell++) {
            ItemStack stack = menu.getSlot(cell).getItem();
            var required = definition.ingredientAt(cell);
            if (!stack.isEmpty() && (required == net.minecraft.world.item.Items.AIR
                    || !stack.is(required))) return true;
        }
        return false;
    }

    private void drawRecipeValidation(GuiGraphics graphics) {
        SwordDefinition definition = SwordexMod.DEFINITIONS.get(selectedRecipe);
        for (int cell = 0; cell < GrandForgeMenu.GRID_SIZE; cell++) {
            int row = cell / 9;
            int col = cell % 9;
            int x = leftPos + 12 + col * 18;
            int y = topPos + 47 + row * 18;
            ItemStack stack = menu.getSlot(cell).getItem();
            var required = definition.ingredientAt(cell);
            int color;
            if (!stack.isEmpty() && stack.is(required)) color = 0xFF67E480;
            else if (!stack.isEmpty()) color = 0xFFFF626A;
            else if (required != net.minecraft.world.item.Items.AIR) color = 0x88FFC857;
            else continue;
            graphics.fill(x, y, x + 18, y + 1, color);
            graphics.fill(x, y + 17, x + 18, y + 18, color);
            graphics.fill(x, y, x + 1, y + 18, color);
            graphics.fill(x + 17, y, x + 18, y + 18, color);
        }
    }

    private void drawForgeProgress(GuiGraphics graphics) {
        int x = leftPos + 228;
        int y = topPos + 116;
        int width = 158;
        graphics.fill(x, y, x + width, y + 5, 0xFF080C12);
        int progress = matchesSelected() ? menu.craftProgress() : 0;
        graphics.fill(x + 1, y + 1,
                x + 1 + Math.round((width - 2) * progress / 100.0F),
                y + 4, SwordRarity.of(selectedRecipe).color());
        if (progress > 0 && progress < 100) {
            long frame = System.currentTimeMillis() / 80L;
            for (int spark = 0; spark < 5; spark++) {
                int sx = leftPos + 184 + (int) ((frame * 7 + spark * 11) % 18);
                int sy = topPos + 109 + (int) ((frame * 5 + spark * 7) % 20);
                graphics.fill(sx, sy, sx + 2, sy + 2,
                        spark % 2 == 0 ? SwordexUi.GOLD : SwordexUi.PURPLE_BRIGHT);
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        // Labels are integrated into the cards above.
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY,
            float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
