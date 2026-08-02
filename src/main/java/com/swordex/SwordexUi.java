package com.swordex;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

/** Shared cut-corner visual language for every Swordex screen. */
public final class SwordexUi {
    public static final int PURPLE = 0xFFB785FF;
    public static final int PURPLE_BRIGHT = 0xFFD2AEFF;
    public static final int CYAN = 0xFF65D9FF;
    public static final int GOLD = 0xFFFFC857;
    public static final int TEXT = 0xFFF2F4F8;
    public static final int MUTED = 0xFF929CAD;
    public static final int SURFACE = 0xF20D1017;
    public static final int CARD = 0xF0181D28;
    public static final int BORDER = 0xFF3A4050;
    public static final int SLOT = 0xFF111720;
    public static final int SLOT_BORDER = 0xFF485163;

    private SwordexUi() {}

    public static void backdrop(GuiGraphics graphics, int width, int height) {
        graphics.fill(0, 0, width, height, 0x7005070B);
    }

    public static void panel(GuiGraphics graphics, int left, int top,
            int width, int height, Component title, String subtitle) {
        cutPanel(graphics, left + 4, top + 6, width, height,
                0x62000000, 0x62000000);
        cutPanel(graphics, left, top, width, height, BORDER, SURFACE);
        graphics.fill(left + 5, top + 4, left + width - 5, top + 6, PURPLE);
        graphics.fill(left + 18, top + 6, left + width - 18, top + 7,
                0x66D7B6FF);
        Minecraft minecraft = Minecraft.getInstance();
        graphics.drawCenteredString(minecraft.font, title,
                left + width / 2, top + 12, TEXT);
        if (subtitle != null && !subtitle.isBlank()) {
            graphics.drawCenteredString(minecraft.font, subtitle,
                    left + width / 2, top + 25, MUTED);
        }
    }

    public static void card(GuiGraphics graphics, int left, int top,
            int width, int height, int accent) {
        cutPanel(graphics, left, top, width, height, 0xFF343B4A, CARD);
        graphics.fill(left + 4, top + 4, left + 7, top + height - 4, accent);
    }

    public static void sectionTitle(GuiGraphics graphics, int x, int y,
            String text, int accent) {
        graphics.fill(x, y + 1, x + 3, y + 12, accent);
        graphics.drawString(Minecraft.getInstance().font, text,
                x + 9, y + 2, TEXT, true);
    }

    public static void slot(GuiGraphics graphics, int x, int y, int size,
            boolean highlighted) {
        int border = highlighted ? PURPLE_BRIGHT : SLOT_BORDER;
        graphics.fill(x, y, x + size, y + size, border);
        graphics.fill(x + 1, y + 1, x + size - 1, y + size - 1, SLOT);
        graphics.fill(x + 2, y + 2, x + size - 2, y + 3, 0xFF080C12);
        graphics.fill(x + 2, y + size - 3, x + size - 2, y + size - 2,
                0xFF252E3B);
    }

    public static void cutPanel(GuiGraphics graphics, int left, int top,
            int width, int height, int border, int fill) {
        int right = left + width;
        int bottom = top + height;
        graphics.fill(left + 5, top, right - 5, bottom, border);
        graphics.fill(left, top + 5, right, bottom - 5, border);
        graphics.fill(left + 6, top + 2, right - 6, bottom - 2, fill);
        graphics.fill(left + 2, top + 6, right - 2, bottom - 6, fill);
    }

    public static ModernButton purple(int x, int y, int width, int height,
            Component label, Runnable action) {
        return new ModernButton(x, y, width, height, label, action, PURPLE);
    }

    public static ModernButton secondary(int x, int y, int width, int height,
            Component label, Runnable action) {
        return new ModernButton(x, y, width, height, label, action, 0xFF687386);
    }

    public static ModernButton accent(int x, int y, int width, int height,
            Component label, Runnable action, int color) {
        return new ModernButton(x, y, width, height, label, action, color);
    }

    public static FlagButton flag(int x, int y, boolean english, Runnable action) {
        return new FlagButton(x, y, english, action);
    }

