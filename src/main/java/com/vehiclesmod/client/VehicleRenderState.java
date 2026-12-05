package com.vehiclesmod.client;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.VehicleRenderState as ForgeVehicleRenderState;

public class VehicleRenderState extends EntityRenderState {
    public String vehicleType = "car_simple";
    public float yaw = 0.0f;
    public float yawVelocity = 0.0f;
    public float speed = 0.0f;
    public float fuelRatio = 0.0f;
}