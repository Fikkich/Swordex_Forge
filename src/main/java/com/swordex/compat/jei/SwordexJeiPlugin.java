package com.swordex.compat.jei;

import com.swordex.SwordDefinition;
import com.swordex.SwordexLanguage;
import com.swordex.SwordexMod;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * Optional JEI bridge. It uses only JEI's common API, so Swordex starts
 * normally when no recipe viewer is installed.
 */
@JeiPlugin
public final class SwordexJeiPlugin implements IModPlugin {
    private static final RecipeType<SwordDefinition> GRAND_FORGE =
            RecipeType.create(SwordexMod.MOD_ID, "grand_forge",
                    SwordDefinition.class);

    @Override
    public ResourceLocation getPluginUid() {
        return SwordexMod.id("jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new GrandForgeCategory(
                registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        List<SwordDefinition> recipes = SwordexMod.DEFINITIONS.stream()
                .filter(SwordDefinition::usesNineByNineForge)
                .toList();
        registration.addRecipes(GRAND_FORGE, recipes);
        for (SwordDefinition definition : recipes) {
            registration.addIngredientInfo(
                    SwordexMod.SWORDS.get(definition.index()).get(),
                    Component.literal(SwordexLanguage.text(
                            "Куется на верстаке 9x9. Нажмите N для перехода в Swordex. "
                                    + "Требуется предыдущий меч прогрессии.",
                            "Forged on the 9x9 table. Press N to open Swordex. "
                                    + "Requires the previous progression sword.")));
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(
                new ItemStack(SwordexMod.GRAND_FORGE_ITEM.get()), GRAND_FORGE);
    }

    private static final class GrandForgeCategory
            implements IRecipeCategory<SwordDefinition> {
        private final IDrawable icon;

        private GrandForgeCategory(mezz.jei.api.helpers.IGuiHelper guiHelper) {
            this.icon = guiHelper.createDrawableItemLike(
                    SwordexMod.GRAND_FORGE_ITEM.get());
        }

        @Override
        public RecipeType<SwordDefinition> getRecipeType() {
            return GRAND_FORGE;
        }

        @Override
        public Component getTitle() {
            return Component.literal(SwordexLanguage.text(
                    "Великий верстак Swordex 9x9", "Swordex Grand Forge 9x9"));
        }

        @Override
        public int getWidth() {
            return 210;
        }

        @Override
        public int getHeight() {
            return 166;
        }

        @Override
        public IDrawable getIcon() {
            return icon;
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder,
                SwordDefinition recipe, IFocusGroup focuses) {
            for (int cell = 0; cell < 81; cell++) {
                var item = recipe.ingredientAt(cell);
                if (item == Items.AIR) continue;
                int row = cell / 9;
                int col = cell % 9;
                builder.addInputSlot(2 + col * 18, 2 + row * 18)
                        .setStandardSlotBackground()
                        .addItemStack(new ItemStack(item));
            }
            builder.addOutputSlot(188, 74)
                    .setOutputSlotBackground()
                    .addItemStack(new ItemStack(SwordexMod.SWORDS
                            .get(recipe.index()).get()));
        }

        @Override
        public void draw(SwordDefinition recipe,
                IRecipeSlotsView recipeSlotsView, GuiGraphics graphics,
                double mouseX, double mouseY) {
            graphics.drawString(net.minecraft.client.Minecraft.getInstance().font,
                    "→", 169, 78, 0xFFBE8BFF, false);
        }

        @Override
        public ResourceLocation getRegistryName(SwordDefinition recipe) {
            return SwordexMod.id("grand_forge/" + recipe.id());
        }
    }
}
