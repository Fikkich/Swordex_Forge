package com.swordex;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

public final class GrandForgeMenu extends AbstractContainerMenu {
    public static final int GRID_SIZE = 81;
    private final SimpleContainer grid = new SimpleContainer(GRID_SIZE);
    private final SimpleContainer result = new SimpleContainer(1);
    private final ContainerLevelAccess access;
    private final Inventory playerInventory;
    private SwordDefinition match;
    private int craftProgress;
    private final DataSlot progressData = new DataSlot() {
        @Override public int get() { return craftProgress; }
        @Override public void set(int value) { craftProgress = value; }
    };

    public GrandForgeMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public GrandForgeMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(SwordexMod.GRAND_FORGE_MENU.get(), containerId);
        this.access = access;
        this.playerInventory = inventory;
        grid.addListener(this::slotsChanged);
        addDataSlot(progressData);

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(grid, row * 9 + col, 13 + col * 18, 48 + row * 18));
            }
        }
        addSlot(new OutputSlot(result, 0, 184, 112));

        int startX = 227;
        int startY = 128;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, startX + col * 18, startY + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, startX + col * 18, startY + 58));
        }
    }

    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);
        SwordDefinition found = null;
        for (int i = 70; i < 100; i++) {
            SwordDefinition candidate = SwordexMod.DEFINITIONS.get(i);
            if (matches(candidate)) {
                found = candidate;
                break;
            }
        }
        if (found != match) {
            match = found;
            craftProgress = 0;
            result.setItem(0, ItemStack.EMPTY);
        }
        if (match == null) {
            craftProgress = 0;
            result.setItem(0, ItemStack.EMPTY);
        }
        broadcastChanges();
    }

    @Override
    public void broadcastChanges() {
        if (match != null && result.getItem(0).isEmpty() && craftProgress < 100) {
            craftProgress++;
            if (craftProgress >= 100) {
                result.setItem(0, new ItemStack(
                        SwordexMod.SWORDS.get(match.index()).get()));
                access.execute((level, pos) -> level.playSound(null, pos,
                        SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1.0F, 1.15F));
            }
        }
        super.broadcastChanges();
    }

    public int craftProgress() {
        return craftProgress;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id < 70 || id >= 100) return false;
        if (player.level().isClientSide()) return true;
        return autoFill(player, SwordexMod.DEFINITIONS.get(id));
    }

    private boolean autoFill(Player player, SwordDefinition definition) {
        for (int cell = 0; cell < GRID_SIZE; cell++) {
            ItemStack stack = grid.removeItemNoUpdate(cell);
            if (!stack.isEmpty()) playerInventory.placeItemBackInInventory(stack);
        }
        java.util.Map<Item, Integer> required = new java.util.HashMap<>();
        for (int cell = 0; cell < GRID_SIZE; cell++) {
            Item item = definition.ingredientAt(cell);
            if (item != net.minecraft.world.item.Items.AIR) {
                required.merge(item, 1, Integer::sum);
            }
        }
        for (var entry : required.entrySet()) {
            int available = 0;
            for (int slot = 0; slot < playerInventory.getContainerSize(); slot++) {
                ItemStack stack = playerInventory.getItem(slot);
                if (stack.is(entry.getKey())) available += stack.getCount();
            }
            if (available < entry.getValue()) {
                player.displayClientMessage(Component.literal(
                        SwordexLanguage.text("Недостаточно ингредиентов",
                                "Not enough ingredients")), true);
                slotsChanged(grid);
                return false;
            }
        }
        for (int cell = 0; cell < GRID_SIZE; cell++) {
            Item requiredItem = definition.ingredientAt(cell);
            if (requiredItem == net.minecraft.world.item.Items.AIR) continue;
            for (int slot = 0; slot < playerInventory.getContainerSize(); slot++) {
                if (playerInventory.getItem(slot).is(requiredItem)) {
                    grid.setItem(cell, playerInventory.removeItem(slot, 1));
                    break;
                }
            }
        }
        slotsChanged(grid);
        return true;
    }

    private boolean matches(SwordDefinition definition) {
        for (int cell = 0; cell < GRID_SIZE; cell++) {
            var required = definition.ingredientAt(cell);
            ItemStack supplied = grid.getItem(cell);
            if (required == net.minecraft.world.item.Items.AIR) {
                if (!supplied.isEmpty()) return false;
            } else if (!supplied.is(required)) {
                return false;
            }
        }
        return true;
    }

    private void consumeRecipe() {
        if (match == null) return;
        for (int cell = 0; cell < GRID_SIZE; cell++) {
            if (match.ingredientAt(cell) != net.minecraft.world.item.Items.AIR) {
                grid.removeItem(cell, 1);
            }
        }
        craftProgress = 0;
        slotsChanged(grid);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, SwordexMod.GRAND_FORGE.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack original = slot.getItem();
        ItemStack copy = original.copy();
        if (index == GRID_SIZE) {
            if (!moveItemStackTo(original, GRID_SIZE + 1, slots.size(), true)) return ItemStack.EMPTY;
            slot.onQuickCraft(original, copy);
        } else if (index > GRID_SIZE) {
            if (!moveItemStackTo(original, 0, GRID_SIZE, false)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(original, GRID_SIZE + 1, slots.size(), false)) {
            return ItemStack.EMPTY;
        }
        if (original.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player, original);
        return copy;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        clearContainer(player, grid);
    }

    private final class OutputSlot extends Slot {
        private OutputSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public void onTake(Player player, ItemStack stack) {
            consumeRecipe();
            super.onTake(player, stack);
        }
    }
}
