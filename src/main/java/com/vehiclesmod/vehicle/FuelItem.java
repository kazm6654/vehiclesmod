package com.vehiclesmod.vehicle;

import com.vehiclesmod.VehicleMod;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public class FuelItem extends Item {
    public static final DeferredRegister<Item> FUEL_ITEMS = DeferredRegister.createItems(VehicleMod.MOD_ID);

    public static final Supplier<Item> GASOLINE = FUEL_ITEMS.register("gasoline", () ->
        new FuelItem(500, "Gasoline", 0xFFD700)
    );
    public static final Supplier<Item> DIESEL = FUEL_ITEMS.register("diesel", () ->
        new FuelItem(600, "Diesel", 0x8B4513)
    );
    public static final Supplier<Item> ELECTRIC_CHARGE = FUEL_ITEMS.register("electric_charge", () ->
        new FuelItem(1000, "Electric Charge", 0x00FFFF)
    );

    private final int fuelValue;
    private final String fuelName;
    private final int color;

    private FuelItem(int fuelValue, String fuelName, int color) {
        super(new Item.Properties().stacksTo(64).fireResistant());
        this.fuelValue = fuelValue;
        this.fuelName = fuelName;
        this.color = color;
    }

    public int getFuelValue() {
        return fuelValue;
    }

    public String getFuelName() {
        return fuelName;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Fuel Value: " + fuelValue).withStyle(net.minecraft.ChatFormatting.GOLD));
        tooltip.add(Component.literal("Type: " + fuelName).withStyle(net.minecraft.ChatFormatting.AQUA));
        super.appendHoverText(stack, context, tooltip, flag);
    }

    public static void register() {
        FUEL_ITEMS.register(VehicleMod.MOD_ID);
    }
}