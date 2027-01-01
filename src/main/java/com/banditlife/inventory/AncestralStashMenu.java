package com.banditlife.inventory;

import com.banditlife.capability.PlayerData;
import com.banditlife.util.ModItemResolver;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class AncestralStashMenu extends AbstractContainerMenu {
    private final PlayerData data;
    private final int unlockedSlots;

    public AncestralStashMenu(int containerId, Inventory playerInv, PlayerData data) {
        super(MenuType.GENERIC_9x1, containerId);
        this.data = data;
        this.unlockedSlots = data.getUnlockedStashSlots();

        for (int i = 0; i < 8; i++) {
            final int slotIndex = i;
            this.addSlot(new Slot(data.getAncestralStash(), i, 8 + i * 18, 20) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    if (slotIndex >= unlockedSlots) return false;
                    return !ModItemResolver.isArtifact(stack);
                }

                @Override
                public boolean mayPickup(Player player) {
                    return slotIndex < unlockedSlots;
                }
            });
        }

        this.addSlot(new Slot(data.getAncestralStash(), 7, -1000, -1000) {
            @Override
            public boolean mayPlace(ItemStack stack) { return false; }
            @Override
            public boolean mayPickup(Player player) { return false; }
        });

        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 51 + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, 109));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stackInSlot = slot.getItem();
            itemstack = stackInSlot.copy();

            if (index < 8) {
                if (!this.moveItemStackTo(stackInSlot, 9, 45, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (ModItemResolver.isArtifact(stackInSlot)) {
                    player.displayClientMessage(Component.literal("§cАртефакти заборонено ховати у Тайник Предків!"), true);
                    return ItemStack.EMPTY;
                }
                if (!this.moveItemStackTo(stackInSlot, 0, unlockedSlots, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (stackInSlot.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return itemstack;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
