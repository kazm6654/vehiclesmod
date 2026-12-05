package com.vehiclesmod.vehicle;

import com.vehiclesmod.VehicleMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

public class VehicleRegistry {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, VehicleMod.MOD_ID);
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, VehicleMod.MOD_ID);

    public static void register() {
        // Items are registered via VehicleType enum initialization
        for (VehicleType type : VehicleType.values()) {
            type.setItemSupplier(ITEMS.register(type.getId(), () -> new VehicleItem(type)));
        }

        // Entity types
        ENTITY_TYPES.register("simple_car", () ->
            EntityType.Builder.<VehicleEntity>of(VehicleEntity::new, MobCategory.MISC)
                .sized(1.5f, 1.0f)
                .clientTrackingRange(10)
                .updateInterval(3)
                .build(ResourceLocation.fromNamespaceAndPath(VehicleMod.MOD_ID, "simple_car"))
        );

        ENTITY_TYPES.register("sedan", () ->
            EntityType.Builder.<VehicleEntity>of(VehicleEntity::new, MobCategory.MISC)
                .sized(1.8f, 1.2f)
                .clientTrackingRange(10)
                .updateInterval(3)
                .build(ResourceLocation.fromNamespaceAndPath(VehicleMod.MOD_ID, "sedan"))
        );

        ENTITY_TYPES.register("truck", () ->
            EntityType.Builder.<VehicleEntity>of(VehicleEntity::new, MobCategory.MISC)
                .sized(2.2f, 1.4f)
                .clientTrackingRange(10)
                .updateInterval(3)
                .build(ResourceLocation.fromNamespaceAndPath(VehicleMod.MOD_ID, "truck"))
        );
    }

    // Need to import ResourceLocation
    private static net.minecraft.resources.ResourceLocation ResourceLocation(String modId, String path) {
        return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(modId, path);
    }
}