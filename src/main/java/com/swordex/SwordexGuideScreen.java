package com.swordex;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.text.StringTextComponent;

public final class SwordexGuideScreen extends Screen {
    private static final int PANEL_W = 430;
    private static final int PANEL_H = 242;
    private final Screen parent;
    private int selected;
    private boolean showForge;
    private Button pageButton;
    private int flagY;

    public SwordexGuideScreen(Screen parent) {
        super(new StringTextComponent("Swordex"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = (width - PANEL_W) / 2;
        int top = (height - PANEL_H) / 2;
        addButton(new Button(left + 14, top + 14, 76, 20,
                new StringTextComponent(SwordexLanguage.text("Кузня", "Forge")),
                button -> showForge = !showForge));
        addButton(new Button(left + 98, top + 14, 24, 20,
                new StringTextComponent("<"), button -> { showForge = false; selected = (selected + 99) % 100; }));
        pageButton = addButton(new Button(left + 125, top + 14, 96, 20,
                pageText(), button -> {}));
        addButton(new Button(left + 224, top + 14, 24, 20,
                new StringTextComponent(">"), button -> { showForge = false; selected = (selected + 1) % 100; }));
        flagY = top + 14;
        addButton(new Button(left + PANEL_W - 104, flagY, 38, 20,
                new StringTextComponent("RU"), button -> {
                    SwordexLanguage.setEnglish(false);
                }));
        addButton(new Button(left + PANEL_W - 62, flagY, 38, 20,
                new StringTextComponent("US"), button -> {
                    SwordexLanguage.setEnglish(true);
                }));
    }

    private StringTextComponent pageText() {
        return new StringTextComponent("#" + String.format("%03d", selected + 1) + " / 100");
    }

    @Override
    public void tick() {
        if (pageButton != null) pageButton.setMessage(pageText());
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 78 || keyCode == 256) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float partialTicks) {
        renderBackground(matrices);
        int left = (width - PANEL_W) / 2;
        int top = (height - PANEL_H) / 2;
        AbstractGui.fill(matrices, left, top, left + PANEL_W, top + PANEL_H, 0xF0181420);
        AbstractGui.fill(matrices, left, top, left + 4, top + PANEL_H, 0xFF9D59FF);
        AbstractGui.fill(matrices, left + 8, top + 43, left + PANEL_W - 8, top + 44, 0xFF4D3B62);
        drawFlags(matrices, left + PANEL_W - 104, flagY);

        if (showForge) renderForgeRecipe(matrices, left, top, mouseX, mouseY);
        else renderSwordRecipe(matrices, left, top, mouseX, mouseY);
        super.render(matrices, mouseX, mouseY, partialTicks);
    }

    private void renderSwordRecipe(MatrixStack matrices, int left, int top,
            int mouseX, int mouseY) {
        SwordDefinition definition = SwordexMod.DEFINITIONS.get(selected);
        SwordRarity rarity = SwordRarity.of(selected);
        font.draw(matrices, SwordDefinition.localizedName(selected), left + 16, top + 52,
                rarity.color() & 0xFFFFFF);
        font.draw(matrices, SwordexLanguage.text("Урон: ", "Damage: ")
                + String.format(java.util.Locale.ROOT, "%.1f", definition.damage()),
                left + 16, top + 66, 0xFFFF8B8B);
        font.draw(matrices, SwordAbilityCatalog.name(selected), left + 16, top + 82, 0xFF70D8FF);
        drawWrapped(matrices, SwordAbilityCatalog.description(selected),
                left + 16, top + 96, 194, 0xFFCBC3D4);

        int size = definition.usesNineByNineForge() ? 18 : 20;
        int grid = definition.usesNineByNineForge() ? 9 : 3;
        int gx = left + 226;
        int gy = top + 54;
        drawGrid(matrices, definition, gx, gy, size, grid, mouseX, mouseY);
        int outX = gx + grid * size + 25;
        int outY = gy + grid * size / 2 - 9;
        font.draw(matrices, "→", outX - 15, outY + 5, 0xFFFFFFFF);
        drawSlot(matrices, outX, outY, 20);
        ItemStack output = new ItemStack(SwordexMod.SWORDS.get(selected).get());
        minecraft.getItemRenderer().renderAndDecorateItem(output, outX + 2, outY + 2);
        if (inside(mouseX, mouseY, outX, outY, 20)) renderTooltip(matrices, output, mouseX, mouseY);
    }

    private void renderForgeRecipe(MatrixStack matrices, int left, int top,
            int mouseX, int mouseY) {
        font.draw(matrices, SwordexLanguage.text("Крафт Великой кузни 9×9",
                "Swordex Grand Forge recipe"), left + 16, top + 54, 0xFFC78BFF);
        drawWrapped(matrices, SwordexLanguage.text(
                "Лёгкий рецепт: обычный верстак и восемь блоков булыжника.",
                "Easy recipe: one crafting table and eight cobblestone blocks."),
                left + 16, top + 72, 180, 0xFFCBC3D4);
        int gx = left + 216;
        int gy = top + 72;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int x = gx + col * 24;
                int y = gy + row * 24;
                drawSlot(matrices, x, y, 22);
                ItemStack stack = new ItemStack(row == 1 && col == 1
                        ? Items.CRAFTING_TABLE : Items.COBBLESTONE);
                minecraft.getItemRenderer().renderAndDecorateItem(stack, x + 3, y + 3);
                if (inside(mouseX, mouseY, x, y, 22)) renderTooltip(matrices, stack, mouseX, mouseY);
            }
        }
        int outX = gx + 105;
        int outY = gy + 25;
        font.draw(matrices, "→", outX - 18, outY + 5, 0xFFFFFFFF);
        drawSlot(matrices, outX, outY, 22);
        ItemStack output = new ItemStack(SwordexMod.GRAND_FORGE_ITEM.get());
        minecraft.getItemRenderer().renderAndDecorateItem(output, outX + 3, outY + 3);
        if (inside(mouseX, mouseY, outX, outY, 22)) renderTooltip(matrices, output, mouseX, mouseY);
    }

    private void drawGrid(MatrixStack matrices, SwordDefinition definition,
            int gx, int gy, int size, int grid, int mouseX, int mouseY) {
        int offset = grid == 9 ? 0 : 3;
        for (int row = 0; row < grid; row++) {
            for (int col = 0; col < grid; col++) {
                int x = gx + col * size;
                int y = gy + row * size;
                drawSlot(matrices, x, y, size - 1);
                int cell = (row + offset) * 9 + col + offset;
                Item item = definition.ingredientAt(cell);
                if (item != Items.AIR) {
                    ItemStack stack = new ItemStack(item);
                    minecraft.getItemRenderer().renderAndDecorateItem(stack, x + 1, y + 1);
                    if (inside(mouseX, mouseY, x, y, size - 1)) renderTooltip(matrices, stack, mouseX, mouseY);
                }
            }
        }
    }

    private void drawSlot(MatrixStack matrices, int x, int y, int size) {
        AbstractGui.fill(matrices, x, y, x + size, y + size, 0xFF6A587A);
        AbstractGui.fill(matrices, x + 1, y + 1, x + size - 1, y + size - 1, 0xFF292231);
    }

    private void drawFlags(MatrixStack matrices, int x, int y) {
        int ruX = x + 3;
        AbstractGui.fill(matrices, ruX, y + 4, ruX + 13, y + 8, 0xFFFFFFFF);
        AbstractGui.fill(matrices, ruX, y + 8, ruX + 13, y + 12, 0xFF2155C8);
        AbstractGui.fill(matrices, ruX, y + 12, ruX + 13, y + 16, 0xFFD83232);
        int usX = x + 45;
        for (int i = 0; i < 6; i++) AbstractGui.fill(matrices, usX, y + 4 + i * 2,
                usX + 13, y + 6 + i * 2, (i & 1) == 0 ? 0xFFC83232 : 0xFFFFFFFF);
        AbstractGui.fill(matrices, usX, y + 4, usX + 6, y + 10, 0xFF244A9A);
    }

    private void drawWrapped(MatrixStack matrices, String text, int x, int y,
            int maxWidth, int color) {
        int line = 0;
        for (net.minecraft.util.IReorderingProcessor part : font.split(
                new StringTextComponent(text), maxWidth)) {
            font.draw(matrices, part, x, y + line * 10, color);
            if (++line >= 8) break;
        }
    }

    private static boolean inside(int mouseX, int mouseY, int x, int y, int size) {
        return mouseX >= x && mouseX < x + size && mouseY >= y && mouseY < y + size;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
