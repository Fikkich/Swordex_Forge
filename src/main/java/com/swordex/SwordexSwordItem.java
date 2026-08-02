package com.swordex;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.List;

public final class SwordexSwordItem extends SwordItem {
    private final SwordDefinition definition;

    public SwordexSwordItem(SwordDefinition definition, Tier tier, Properties properties) {
        super(tier, Math.max(0, Math.round(definition.damage() - 1.0F)), -2.4F, properties);
        this.definition = definition;
    }

    public SwordDefinition definition() {
        return definition;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal(SwordDefinition.localizedName(definition.index()))
                .withStyle(Style.EMPTY.withColor(TextColor.fromRgb(
                        SwordRarity.of(definition.index()).color() & 0xFFFFFF)));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return definition.index() >= 60 || SwordMastery.level(stack) >= 7;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity,
            int slot, boolean selected) {
        if (level instanceof ServerLevel serverLevel && selected
                && SwordMastery.level(stack) >= SwordMastery.MAX_LEVEL
                && entity.tickCount % 12 == 0) {
            serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,
                    entity.getX(), entity.getY() + 1.0, entity.getZ(),
                    3, 0.35, 0.55, 0.35, 0.01);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResultHolder.success(stack);
        if (player instanceof ServerPlayer serverPlayer) {
            if (player.isShiftKeyDown()) {
                SwordMastery.cycleSpecialization(stack, serverPlayer);
                return InteractionResultHolder.success(stack);
            }
            if (SwordAbilities.activate(serverPlayer, stack, definition.index())) {
                return InteractionResultHolder.success(stack);
            }
        }
        return InteractionResultHolder.fail(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level,
                                List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal(SwordexLanguage.text("Урон: ", "Damage: ")
                + String.format(java.util.Locale.ROOT, "%.1f", definition.damage()))
                .withStyle(ChatFormatting.RED));
        SwordRarity rarity = SwordRarity.of(definition.index());
        tooltip.add(Component.literal(SwordexLanguage.text("Редкость: ", "Rarity: ")
                        + rarity.displayName())
                .withStyle(Style.EMPTY.withColor(TextColor.fromRgb(rarity.color() & 0xFFFFFF))));
        int mastery = SwordMastery.level(stack);
        tooltip.add(Component.literal(SwordexLanguage.text("Владение: ", "Mastery: ")
                        + mastery + "/" + SwordMastery.MAX_LEVEL
                        + (mastery < SwordMastery.MAX_LEVEL
                        ? "  (" + SwordMastery.xp(stack) + "/"
                        + SwordMastery.threshold(mastery + 1) + " XP)" : "  MAX"))
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        SwordMastery.Specialization specialization = SwordMastery.specialization(stack);
        tooltip.add(Component.literal(SwordexLanguage.text("Ветвь: ", "Path: ")
                        + specialization.displayName()
                        + (specialization == SwordMastery.Specialization.NONE
                        ? SwordexLanguage.text(" (открывается на уровне 3)",
                        " (unlocks at level 3)")
                        : " " + SwordMastery.specializationRank(stack) + "/3"))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal(SwordAbilityCatalog.name(definition.index()))
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal(SwordAbilityCatalog.description(definition.index()))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal(definition.usesNineByNineForge()
                        ? SwordexLanguage.text("Куется на верстаке 9×9",
                        "Crafted at the 9×9 forge")
                        : SwordexLanguage.text("Обычный крафт", "Standard crafting"))
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
