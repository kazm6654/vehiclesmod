package com.vehiclesmod.vehicle;

import com.vehiclesmod.VehicleMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public enum VehicleType {
    SIMPLE_CAR(
        "simple_car",
        "Simple Car",
        4.0f,      // max speed
        0.15f,     // acceleration
        0.95f,     // friction
        1000,      // fuel capacity
        27,        // inventory slots
        "car_simple"
    ),
    SEDAN(
        "sedan",
        "Sedan",
        6.0f,
        0.12f,
        0.93f,
        1500,
        36,
        "car_sedan"
    ),
    TRUCK(
        "truck",
        "Truck",
        4.5f,
        0.08f,
        0.9f,
        2000,
        54,
        "car_truck"
    );

    private final String id;
    private final String displayName;
    private final float maxSpeed;
    private final float acceleration;
    private final float friction;
    private final int fuelCapacity;
    private final int inventorySlots;
    private final String modelName;

    private Supplier<Item> itemSupplier;

    VehicleType(String id, String displayName, float maxSpeed, float acceleration,
                float friction, int fuelCapacity, int inventorySlots, String modelName) {
        this.id = id;
        this.displayName = displayName;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.friction = friction;
        this.fuelCapacity = fuelCapacity;
        this.inventorySlots = inventorySlots;
        this.modelName = modelName;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public float getMaxSpeed() { return maxSpeed; }
    public float getAcceleration() { return acceleration; }
    public float getFriction() { return friction; }
    public int getFuelCapacity() { return fuelCapacity; }
    public int getInventorySlots() { return inventorySlots; }
    public String getModelName() { return modelName; }

    public ResourceLocation getModelLocation() {
        return ResourceLocation.fromNamespaceAndPath(VehicleMod.MOD_ID, "entity/" + modelName);
    }

    public void setItemSupplier(Supplier<Item> supplier) {
        this.itemSupplier = supplier;
    }

    public Item getItem() {
        return itemSupplier != null ? itemSupplier.get() : null;
    }

    public static VehicleType fromString(String id) {
        for (VehicleType type : values()) {
            if (type.id.equals(id)) return type;
        }
        return SIMPLE_CAR;
    }
}