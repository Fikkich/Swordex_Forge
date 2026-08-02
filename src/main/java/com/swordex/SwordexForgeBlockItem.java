package com.swordex;

import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;

public final class SwordexForgeBlockItem extends BlockItem {
    public SwordexForgeBlockItem(Block block, Properties properties) { super(block, properties); }

    @Override
    public ITextComponent getName(ItemStack stack) {
        return new StringTextComponent(SwordexLanguage.text(
                "Великая кузня Swordex 9×9", "Swordex Grand Forge 9×9"));
    }
}
