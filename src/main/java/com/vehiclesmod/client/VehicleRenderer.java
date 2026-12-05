package com.vehiclesmod.client;

import com.vehiclesmod.VehicleMod;
import com.vehiclesmod.vehicle.VehicleEntity;
import com.vehiclesmod.vehicle.VehicleType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.VehicleRenderState;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class VehicleRenderer extends EntityRenderer<VehicleEntity, VehicleRenderState> {
    private final VehicleModel model;

    public VehicleRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new VehicleModel(context.bakeLayer(VehicleModel.LAYER_LOCATION));
    }

    @Override
    public VehicleRenderState createRenderState() {
        return new VehicleRenderState();
    }

    @Override
    public void extractRenderState(VehicleEntity entity, VehicleRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.vehicleType = entity.getVehicleType().getModelName();
        state.yaw = entity.getYRot();
        state.speed = entity.getCurrentSpeed();
        state.fuelRatio = entity.getFuelRatio();
    }

    @Override
    public void render(VehicleRenderState state, net.minecraft.client.renderer.MultiBufferSource bufferSource, int packedLight) {
        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(VehicleMod.MOD_ID, "textures/entity/" + state.vehicleType + ".png");

        this.model.setupAnim(state);

        net.minecraft.client.renderer.RenderType renderType = net.minecraft.client.renderer.RenderType.entityCutoutNoCull(texture);
        this.model.renderToBuffer(state, bufferSource.getBuffer(renderType), packedLight, net.minecraft.client.renderer.LightTexture.FULL_BRIGHT, 1.0f, 1.0f, 1.0f, 1.0f);
    }

    @Override
    public ResourceLocation getTextureLocation(VehicleRenderState state) {
        return ResourceLocation.fromNamespaceAndPath(VehicleMod.MOD_ID, "textures/entity/" + state.vehicleType + ".png");
    }
}