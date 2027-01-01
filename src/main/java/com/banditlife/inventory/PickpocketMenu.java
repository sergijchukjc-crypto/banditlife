package com.banditlife.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Random;

public class PickpocketMenu extends AbstractContainerMenu {
    private final Container lootContainer;
    private final Villager targetVillager;

    public PickpocketMenu(int containerId, Inventory playerInv, Villager villager) {
        super(MenuType.GENERIC_9x1, containerId);
        this.targetVillager = villager;
        this.lootContainer = new SimpleContainer(9);

        populateVillagerLoot();

        for (int i = 0; i < 4; i++) {
            this.addSlot(new Slot(lootContainer, i, 44 + i * 24, 20) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }

                @Override
                public int getMaxStackSize() {
                    return 1;
                }
            });
        }

        for (int i = 4; i < 9; i++) {
            this.addSlot(new Slot(lootContainer, i, -1000, -1000) {
                @Override
                public boolean mayPlace(ItemStack stack) { return false; }
                @Override
                public boolean mayPickup(Player player) { return false; }
            });
        }

        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 51 + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, 109));
        }
    }

    private void populateVillagerLoot() {
        Random rand = new Random();
        ItemStack[] pool = new ItemStack[]{
                new ItemStack(Items.EMERALD, 1),
                new ItemStack(Items.GOLD_NUGGET, 1),
                new ItemStack(Items.BREAD, 1),
                new ItemStack(Items.IRON_NUGGET, 1),
                new ItemStack(Items.GOLDEN_APPLE, 1),
                new ItemStack(Items.BOOK, 1),
                new ItemStack(Items.COMPASS, 1)
        };
        for (int i = 0; i < 4; i++) {
            if (rand.nextFloat() < 0.75f) {
                ItemStack chosen = pool[rand.nextInt(pool.length)].copy();
                chosen.setCount(1);
                lootContainer.setItem(i, chosen);
            }
        }
    }

    public Villager getTargetVillager() {
        return targetVillager;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem() && index < 4) {
            ItemStack stackInSlot = slot.getItem();
            itemstack = stackInSlot.copy();
            if (!this.moveItemStackTo(stackInSlot, 9, 45, true)) {
                return ItemStack.EMPTY;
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
        return targetVillager != null && targetVillager.isAlive() && player.distanceToSqr(targetVillager) < 25.0D;
    }
}
