package com.swordex;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;

public final class GrandForgeScreen extends ContainerScreen<GrandForgeMenu> {
    private int selectedRecipe = 70;
    private Button autoButton;

    public GrandForgeScreen(GrandForgeMenu menu, PlayerInventory inventory, ITextComponent title) {
        super(menu, inventory, title);
        imageWidth = 410;
        imageHeight = 230;
        inventoryLabelX = 227;
        inventoryLabelY = 116;
    }

    @Override
    protected void init() {
        super.init();
        addButton(new Button(leftPos + 225, topPos + 42, 22, 20,
                new StringTextComponent("<"), button -> select(-1)));
        autoButton = addButton(new Button(leftPos + 250, topPos + 42, 130, 20,
                autoText(), button -> {
                    if (minecraft.gameMode != null) minecraft.gameMode
                            .handleInventoryButtonClick(menu.containerId, selectedRecipe);
                }));
        addButton(new Button(leftPos + 383, topPos + 42, 22, 20,
                new StringTextComponent(">"), button -> select(1)));
    }

    private void select(int direction) {
        selectedRecipe = 70 + Math.floorMod(selectedRecipe - 70 + direction, 30);
        if (autoButton != null) autoButton.setMessage(autoText());
    }

    private StringTextComponent autoText() {
        return new StringTextComponent(SwordexLanguage.text("Авто: меч ", "Auto: sword ")
                + String.format("%03d", selectedRecipe + 1));
    }

    @Override
    protected void renderBg(MatrixStack matrices, float partialTick, int mouseX, int mouseY) {
        AbstractGui.fill(matrices, leftPos, topPos, leftPos + imageWidth,
                topPos + imageHeight, 0xF0181420);
        AbstractGui.fill(matrices, leftPos, topPos, leftPos + 4,
                topPos + imageHeight, 0xFF9D59FF);
        AbstractGui.fill(matrices, leftPos + 8, topPos + 34,
                leftPos + imageWidth - 8, topPos + 35, 0xFF4D3B62);

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                int x = leftPos + 12 + col * 18;
                int y = topPos + 47 + row * 18;
                AbstractGui.fill(matrices, x, y, x + 18, y + 18, 0xFF6A587A);
                AbstractGui.fill(matrices, x + 1, y + 1, x + 17, y + 17, 0xFF292231);
            }
        }
        int outputX = leftPos + 183;
        int outputY = topPos + 111;
        AbstractGui.fill(matrices, outputX, outputY, outputX + 20, outputY + 20, 0xFF9D59FF);
        AbstractGui.fill(matrices, outputX + 1, outputY + 1, outputX + 19, outputY + 19, 0xFF292231);

        int startX = leftPos + 226;
        int startY = topPos + 127;
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++) {
            int x = startX + col * 18;
            int y = startY + row * 18;
            AbstractGui.fill(matrices, x, y, x + 18, y + 18, 0xFF5B4C68);
            AbstractGui.fill(matrices, x + 1, y + 1, x + 17, y + 17, 0xFF292231);
        }
        for (int col = 0; col < 9; col++) {
            int x = startX + col * 18;
            int y = startY + 58;
            AbstractGui.fill(matrices, x, y, x + 18, y + 18, 0xFF5B4C68);
            AbstractGui.fill(matrices, x + 1, y + 1, x + 17, y + 17, 0xFF292231);
        }

        int progress = Math.max(0, Math.min(100, menu.craftProgress()));
        AbstractGui.fill(matrices, leftPos + 225, topPos + 82,
                leftPos + 398, topPos + 90, 0xFF342B42);
        AbstractGui.fill(matrices, leftPos + 225, topPos + 82,
                leftPos + 225 + Math.round(173 * progress / 100.0F), topPos + 90, 0xFF9D59FF);
    }

    @Override
    protected void renderLabels(MatrixStack matrices, int mouseX, int mouseY) {
        font.draw(matrices, SwordexLanguage.text("Великая кузня Swordex 9×9",
                "Swordex Grand Forge 9×9"), 13, 13, 0xFFEEDFFF);
        font.draw(matrices, SwordexLanguage.text("Сетка 9×9", "9×9 crafting grid"),
                13, 37, 0xFFC9B7D8);
        font.draw(matrices, SwordexLanguage.text("Прогресс ковки", "Forging progress"),
                225, 69, 0xFFC9B7D8);
        font.draw(matrices, SwordexLanguage.text("Инвентарь", "Inventory"),
                inventoryLabelX, inventoryLabelY, 0xFFC9B7D8);
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float partialTicks) {
        renderBackground(matrices);
        super.render(matrices, mouseX, mouseY, partialTicks);
        renderTooltip(matrices, mouseX, mouseY);
    }
}
