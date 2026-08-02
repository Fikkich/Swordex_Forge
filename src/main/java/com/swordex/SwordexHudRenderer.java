package com.swordex;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

/** Compact always-visible reminder matching the reference mod's help hint. */
public final class SwordexHudRenderer {
    private SwordexHudRenderer() {}

    public static void render(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null
                || minecraft.options.hideGui) {
            return;
        }
        SwordexGuideData.observe(minecraft.player.getInventory());
        renderSwordStatus(graphics, minecraft);
        String text = SwordexLanguage.text("Справочник Swordex", "Swordex Guide");
        int panelWidth = Math.max(190, minecraft.font.width(text) + 82);
        int left = graphics.guiWidth() - panelWidth - 8;
        int top = graphics.guiHeight() - 54;
        graphics.fill(left - 2, top - 2, left + panelWidth + 2, top + 24,
                0x65000000);
        graphics.fill(left, top, left + panelWidth, top + 22, 0xE0181B24);
        graphics.fill(left, top, left + 3, top + 22, SwordexUi.PURPLE);
        SwordexUi.cutPanel(graphics, left + 9, top + 4, 18, 14,
                SwordexUi.PURPLE, 0xFF241B2D);
        graphics.drawCenteredString(minecraft.font, "N", left + 18,
                top + 7, 0xFFFFFFFF);
        graphics.drawString(minecraft.font, text, left + 32, top + 7,
                0xFFE5E7EB, false);
        int flagX = left + panelWidth - 42;
        SwordexUi.drawFlag(graphics, flagX, top + 6, false);
        SwordexUi.drawFlag(graphics, flagX + 20, top + 6, true);
        graphics.fill(flagX + (SwordexLanguage.isEnglish() ? 20 : 0), top + 17,
                flagX + (SwordexLanguage.isEnglish() ? 36 : 16), top + 19,
                SwordexUi.PURPLE_BRIGHT);
    }

    private static void renderSwordStatus(GuiGraphics graphics,
            Minecraft minecraft) {
        ItemStack stack = minecraft.player.getMainHandItem();
        if (!(stack.getItem() instanceof SwordexSwordItem sword)) return;
        int index = sword.definition().index();
        SwordRarity rarity = SwordRarity.of(index);
        int mastery = SwordMastery.level(stack);
        float cooldown = minecraft.player.getCooldowns()
                .getCooldownPercent(stack.getItem(), 0.0F);
        int totalTicks = SwordAbilities.cooldownTicks(index, stack);
        int seconds = (int) Math.ceil(cooldown * totalTicks / 20.0F);

        int panelWidth = 194;
        int panelHeight = 40;
        int left = graphics.guiWidth() / 2 - panelWidth / 2;
        int top = graphics.guiHeight() - 70;
        SwordexUi.cutPanel(graphics, left, top, panelWidth, panelHeight,
                rarity.color(), 0xE5181B24);
        graphics.fill(left + 5, top + 5, left + 8, top + panelHeight - 5,
                rarity.color());
        String title = SwordDefinition.localizedName(index);
        graphics.drawString(minecraft.font, title, left + 13, top + 6,
                rarity.color(), true);
        String state = cooldown > 0
                ? SwordexLanguage.text("Откат: ", "Cooldown: ") + seconds
                        + SwordexLanguage.text(" с", "s")
                : SwordexLanguage.text("СПОСОБНОСТЬ ГОТОВА", "ABILITY READY");
        int stateColor = cooldown > 0 ? 0xFFC8CDD7 : 0xFF67E480;
        graphics.drawString(minecraft.font, state,
                left + panelWidth - 9 - minecraft.font.width(state),
                top + 6, stateColor, false);

        int barLeft = left + 13;
        int barRight = left + panelWidth - 9;
        int barTop = top + 19;
        graphics.fill(barLeft, barTop, barRight, barTop + 5, 0xFF090C12);
        float ready = 1.0F - cooldown;
        graphics.fill(barLeft + 1, barTop + 1,
                barLeft + 1 + Math.round((barRight - barLeft - 2) * ready),
                barTop + 4, cooldown > 0 ? SwordexUi.PURPLE : 0xFF67E480);

        String level = SwordexLanguage.text("Владение ", "Mastery ")
                + mastery + "/" + SwordMastery.MAX_LEVEL;
        graphics.drawString(minecraft.font, level, barLeft, top + 28,
                0xFFCFB6F5, false);
        SwordMastery.Specialization specialization = SwordMastery.specialization(stack);
        if (specialization != SwordMastery.Specialization.NONE) {
            String path = specialization.displayName() + " "
                    + SwordMastery.specializationRank(stack) + "/3";
            graphics.drawString(minecraft.font, path,
                    barRight - minecraft.font.width(path), top + 28,
                    0xFFFFC857, false);
        }
        int masteryLeft = left + 86;
        int masteryTop = top + 30;
        graphics.fill(masteryLeft, masteryTop, barRight, masteryTop + 3,
                0xFF090C12);
        graphics.fill(masteryLeft, masteryTop,
                masteryLeft + Math.round((barRight - masteryLeft)
                        * SwordMastery.progress(stack)),
                masteryTop + 3, rarity.color());
    }
}
