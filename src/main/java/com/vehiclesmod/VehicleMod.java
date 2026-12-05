package com.vehiclesmod;

import com.vehiclesmod.vehicle.VehicleRegistry;
import com.vehiclesmod.vehicle.VehicleType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(VehicleMod.MOD_ID)
public class VehicleMod {
    public static final String MOD_ID = "vehiclesmod";

    public VehicleMod(IEventBus modEventBus, ModContainer modContainer) {
        // Register vehicles
        VehicleRegistry.ITEMS.register(modEventBus);
        VehicleRegistry.ENTITY_TYPES.register(modEventBus);

        // Register creative tab
        modEventBus.addListener(this::addCreative);

        // Register network packets
        VehicleNetwork.register();

        // Register key bindings (client only)
        if (net.minecraft.client.Minecraft.getInstance() != null) {
            VehicleKeyBindings.register();
        }
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == net.minecraft.core.registries.CreativeModeTabs.TOOLS_AND_UTILITIES) {
            for (VehicleType type : VehicleType.values()) {
                event.accept(type.getItem());
            }
        }
    }
}