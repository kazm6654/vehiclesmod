package com.vehiclesmod.vehicle;

import com.vehiclesmod.VehicleMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class VehicleItem extends Item {
    private final VehicleType vehicleType;

    public VehicleItem(VehicleType vehicleType) {
        super(new Item.Properties().stacksTo(1).fireResistant());
        this.vehicleType = vehicleType;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        Player player = context.getPlayer();
        if (player == null) return InteractionResult.FAIL;

        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        BlockState state = level.getBlockState(pos);

        if (!state.getCollisionShape(level, pos).isEmpty()) {
            return InteractionResult.FAIL;
        }

        VehicleEntity vehicle = new VehicleEntity(
            VehicleRegistry.ENTITY_TYPES.getEntries().stream()
                .filter(e -> e.getKey().getPath().equals(vehicleType.getId()))
                .findFirst()
                .map(e -> e.get())
                .orElseThrow(),
            level
        );
        vehicle.setVehicleType(vehicleType);
        vehicle.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        vehicle.setOwnerUUID(player.getUUID());
        level.addFreshEntity(vehicle);

        if (!player.getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.vehiclesmod." + vehicleType.getId() + ".desc")
            .withStyle(net.minecraft.ChatFormatting.GRAY));
        tooltip.add(Component.literal("Speed: " + vehicleType.getMaxSpeed() + " m/s").withStyle(net.minecraft.ChatFormatting.BLUE));
        tooltip.add(Component.literal("Fuel: " + vehicleType.getFuelCapacity()).withStyle(net.minecraft.ChatFormatting.GOLD));
        tooltip.add(Component.literal("Storage: " + vehicleType.getInventorySlots() + " slots").withStyle(net.minecraft.ChatFormatting.GREEN));
        super.appendHoverText(stack, context, tooltip, flag);
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }
}