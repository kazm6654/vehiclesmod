package com.vehiclesmod.vehicle;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class VehicleMenu extends AbstractContainerMenu {
    private final VehicleEntity vehicle;
    private final ContainerLevelAccess access;

    public VehicleMenu(int containerId, Inventory playerInventory, VehicleEntity vehicle) {
        super(null, containerId);
        this.vehicle = vehicle;
        this.access = ContainerLevelAccess.create(vehicle.level(), vehicle.blockPosition());

        // Vehicle inventory slots
        int vehicleSlots = vehicle.getContainerSize();
        int rows = (vehicleSlots + 8) / 9; // 9 columns
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < 9; col++) {
                int index = row * 9 + col;
                if (index < vehicleSlots) {
                    this.addSlot(new Slot(vehicle.getInventory(), index, 8 + col * 18, 8 + row * 18));
                }
            }
        }

        // Player inventory
        int startY = 8 + rows * 18 + 4;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, 9 + row * 9 + col, 8 + col * 18, startY + row * 18));
            }
        }

        // Player hotbar
        int hotbarY = startY + 3 * 18 + 4;
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, hotbarY));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (slot != null && slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            itemStack = slotStack.copy();

            int vehicleSlots = vehicle.getContainerSize();

            if (index < vehicleSlots) {
                // Move from vehicle to player
                if (!this.moveItemStackTo(slotStack, vehicleSlots, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // Move from player to vehicle
                if (!this.moveItemStackTo(slotStack, 0, vehicleSlots, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (slotStack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }

        return itemStack;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, net.minecraft.world.level.block.Blocks.AIR);
    }
}