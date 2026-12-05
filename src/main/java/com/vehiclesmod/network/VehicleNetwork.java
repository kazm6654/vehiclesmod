package com.vehiclesmod.network;

import com.vehiclesmod.VehicleMod;
import com.vehiclesmod.vehicle.VehicleEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.network.PacketDistributor;

public class VehicleNetwork {
    public static void register() {
        PayloadRegistrar registrar = net.neoforged.neoforge.network.registration.PayloadRegistrar.create(VehicleMod.MOD_ID);
        registrar.playToServer(VehicleControlPacket.TYPE, VehicleControlPacket.STREAM_CODEC, VehicleControlPacket::handle);
        registrar.playToClient(VehicleSyncPacket.TYPE, VehicleSyncPacket.STREAM_CODEC, VehicleSyncPacket::handle);
    }

    public static void sendToServer(CustomPacketPayload packet) {
        PacketDistributor.sendToServer(packet);
    }

    public static void sendToTracking(Entity entity, CustomPacketPayload packet) {
        PacketDistributor.sendToPlayersTrackingChunk(entity.level(), entity.chunkPosition(), packet);
    }

    public static void sendToPlayer(net.minecraft.server.level.ServerPlayer player, CustomPacketPayload packet) {
        PacketDistributor.sendToPlayer(player, packet);
    }

    // Vehicle Control Packet (Client -> Server)
    public record VehicleControlPacket(
        int entityId,
        boolean forward, boolean backward, boolean left, boolean right,
        boolean brake, boolean handbrake
    ) implements CustomPacketPayload {
        public static final Type<VehicleControlPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(VehicleMod.MOD_ID, "vehicle_control"));
        public static final StreamCodec<FriendlyByteBuf, VehicleControlPacket> STREAM_CODEC = StreamCodec.composite(
            FriendlyByteBuf::readVarInt, VehicleControlPacket::entityId,
            FriendlyByteBuf::readBoolean, VehicleControlPacket::forward,
            FriendlyByteBuf::readBoolean, VehicleControlPacket::backward,
            FriendlyByteBuf::readBoolean, VehicleControlPacket::left,
            FriendlyByteBuf::readBoolean, VehicleControlPacket::right,
            FriendlyByteBuf::readBoolean, VehicleControlPacket::brake,
            FriendlyByteBuf::readBoolean, VehicleControlPacket::handbrake,
            VehicleControlPacket::new
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(VehicleControlPacket packet, IPayloadContext context) {
            context.enqueueWork(() -> {
                if (context.player() != null) {
                    net.minecraft.world.level.Level level = context.player().level();
                    net.minecraft.world.entity.Entity entity = level.getEntity(packet.entityId);
                    if (entity instanceof VehicleEntity vehicle) {
                        vehicle.setInput(packet.forward, packet.backward, packet.left, packet.right, packet.brake, packet.handbrake);
                    }
                }
            });
        }
    }

    // Vehicle Sync Packet (Server -> Client)
    public record VehicleSyncPacket(
        int entityId,
        int fuel,
        float speed,
        float yaw
    ) implements CustomPacketPayload {
        public static final Type<VehicleSyncPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(VehicleMod.MOD_ID, "vehicle_sync"));
        public static final StreamCodec<FriendlyByteBuf, VehicleSyncPacket> STREAM_CODEC = StreamCodec.composite(
            FriendlyByteBuf::readVarInt, VehicleSyncPacket::entityId,
            FriendlyByteBuf::readVarInt, VehicleSyncPacket::fuel,
            FriendlyByteBuf::readFloat, VehicleSyncPacket::speed,
            FriendlyByteBuf::readFloat, VehicleSyncPacket::yaw,
            VehicleSyncPacket::new
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(VehicleSyncPacket packet, IPayloadContext context) {
            context.enqueueWork(() -> {
                net.minecraft.world.level.Level level = context.player().level();
                net.minecraft.world.entity.Entity entity = level.getEntity(packet.entityId);
                if (entity instanceof VehicleEntity vehicle) {
                    vehicle.getEntityData().set(VehicleEntity.DATA_FUEL, packet.fuel);
                    vehicle.currentSpeed = packet.speed;
                    vehicle.setYRot(packet.yaw);
                }
            });
        }
    }
}