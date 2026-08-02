package com.swordex;

import java.util.Locale;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

public final class SwordexGuideScreen extends Screen {
    private static final int PANEL_W = 416;
    private static final int PANEL_H = 262;
    private final @Nullable Screen parent;
    private int selected;
    private int page;
    private boolean forgeRecipe;
    private String searchValue = "";
    private int rarityFilter;
    private int typeFilter;
    private int sortMode;
    private boolean favoritesOnly;
    private EditBox search;
    private final List<SwordexUi.ModernButton> entryButtons = new ArrayList<>();

    public SwordexGuideScreen(@Nullable Screen parent) {
        super(Component.literal("Swordex"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        if (minecraft != null && minecraft.player != null) {
            SwordexGuideData.observe(minecraft.player.getInventory());
        }
        rebuildButtons();
    }

    private void rebuildButtons() {
        clearWidgets();
        int left = (width - PANEL_W) / 2;
        int top = (height - PANEL_H) / 2;
        addRenderableWidget(SwordexUi.flag(left + 10, top + 9, false,
                this::rebuildButtons));
        addRenderableWidget(SwordexUi.flag(left + 54, top + 9, true,
                this::rebuildButtons));
        search = addRenderableWidget(new EditBox(font, left + 12, top + 43,
                178, 18, Component.literal(SwordexLanguage.text(
                        "Поиск", "Search"))));
        search.setHint(Component.literal(SwordexLanguage.text(
                "Название или способность…", "Name or ability…")));
        search.setValue(searchValue);
        search.setResponder(value -> {
            searchValue = value;
            page = 0;
            refreshEntries();
        });
        addRenderableWidget(SwordexUi.secondary(left + 12, top + 64,
                86, 18, rarityLabel(), () -> {
                    rarityFilter = (rarityFilter + 1) % 7;
                    page = 0;
                    rebuildButtons();
                }));
        addRenderableWidget(SwordexUi.secondary(left + 102, top + 64,
                88, 18, typeLabel(), () -> {
                    typeFilter = (typeFilter + 1) % 6;
                    page = 0;
                    rebuildButtons();
                }));
        addRenderableWidget(SwordexUi.secondary(left + 12, top + 85,
                86, 18, sortLabel(), () -> {
                    sortMode = (sortMode + 1) % 3;
                    page = 0;
                    rebuildButtons();
                }));
        addRenderableWidget(SwordexUi.accent(left + 102, top + 85,
                88, 18, Component.literal(SwordexLanguage.text(
                        favoritesOnly ? "★ Избранные" : "☆ Все мечи",
                        favoritesOnly ? "★ Favorites" : "☆ All swords")),
                () -> {
                    favoritesOnly = !favoritesOnly;
                    page = 0;
                    rebuildButtons();
                }, favoritesOnly ? SwordexUi.GOLD : SwordexUi.PURPLE));
        addRenderableWidget(SwordexUi.secondary(left + 12, top + PANEL_H - 28,
                28, 19, Component.literal("‹"), () -> {
                    page = Math.max(0, page - 1);
                    forgeRecipe = false;
                    rebuildButtons();
                }));
        addRenderableWidget(SwordexUi.accent(left + 44, top + PANEL_H - 28,
                114, 19, Component.literal(SwordexLanguage.text(
                        "Крафт кузни", "Forge recipe")), () -> {
                    forgeRecipe = true;
                    rebuildButtons();
                }, forgeRecipe ? SwordexUi.GOLD : SwordexUi.CYAN));
        addRenderableWidget(SwordexUi.secondary(left + 162, top + PANEL_H - 28,
                28, 19, Component.literal("›"), () -> {
                    page = Math.min(maxPage(), page + 1);
                    forgeRecipe = false;
                    refreshEntries();
                }));
        addRenderableWidget(SwordexUi.purple(left + PANEL_W - 80,
                top + PANEL_H - 28, 68, 19, Component.literal(
                        SwordexLanguage.text("Готово", "Done")), this::onClose));

        if (!forgeRecipe) {
            addRenderableWidget(SwordexUi.accent(left + PANEL_W - 50,
                    top + 47, 36, 18, Component.literal(
                            SwordexGuideData.favorite(selected) ? "★" : "☆"),
                    () -> {
                        SwordexGuideData.toggleFavorite(selected);
                        rebuildButtons();
                    }, SwordexUi.GOLD));
        }
        entryButtons.clear();
        for (int row = 0; row < 6; row++) {
            final int listRow = row;
            SwordexUi.ModernButton button = addRenderableWidget(
                    SwordexUi.accent(left + 12, top + 108 + row * 18,
                            178, 17, Component.empty(), () -> {
                                List<Integer> entries = filtered();
                                int offset = page * 6 + listRow;
                                if (offset < entries.size()) {
                                    selected = entries.get(offset);
                                    forgeRecipe = false;
                                    rebuildButtons();
                                }
                            }, SwordexUi.PURPLE));
            entryButtons.add(button);
        }
        refreshEntries();
    }

    private Component rarityLabel() {
        String[] ru = {"Редкость: все", "Обычные", "Редкие", "Эпические",
                "Легендарные", "Мифические", "Абсолютные"};
        String[] en = {"Rarity: all", "Common", "Rare", "Epic",
                "Legendary", "Mythic", "Absolute"};
        return Component.literal((SwordexLanguage.isEnglish() ? en : ru)[rarityFilter]);
    }

    private Component typeLabel() {
        String[] ru = {"Тип: все", "Урон", "Контроль", "Призыв", "Поддержка", "Стихии"};
        String[] en = {"Type: all", "Damage", "Control", "Summon", "Support", "Elemental"};
        return Component.literal((SwordexLanguage.isEnglish() ? en : ru)[typeFilter]);
    }

    private Component sortLabel() {
        String[] ru = {"По номеру", "По урону", "По владению"};
        String[] en = {"By number", "By damage", "By mastery"};
        return Component.literal((SwordexLanguage.isEnglish() ? en : ru)[sortMode]);
    }

    private int abilityType(int index) {
        if (java.util.Set.of(23,24,25,32,33,49,52,65,70,75,85,91,96,98,99)
                .contains(index)) return 3;
        if (java.util.Set.of(1,2,4,5,6,7,9,18,19,34,35,38,39,48,57,58,59,
                66,67,69,77,78,79,86,87,91,92,96).contains(index)) return 4;
        if (java.util.Set.of(3,8,13,14,17,26,29,31,36,37,43,44,45,54,55,56,
                64,68,73,74,77,83,84,87,89,93,94).contains(index)) return 2;
        if (java.util.Set.of(10,11,12,15,16,20,21,22,27,30,40,41,42,46,50,51,
                53,61,62,63,71,72,76,80,81,82,88,90,95).contains(index)) return 5;
        return 1;
    }

    private List<Integer> filtered() {
        String query = searchValue.trim().toLowerCase(Locale.ROOT);
        List<Integer> result = new ArrayList<>();
        for (int index = 0; index < 100; index++) {
            if (rarityFilter > 0
                    && SwordRarity.of(index).ordinal() != rarityFilter - 1) continue;
            if (typeFilter > 0 && abilityType(index) != typeFilter) continue;
            if (favoritesOnly && !SwordexGuideData.favorite(index)) continue;
            String haystack = (SwordDefinition.localizedName(index) + " "
                    + SwordAbilityCatalog.name(index) + " "
                    + SwordAbilityCatalog.description(index)).toLowerCase(Locale.ROOT);
            if (!query.isEmpty() && !haystack.contains(query)) continue;
            result.add(index);
        }
        Comparator<Integer> comparator = switch (sortMode) {
            case 1 -> Comparator.comparingDouble(
                    i -> -SwordexMod.DEFINITIONS.get(i).damage());
            case 2 -> Comparator.<Integer>comparingInt(this::masteryFor)
                    .reversed().thenComparingInt(i -> i);
            default -> Comparator.naturalOrder();
        };
        result.sort(comparator);
        return result;
    }

    private int masteryFor(int index) {
        if (minecraft == null || minecraft.player == null) return 0;
        for (int slot = 0; slot < minecraft.player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = minecraft.player.getInventory().getItem(slot);
            if (stack.is(SwordexMod.SWORDS.get(index).get())) {
                return SwordMastery.level(stack);
            }
        }
        return 0;
    }

    private int maxPage() {
        return Math.max(0, (filtered().size() - 1) / 6);
    }

    private void refreshEntries() {
        List<Integer> entries = filtered();
        page = Math.min(page, Math.max(0, (entries.size() - 1) / 6));
        for (int row = 0; row < entryButtons.size(); row++) {
            SwordexUi.ModernButton button = entryButtons.get(row);
            int offset = page * 6 + row;
            button.visible = offset < entries.size();
            if (!button.visible) continue;
            int index = entries.get(offset);
            button.setAccent(SwordRarity.of(index).color());
            String state = SwordexGuideData.discovered(index) ? "✓" : "?";
            String favorite = SwordexGuideData.favorite(index) ? "★" : "";
            String marker = !forgeRecipe && selected == index ? "◆" : state;
            button.setMessage(Component.literal(marker + favorite + " "
                    + String.format("%03d  %s", index + 1,
                    SwordDefinition.localizedName(index))));
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY,
            float partialTick) {
        int left = (width - PANEL_W) / 2;
        int top = (height - PANEL_H) / 2;
        SwordexUi.backdrop(graphics, width, height);
        SwordexUi.panel(graphics, left, top, PANEL_W, PANEL_H, title,
                SwordexLanguage.text("100 клинков • способности • рецепты",
                        "100 blades • abilities • recipes"));
        SwordexUi.sectionTitle(graphics, left + 12, top + 31,
                SwordexLanguage.text("КАТАЛОГ КЛИНКОВ", "BLADE CATALOG"),
                SwordexUi.PURPLE);
        SwordexUi.card(graphics, left + 200, top + 43, 204, 181,
                forgeRecipe ? SwordexUi.GOLD : SwordexUi.CYAN);
        graphics.drawString(font, Component.literal(SwordexLanguage.text(
                        "Найдено: ", "Found: ") + filtered().size()
                        + SwordexLanguage.text(" • стр. ", " • page ")
                        + (page + 1) + "/" + (maxPage() + 1)),
                left + 104, top + 34, SwordexUi.MUTED);

        if (forgeRecipe) {
            renderForgeRecipe(graphics, left, top);
        } else {
            renderSwordRecipe(graphics, left, top);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderSwordRecipe(GuiGraphics graphics, int left, int top) {
        SwordDefinition definition = SwordexMod.DEFINITIONS.get(selected);
        SwordRarity rarity = SwordRarity.of(selected);
        SwordexUi.card(graphics, left + 200, top + 43, 204, 181,
                rarity.color());
        int rightX = left + 212;
        graphics.drawString(font, Component.literal("#"
                        + String.format("%03d", selected + 1) + "  "
                        + SwordDefinition.localizedName(selected)),
                rightX, top + 51, definition.color());
        graphics.drawString(font, Component.literal(SwordexLanguage.text(
                        "Урон ", "Damage ")
                        + String.format(Locale.ROOT, "%.1f", definition.damage())
                        + SwordexLanguage.text("  •  Прочность ",
                        "  •  Durability ") + definition.durability()
                        + "  •  " + rarity.displayName()),
                rightX, top + 65, 0xFFC3CDD5);
        graphics.drawString(font, Component.literal(
                        SwordAbilityCatalog.name(selected)),
                rightX, top + 81, SwordexUi.CYAN);
        drawWrapped(graphics, SwordAbilityCatalog.description(selected),
                rightX, top + 94, 180, 0xFFAAB6C0);

        int gridX = rightX + (definition.usesNineByNineForge() ? 0 : 45);
        int gridY = top + 142;
        int cell = definition.usesNineByNineForge() ? 9 : 18;
        int dimension = definition.usesNineByNineForge() ? 9 : 3;
        int cellOffset = definition.usesNineByNineForge() ? 0 : 3;
        graphics.drawString(font, Component.literal(definition.usesNineByNineForge()
                        ? SwordexLanguage.text("РЕЦЕПТ • ВЕЛИКАЯ КУЗНЯ 9×9",
                        "RECIPE • GRAND FORGE 9×9")
                        : SwordexLanguage.text("РЕЦЕПТ • ВЕРСТАК 3×3",
                        "RECIPE • CRAFTING TABLE 3×3")),
                rightX, top + 129, SwordexUi.MUTED);
        drawRecipeGrid(graphics, definition, gridX, gridY, cell, dimension, cellOffset);
        int arrowX = gridX + dimension * cell + 6;
        int arrowY = gridY + dimension * cell / 2;
        drawOutput(graphics, arrowX, arrowY,
                new ItemStack(SwordexMod.SWORDS.get(selected).get()));
    }

    private void renderForgeRecipe(GuiGraphics graphics, int left, int top) {
        int x = left + 212;
        graphics.drawString(font, Component.literal(SwordexLanguage.text(
                "ВЕЛИКАЯ КУЗНЯ 9×9", "GRAND FORGE 9×9")),
                x, top + 51, SwordexUi.GOLD);
        drawWrapped(graphics, SwordexLanguage.text(
                "Отдельный верстак для мечей 071–100. Рецепт специально сделан доступным.",
                "A dedicated table for swords 071–100. Its recipe is intentionally affordable."),
                x, top + 67, 180, 0xFFAAB6C0);
        graphics.drawString(font, Component.literal(SwordexLanguage.text(
                "РЕЦЕПТ • ОБЫЧНЫЙ ВЕРСТАК", "RECIPE • CRAFTING TABLE")),
                x, top + 104, SwordexUi.MUTED);
        Item[][] recipe = {
                {Items.COBBLESTONE, Items.COBBLESTONE, Items.COBBLESTONE},
                {Items.COBBLESTONE, Items.CRAFTING_TABLE, Items.COBBLESTONE},
                {Items.COBBLESTONE, Items.COBBLESTONE, Items.COBBLESTONE}
        };
        int gridX = x + 28;
        int gridY = top + 119;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int cellX = gridX + col * 18;
                int cellY = gridY + row * 18;
                SwordexUi.slot(graphics, cellX, cellY, 18, false);
                graphics.renderItem(new ItemStack(recipe[row][col]), cellX + 1, cellY + 1);
            }
        }
        drawOutput(graphics, gridX + 61, gridY + 27,
                new ItemStack(SwordexMod.GRAND_FORGE_ITEM.get()));
    }

    private void drawRecipeGrid(GuiGraphics graphics, SwordDefinition definition,
            int gridX, int gridY, int cell, int dimension, int offset) {
        for (int row = 0; row < dimension; row++) {
            for (int col = 0; col < dimension; col++) {
                int x = gridX + col * cell;
                int y = gridY + row * cell;
                SwordexUi.slot(graphics, x, y, cell, false);
                Item ingredient = definition.ingredientAt(
                        (row + offset) * 9 + col + offset);
                if (ingredient != Items.AIR) {
                    graphics.pose().pushPose();
                    float scale = dimension == 9 ? 0.49F : 0.88F;
                    graphics.pose().translate(x + 1, y + 1, 0);
                    graphics.pose().scale(scale, scale, 1.0F);
                    graphics.renderItem(new ItemStack(ingredient), 0, 0);
                    graphics.pose().popPose();
                }
            }
        }
    }

    private void drawOutput(GuiGraphics graphics, int arrowX, int arrowY,
            ItemStack output) {
        graphics.drawString(font, Component.literal("→"), arrowX,
                arrowY - 4, SwordexUi.PURPLE_BRIGHT);
        SwordexUi.slot(graphics, arrowX + 14, arrowY - 10, 22, true);
        graphics.renderItem(output, arrowX + 17, arrowY - 7);
    }

    private void drawWrapped(GuiGraphics graphics, String text, int x, int y,
            int maxWidth, int color) {
        int line = 0;
        for (var part : font.split(Component.literal(text), maxWidth)) {
            graphics.drawString(font, part, x, y + line++ * 10, color);
            if (line == 3) break;
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
