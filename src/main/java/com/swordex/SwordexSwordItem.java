package com.swordex;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.IItemTier;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.text.Color;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Locale;

public final class SwordexSwordItem extends SwordItem {
    private final SwordDefinition definition;

    public SwordexSwordItem(SwordDefinition definition, IItemTier tier, Properties properties) {
        super(tier, Math.max(0, Math.round(definition.damage() - 1.0F)), -2.4F, properties);
        this.definition = definition;
    }

    public SwordDefinition definition() { return definition; }

    @Override
    public ITextComponent getName(ItemStack stack) {
        return new StringTextComponent(SwordDefinition.localizedName(definition.index()))
                .withStyle(Style.EMPTY.withColor(Color.fromRgb(
                        SwordRarity.of(definition.index()).color() & 0xFFFFFF)));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return definition.index() >= 60 || SwordMastery.level(stack) >= 7;
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity,
            int slot, boolean selected) {
        if (world instanceof ServerWorld && selected
                && SwordMastery.level(stack) >= SwordMastery.MAX_LEVEL
                && entity.tickCount % 12 == 0) {
            ((ServerWorld) world).sendParticles(ParticleTypes.END_ROD,
                    entity.getX(), entity.getY() + 1.0, entity.getZ(),
                    3, 0.35, 0.55, 0.35, 0.01);
        }
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (world.isClientSide) return ActionResult.success(stack);
        if (player instanceof ServerPlayerEntity) {
            ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
            if (player.isShiftKeyDown()) {
                SwordMastery.cycleSpecialization(stack, serverPlayer);
                return ActionResult.success(stack);
            }
            if (SwordAbilities.activate(serverPlayer, stack, definition.index())) {
                return ActionResult.success(stack);
            }
        }
        return ActionResult.fail(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world,
            List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new StringTextComponent(SwordexLanguage.text("Урон: ", "Damage: ")
                + String.format(Locale.ROOT, "%.1f", definition.damage()))
                .withStyle(TextFormatting.RED));
        SwordRarity rarity = SwordRarity.of(definition.index());
        tooltip.add(new StringTextComponent(SwordexLanguage.text("Редкость: ", "Rarity: ")
                + rarity.displayName()).withStyle(Style.EMPTY.withColor(
                        Color.fromRgb(rarity.color() & 0xFFFFFF))));
        int mastery = SwordMastery.level(stack);
        tooltip.add(new StringTextComponent(SwordexLanguage.text("Владение: ", "Mastery: ")
                + mastery + "/" + SwordMastery.MAX_LEVEL
                + (mastery < SwordMastery.MAX_LEVEL
                ? " (" + SwordMastery.xp(stack) + "/" + SwordMastery.threshold(mastery + 1) + " XP)"
                : " MAX")).withStyle(TextFormatting.LIGHT_PURPLE));
        SwordMastery.Specialization specialization = SwordMastery.specialization(stack);
        tooltip.add(new StringTextComponent(SwordexLanguage.text("Ветвь: ", "Path: ")
                + specialization.displayName()
                + (specialization == SwordMastery.Specialization.NONE
                ? SwordexLanguage.text(" (открывается на уровне 3)", " (unlocks at level 3)")
                : " " + SwordMastery.specializationRank(stack) + "/3"))
                .withStyle(TextFormatting.GOLD));
        tooltip.add(new StringTextComponent(SwordAbilityCatalog.name(definition.index()))
                .withStyle(TextFormatting.AQUA));
        tooltip.add(new StringTextComponent(SwordAbilityCatalog.description(definition.index()))
                .withStyle(TextFormatting.GRAY));
        tooltip.add(new StringTextComponent(definition.usesNineByNineForge()
                ? SwordexLanguage.text("Куется на верстаке 9×9", "Crafted at the 9×9 forge")
                : SwordexLanguage.text("Обычный крафт", "Standard crafting"))
                .withStyle(TextFormatting.DARK_GRAY));
    }
}
