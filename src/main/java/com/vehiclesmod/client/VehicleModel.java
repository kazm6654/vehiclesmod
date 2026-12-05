package com.vehiclesmod.client;

import com.vehiclesmod.VehicleMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class VehicleModel extends EntityModel<VehicleRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
        ResourceLocation.fromNamespaceAndPath(VehicleMod.MOD_ID, "vehicle"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart wheelFL;
    private final ModelPart wheelFR;
    private final ModelPart wheelRL;
    private final ModelPart wheelRR;
    private final ModelPart steeringWheel;

    public VehicleModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.wheelFL = root.getChild("wheel_fl");
        this.wheelFR = root.getChild("wheel_fr");
        this.wheelRL = root.getChild("wheel_rl");
        this.wheelRR = root.getChild("wheel_rr");
        this.steeringWheel = body.getChild("steering_wheel");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Body
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-8.0f, -6.0f, -16.0f, 16.0f, 12.0f, 32.0f, new CubeDeformation(0.0f))
            .texOffs(0, 44).addBox(-6.0f, -10.0f, -8.0f, 12.0f, 4.0f, 16.0f, new CubeDeformation(0.0f)), // Roof
            PartPose.offset(0.0f, 18.0f, 0.0f));

        // Steering wheel
        body.addOrReplaceChild("steering_wheel", CubeListBuilder.create()
            .texOffs(56, 0).addBox(-1.5f, -1.5f, -1.5f, 3.0f, 3.0f, 3.0f, new CubeDeformation(0.0f)),
            PartPose.offset(-5.0f, -5.0f, -5.0f));

        // Wheels
        // Front Left
        root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(0, 64).addBox(-2.0f, -7.0f, -2.0f, 4.0f, 14.0f, 4.0f, new CubeDeformation(0.0f)),
            PartPose.offset(-8.0f, 11.0f, -12.0f));

        // Front Right
        root.addOrReplaceChild("wheel_fr", CubeListBuilder.create()
            .texOffs(16, 64).addBox(-2.0f, -7.0f, -2.0f, 4.0f, 14.0f, 4.0f, new CubeDeformation(0.0f)),
            PartPose.offset(8.0f, 11.0f, -12.0f));

        // Rear Left
        root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(32, 64).addBox(-2.0f, -7.0f, -2.0f, 4.0f, 14.0f, 4.0f, new CubeDeformation(0.0f)),
            PartPose.offset(-8.0f, 11.0f, 12.0f));

        // Rear Right
        root.addOrReplaceChild("wheel_rr", CubeListBuilder.create()
            .texOffs(48, 64).addBox(-2.0f, -7.0f, -2.0f, 4.0f, 14.0f, 4.0f, new CubeDeformation(0.0f)),
            PartPose.offset(8.0f, 11.0f, 12.0f));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(VehicleRenderState state) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        // Wheel rotation based on speed
        float wheelRotation = state.speed * 20.0f; // Adjust multiplier as needed
        this.wheelFL.xRot = wheelRotation;
        this.wheelFR.xRot = wheelRotation;
        this.wheelRL.xRot = wheelRotation;
        this.wheelRR.xRot = wheelRotation;

        // Steering wheel rotation based on yaw velocity
        float steeringAngle = state.yawVelocity * 0.5f;
        this.steeringWheel.zRot = steeringAngle;

        // Front wheels turn
        float turnAngle = state.yawVelocity * 0.3f;
        this.wheelFL.yRot = turnAngle;
        this.wheelFR.yRot = turnAngle;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    @Override
    public ModelPart root() {
        return root;
    }
}