package com.swordex;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public final class SwordexSwordItem extends Item {
    private final SwordDefinition definition;

    public SwordexSwordItem(SwordDefinition definition, Properties properties) {
        super(properties);
        this.definition = definition;
    }

    public SwordDefinition definition() {
        return definition;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal(SwordDefinition.localizedName(definition.index()))
                .withColor(SwordRarity.of(definition.index()).color() & 0xFFFFFF);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return definition.index() >= 60 || SwordMastery.level(stack) >= 7;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity,
            @Nullable EquipmentSlot slot) {
        if (slot == EquipmentSlot.MAINHAND
                && SwordMastery.level(stack) >= SwordMastery.MAX_LEVEL
                && entity.tickCount % 12 == 0) {
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,
                    entity.getX(), entity.getY() + 1.0, entity.getZ(),
                    3, 0.35, 0.55, 0.35, 0.01);
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (player instanceof ServerPlayer serverPlayer) {
            if (player.isShiftKeyDown()) {
                SwordMastery.cycleSpecialization(stack, serverPlayer);
                return InteractionResult.SUCCESS_SERVER;
            }
            if (SwordAbilities.activate(serverPlayer, stack, definition.index())) {
                return InteractionResult.SUCCESS_SERVER;
            }
        }
        return InteractionResult.FAIL;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.literal(SwordexLanguage.text("Урон: ", "Damage: ")
                + String.format(java.util.Locale.ROOT, "%.1f", definition.damage()))
                .withStyle(ChatFormatting.RED));
        SwordRarity rarity = SwordRarity.of(definition.index());
        tooltip.accept(Component.literal(SwordexLanguage.text("Редкость: ", "Rarity: ")
                        + rarity.displayName())
                .withColor(rarity.color() & 0xFFFFFF));
        int mastery = SwordMastery.level(stack);
        tooltip.accept(Component.literal(SwordexLanguage.text("Владение: ", "Mastery: ")
                        + mastery + "/" + SwordMastery.MAX_LEVEL
                        + (mastery < SwordMastery.MAX_LEVEL
                        ? "  (" + SwordMastery.xp(stack) + "/"
                        + SwordMastery.threshold(mastery + 1) + " XP)" : "  MAX"))
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        SwordMastery.Specialization specialization = SwordMastery.specialization(stack);
        tooltip.accept(Component.literal(SwordexLanguage.text("Ветвь: ", "Path: ")
                        + specialization.displayName()
                        + (specialization == SwordMastery.Specialization.NONE
                        ? SwordexLanguage.text(" (открывается на уровне 3)",
                        " (unlocks at level 3)")
                        : " " + SwordMastery.specializationRank(stack) + "/3"))
                .withStyle(ChatFormatting.GOLD));
        tooltip.accept(Component.literal(SwordAbilityCatalog.name(definition.index()))
                .withStyle(ChatFormatting.AQUA));
        tooltip.accept(Component.literal(SwordAbilityCatalog.description(definition.index()))
                .withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.literal(definition.usesNineByNineForge()
                        ? SwordexLanguage.text("Куется на верстаке 9×9",
                        "Crafted at the 9×9 forge")
                        : SwordexLanguage.text("Обычный крафт", "Standard crafting"))
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
