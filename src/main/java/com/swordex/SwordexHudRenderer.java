package com.swordex;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.item.ItemStack;

public final class SwordexHudRenderer {
    private SwordexHudRenderer() {}

    public static void render(MatrixStack matrices, int width, int height) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null) return;
        int panelWidth = 158;
        int x = width - panelWidth - 10;
        int y = 18;
        AbstractGui.fill(matrices, x, y, x + panelWidth, y + 38, 0xCC17131F);
        AbstractGui.fill(matrices, x, y, x + 3, y + 38, 0xFF9B5CFF);
        minecraft.font.draw(matrices, SwordexLanguage.text(
                "Справочник Swordex", "Swordex Guide"), x + 10, y + 7, 0xFFF4EEFF);
        minecraft.font.draw(matrices, SwordexLanguage.text(
                "Нажмите N, чтобы открыть", "Press N to open"), x + 10, y + 21, 0xFFBDB3C9);

        ItemStack stack = minecraft.player.getMainHandItem();
        if (!(stack.getItem() instanceof SwordexSwordItem)) return;
        SwordexSwordItem sword = (SwordexSwordItem) stack.getItem();
        int sy = y + 44;
        AbstractGui.fill(matrices, x, sy, x + panelWidth, sy + 45, 0xCC17131F);
        minecraft.getItemRenderer().renderAndDecorateItem(stack, x + 7, sy + 7);
        minecraft.font.draw(matrices, SwordDefinition.localizedName(
                sword.definition().index()), x + 29, sy + 7, 0xFFFFFFFF);
        minecraft.font.draw(matrices, "Lv. " + SwordMastery.level(stack) + "/10",
                x + 29, sy + 20, 0xFFC889FF);
        float cooldown = minecraft.player.getCooldowns().getCooldownPercent(stack.getItem(), 0.0F);
        int barWidth = panelWidth - 16;
        AbstractGui.fill(matrices, x + 8, sy + 35, x + 8 + barWidth, sy + 39, 0xFF342B42);
        AbstractGui.fill(matrices, x + 8, sy + 35,
                x + 8 + Math.round(barWidth * (1.0F - cooldown)), sy + 39, 0xFF9B5CFF);
    }
}
