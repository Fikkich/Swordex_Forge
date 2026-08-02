package com.swordex;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class SwordMastery {
    public static final int MAX_LEVEL = 10;
    private static final String XP_KEY = "SwordexMasteryXp";
    private static final String SPECIALIZATION_KEY = "SwordexSpecialization";

    public enum Specialization {
        NONE("Не выбрана", "Not selected"),
        POWER("Сила", "Power"),
        COOLDOWN("Скорость", "Swiftness"),
        RADIUS("Размах", "Reach"),
        SUPPORT("Хранитель", "Guardian"),
        SUMMONER("Призыватель", "Summoner");

        private final String russian;
        private final String english;

        Specialization(String russian, String english) {
            this.russian = russian;
            this.english = english;
        }

        public String displayName() {
            return SwordexLanguage.text(russian, english);
        }
    }

    private SwordMastery() {}

    public static int xp(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? 0 : data.copyTag().getIntOr(XP_KEY, 0);
    }

    public static int level(ItemStack stack) {
        int xp = xp(stack);
        int level = 0;
        while (level < MAX_LEVEL && xp >= threshold(level + 1)) level++;
        return level;
    }

    public static int threshold(int level) {
        int clamped = Math.max(0, Math.min(MAX_LEVEL, level));
        return 40 * clamped * clamped + 60 * clamped;
    }

    public static float progress(ItemStack stack) {
        int level = level(stack);
        if (level >= MAX_LEVEL) return 1.0F;
        int start = threshold(level);
        return (xp(stack) - start) / (float) (threshold(level + 1) - start);
    }

    public static void addXp(ItemStack stack, int amount, ServerPlayer player) {
        if (!(stack.getItem() instanceof SwordexSwordItem) || amount <= 0) return;
        int previous = level(stack);
        int capped = Math.min(threshold(MAX_LEVEL), xp(stack) + amount);
        CustomData.update(DataComponents.CUSTOM_DATA, stack,
                tag -> tag.putInt(XP_KEY, capped));
        int current = level(stack);
        if (current > previous) {
            player.displayClientMessage(Component.literal(SwordexLanguage.text(
                    "Владение мечом повышено: ", "Sword mastery increased: ")
                    + current + "/" + MAX_LEVEL), true);
            if (current == 3 || current == 6 || current == 9) {
                player.displayClientMessage(Component.literal(SwordexLanguage.text(
                        "Открыт новый ранг специализации. Shift + ПКМ — выбрать ветвь.",
                        "A new specialization rank is unlocked. Shift + RMB to choose a path.")), false);
            }
            if (current >= MAX_LEVEL) {
                SwordexAdvancements.grant(player, "legendary_mastery", "mastery");
            }
        }
    }

    public static float powerMultiplier(ItemStack stack) {
        float base = 1.0F + level(stack) * 0.04F;
        return specialization(stack) == Specialization.POWER
                ? base + specializationRank(stack) * 0.12F : base;
    }

    public static float radiusBonus(ItemStack stack) {
        float base = level(stack) * 0.18F;
        return specialization(stack) == Specialization.RADIUS
                ? base + specializationRank(stack) * 1.25F : base;
    }

    public static float cooldownMultiplier(ItemStack stack) {
        float base = 1.0F - level(stack) * 0.025F;
        return specialization(stack) == Specialization.COOLDOWN
                ? Math.max(0.35F, base - specializationRank(stack) * 0.10F) : base;
    }

    public static Specialization specialization(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        int value = data == null ? 0 : data.copyTag().getIntOr(SPECIALIZATION_KEY, 0);
        Specialization[] values = Specialization.values();
        return value >= 0 && value < values.length ? values[value] : Specialization.NONE;
    }

    public static int specializationRank(ItemStack stack) {
        if (specialization(stack) == Specialization.NONE) return 0;
        int level = level(stack);
        return level >= 9 ? 3 : level >= 6 ? 2 : level >= 3 ? 1 : 0;
    }

    public static boolean cycleSpecialization(ItemStack stack, ServerPlayer player) {
        if (level(stack) < 3) {
            player.displayClientMessage(Component.literal(SwordexLanguage.text(
                    "Специализации открываются на 3 уровне владения.",
                    "Specializations unlock at mastery level 3.")), true);
            return false;
        }
        Specialization current = specialization(stack);
        Specialization[] values = Specialization.values();
        Specialization next = values[current.ordinal() % (values.length - 1) + 1];
        CustomData.update(DataComponents.CUSTOM_DATA, stack,
                tag -> tag.putInt(SPECIALIZATION_KEY, next.ordinal()));
        player.displayClientMessage(Component.literal(SwordexLanguage.text(
                "Ветвь меча: ", "Sword path: ") + next.displayName()
                + " " + specializationRank(stack) + "/3"), true);
        return true;
    }
}
