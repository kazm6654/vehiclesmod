package com.vehiclesmod.client;

import com.vehiclesmod.VehicleMod;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = VehicleMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class VehicleKeyBindings {
    public static final KeyMapping HANDBRAKE = new KeyMapping(
        "key.vehiclesmod.handbrake",
        KeyConflictContext.IN_GAME,
        GLFW.GLFW_KEY_SPACE,
        "key.categories.vehiclesmod"
    );

    public static final KeyMapping HORN = new KeyMapping(
        "key.vehiclesmod.horn",
        KeyConflictContext.IN_GAME,
        GLFW.GLFW_KEY_H,
        "key.categories.vehiclesmod"
    );

    public static final KeyMapping TOGGLE_LIGHTS = new KeyMapping(
        "key.vehiclesmod.toggle_lights",
        KeyConflictContext.IN_GAME,
        GLFW.GLFW_KEY_L,
        "key.categories.vehiclesmod"
    );

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(HANDBRAKE);
        event.register(HORN);
        event.register(TOGGLE_LIGHTS);
    }

    public static void register() {
        // Called from mod constructor to ensure registration
    }
}