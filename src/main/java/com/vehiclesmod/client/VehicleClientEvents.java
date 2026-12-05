package com.vehiclesmod.client;

import com.vehiclesmod.VehicleMod;
import com.vehiclesmod.vehicle.VehicleEntity;
import com.vehiclesmod.vehicle.VehicleRegistry;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = VehicleMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class VehicleClientEvents {
    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(
            VehicleRegistry.ENTITY_TYPES.getEntries().stream()
                .filter(e -> e.getKey().getPath().equals("simple_car"))
                .findFirst()
                .map(e -> e.get())
                .orElseThrow(),
            VehicleRenderer::new
        );

        event.registerEntityRenderer(
            VehicleRegistry.ENTITY_TYPES.getEntries().stream()
                .filter(e -> e.getKey().getPath().equals("sedan"))
                .findFirst()
                .map(e -> e.get())
                .orElseThrow(),
            VehicleRenderer::new
        );

        event.registerEntityRenderer(
            VehicleRegistry.ENTITY_TYPES.getEntries().stream()
                .filter(e -> e.getKey().getPath().equals("truck"))
                .findFirst()
                .map(e -> e.get())
                .orElseThrow(),
            VehicleRenderer::new
        );
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(VehicleModel.LAYER_LOCATION, VehicleModel::createBodyLayer);
    }
}