    public static final class FlagButton extends AbstractButton {
        private final boolean targetEnglish;
        private final Runnable action;

        private FlagButton(int x, int y, boolean targetEnglish, Runnable action) {
            super(x, y, 42, 18, Component.literal(targetEnglish ? "EN" : "RU"));
            this.targetEnglish = targetEnglish;
            this.action = action;
            setTooltip(Tooltip.create(Component.literal(targetEnglish ? "English" : "Русский")));
        }

        @Override
        public void onPress(InputWithModifiers input) {
            SwordexLanguage.setEnglish(targetEnglish);
            action.run();
        }

        @Override
        protected void renderContents(GuiGraphics graphics, int mouseX,
                int mouseY, float delta) {
            boolean selected = SwordexLanguage.isEnglish() == targetEnglish;
            int border = selected ? PURPLE_BRIGHT
                    : (isHovered() ? 0xFF8A909B : 0xFF4A4F59);
            cutPanel(graphics, getX(), getY(), width, height, border,
                    selected ? 0xFF3A294A : 0xFF1C212B);
            drawFlag(graphics, getX() + 4, getY() + 4, targetEnglish);
            graphics.drawString(Minecraft.getInstance().font,
                    targetEnglish ? "EN" : "RU", getX() + 23, getY() + 5,
                    TEXT, false);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    public static void drawFlag(GuiGraphics graphics, int x, int y,
            boolean english) {
        if (english) {
            graphics.fill(x, y, x + 16, y + 10, 0xFFFFFFFF);
            for (int stripe = 0; stripe < 5; stripe += 2) {
                graphics.fill(x, y + stripe * 2, x + 16,
                        Math.min(y + stripe * 2 + 2, y + 10), 0xFFB22234);
            }
            graphics.fill(x, y, x + 7, y + 6, 0xFF3C3B6E);
        } else {
            graphics.fill(x, y, x + 16, y + 3, 0xFFFFFFFF);
            graphics.fill(x, y + 3, x + 16, y + 7, 0xFF1C57A7);
            graphics.fill(x, y + 7, x + 16, y + 10, 0xFFD52B1E);
        }
    }

    public static final class ModernButton extends AbstractButton {
        private final Runnable action;
        private int accent;

        private ModernButton(int x, int y, int width, int height,
                Component label, Runnable action, int accent) {
            super(x, y, width, height, label);
            this.action = action;
            this.accent = accent;
        }

        public void setAccent(int color) {
            this.accent = color;
        }

        @Override
        public void onPress(InputWithModifiers input) {
            if (active) action.run();
        }

        @Override
        protected void renderContents(GuiGraphics graphics, int mouseX,
                int mouseY, float delta) {
            int activeAccent = active ? accent : 0xFF4A505B;
            int border = isHoveredOrFocused() && active
                    ? brighten(activeAccent) : activeAccent;
            int fill = isHoveredOrFocused() && active
                    ? 0xFF292F3B : 0xFF1C212B;
            cutPanel(graphics, getX(), getY(), width, height, border, fill);
            graphics.fill(getX() + 4, getY() + 4, getX() + 7,
                    getY() + height - 4, activeAccent);
            Minecraft minecraft = Minecraft.getInstance();
            int color = active ? TEXT : 0xFF747B87;
            String label = getMessage().getString();
            int available = Math.max(8, width - 18);
            if (minecraft.font.width(label) > available) {
                label = minecraft.font.plainSubstrByWidth(label,
                        Math.max(1, available - minecraft.font.width("…"))) + "…";
            }
            graphics.drawCenteredString(minecraft.font, label,
                    getX() + width / 2, getY() + (height - 8) / 2, color);
        }

        private static int brighten(int color) {
            int red = Math.min(255, ((color >> 16) & 0xFF) + 28);
            int green = Math.min(255, ((color >> 8) & 0xFF) + 28);
            int blue = Math.min(255, (color & 0xFF) + 28);
            return 0xFF000000 | red << 16 | green << 8 | blue;
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
