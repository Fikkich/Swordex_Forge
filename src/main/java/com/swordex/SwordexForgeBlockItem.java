package com.swordex;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public final class SwordexForgeBlockItem extends BlockItem {
    public SwordexForgeBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal(SwordexLanguage.text(
                "Великая кузня Swordex 9×9", "Swordex Grand Forge 9×9"));
    }
}
