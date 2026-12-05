package com.vehiclesmod.vehicle;

import com.vehiclesmod.VehicleMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.NetworkHooks;

import java.util.Optional;
import java.util.UUID;

public class VehicleEntity extends Entity implements ContainerListener {
    private static final EntityDataAccessor<Integer> DATA_FUEL = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_MAX_FUEL = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> DATA_VEHICLE_TYPE = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    private final SimpleContainer inventory;
    private VehicleType vehicleType;
    private float currentSpeed = 0f;
    private float yawVelocity = 0f;
    private boolean braking = false;
    private boolean handbrake = false;

    // Input state (synced from client)
    private boolean inputForward = false;
    private boolean inputBackward = false;
    private boolean inputLeft = false;
    private boolean inputRight = false;
    private boolean inputBrake = false;
    private boolean inputHandbrake = false;

    public VehicleEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.inventory = new SimpleContainer(27);
        this.vehicleType = VehicleType.SIMPLE_CAR;
        this.blocksBuilding = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_FUEL, 0);
        builder.define(DATA_MAX_FUEL, vehicleType.getFuelCapacity());
        builder.define(DATA_VEHICLE_TYPE, vehicleType.getId());
        builder.define(DATA_OWNER, Optional.empty());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.setFuel(tag.getInt("Fuel"));
        this.vehicleType = VehicleType.fromString(tag.getString("VehicleType"));
        this.getEntityData().set(DATA_MAX_FUEL, vehicleType.getFuelCapacity());
        this.getEntityData().set(DATA_VEHICLE_TYPE, vehicleType.getId());

        if (tag.hasUUID("Owner")) {
            this.setOwnerUUID(tag.getUUID("Owner"));
        }

        // Read inventory
        if (tag.contains("Inventory")) {
            net.minecraft.nbt.ListTag listTag = tag.getList("Inventory", 10);
            for (int i = 0; i < listTag.size(); i++) {
                CompoundTag itemTag = listTag.getCompound(i);
                int slot = itemTag.getByte("Slot") & 255;
                if (slot >= 0 && slot < this.inventory.getContainerSize()) {
                    this.inventory.setItem(slot, ItemStack.of(itemTag));
                }
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Fuel", this.getFuel());
        tag.putString("VehicleType", this.vehicleType.getId());
        if (this.getOwnerUUID().isPresent()) {
            tag.putUUID("Owner", this.getOwnerUUID().get());
        }

        // Save inventory
        net.minecraft.nbt.ListTag listTag = new net.minecraft.nbt.ListTag();
        for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            ItemStack stack = this.inventory.getItem(i);
            if (!stack.isEmpty()) {
                CompoundTag itemTag = new CompoundTag();
                itemTag.putByte("Slot", (byte) i);
                stack.save(itemTag);
                listTag.add(itemTag);
            }
        }
        tag.put("Inventory", listTag);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            clientTick();
        } else {
            serverTick();
        }
    }

    private void clientTick() {
        // Handle input for local player driving
        if (this.getControllingPassenger() instanceof Player player && player == this.level().getLocalPlayer()) {
            this.inputForward = player.zza > 0;
            this.inputBackward = player.zza < 0;
            this.inputLeft = player.xxa < 0;
            this.inputRight = player.xxa > 0;
            this.inputBrake = player.isShiftKeyDown();
            this.inputHandbrake = player.isSecondaryUseActive(); // Space for handbrake

            // Send input to server
            VehicleNetwork.sendToServer(new VehicleControlPacket(
                this.getId(),
                inputForward, inputBackward, inputLeft, inputRight,
                inputBrake, inputHandbrake
            ));
        }

        // Interpolation for smooth movement
        if (this.currentSpeed > 0) {
            this.moveVehicle();
        }
    }

    private void serverTick() {
        // Process input
        this.processInput();

        // Physics
        this.applyPhysics();

        // Fuel consumption
        if (this.currentSpeed > 0.1f && this.getFuel() > 0) {
            this.consumeFuel(1); // 1 unit per tick at speed
        }

        // Sync to clients periodically
        if (this.tickCount % 20 == 0) {
            this.syncFuel();
        }
    }

    private void processInput() {
        float accel = this.vehicleType.getAcceleration();
        float maxSpeed = this.vehicleType.getMaxSpeed();
        float friction = this.vehicleType.getFriction();

        // Acceleration
        if (this.inputForward && this.getFuel() > 0) {
            this.currentSpeed = Math.min(this.currentSpeed + accel, maxSpeed);
        } else if (this.inputBackward) {
            this.currentSpeed = Math.max(this.currentSpeed - accel * 0.5f, -maxSpeed * 0.5f);
        }

        // Turning
        if (this.currentSpeed != 0) {
            float turnSpeed = 1.5f * (this.currentSpeed / maxSpeed);
            if (this.inputLeft) this.yawVelocity -= turnSpeed;
            if (this.inputRight) this.yawVelocity += turnSpeed;
        }

        // Braking
        if (this.inputBrake || this.inputHandbrake) {
            this.braking = true;
            float brakeForce = this.inputHandbrake ? 0.3f : 0.15f;
            this.currentSpeed *= (1 - brakeForce);
            if (Math.abs(this.currentSpeed) < 0.05f) this.currentSpeed = 0;
        } else {
            this.braking = false;
        }

        // Apply friction
        if (!this.inputForward && !this.inputBackward) {
            this.currentSpeed *= friction;
            if (Math.abs(this.currentSpeed) < 0.01f) this.currentSpeed = 0;
        }

        // Dampen yaw velocity
        this.yawVelocity *= 0.9f;
    }

    private void applyPhysics() {
        if (this.currentSpeed == 0 && this.yawVelocity == 0) return;

        // Update rotation
        this.setYRot(this.getYRot() + this.yawVelocity);

        // Calculate movement vector
        double radians = Math.toRadians(this.getYRot());
        double x = -Math.sin(radians) * this.currentSpeed;
        double z = Math.cos(radians) * this.currentSpeed;

        // Move
        this.setDeltaMovement(x, this.getDeltaMovement().y, z);
        this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
    }

    private void moveVehicle() {
        // Client-side interpolation for smooth rendering
        double radians = Math.toRadians(this.getYRot());
        double x = -Math.sin(radians) * this.currentSpeed;
        double z = Math.cos(radians) * this.currentSpeed;
        this.setPos(this.getX() + x, this.getY(), this.getZ() + z);
    }

    public void setInput(boolean forward, boolean backward, boolean left, boolean right, boolean brake, boolean handbrake) {
        this.inputForward = forward;
        this.inputBackward = backward;
        this.inputLeft = left;
        this.inputRight = right;
        this.inputBrake = brake;
        this.inputHandbrake = handbrake;
    }

    // Fuel methods
    public int getFuel() {
        return this.getEntityData().get(DATA_FUEL);
    }

    public void setFuel(int fuel) {
        this.getEntityData().set(DATA_FUEL, Math.max(0, Math.min(fuel, this.getMaxFuel())));
    }

    public int getMaxFuel() {
        return this.getEntityData().get(DATA_MAX_FUEL);
    }

    public void addFuel(int amount) {
        this.setFuel(this.getFuel() + amount);
    }

    public void consumeFuel(int amount) {
        this.setFuel(this.getFuel() - amount);
    }

    public float getFuelRatio() {
        return (float) this.getFuel() / this.getMaxFuel();
    }

    // Vehicle type
    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(VehicleType type) {
        this.vehicleType = type;
        this.getEntityData().set(DATA_VEHICLE_TYPE, type.getId());
        this.getEntityData().set(DATA_MAX_FUEL, type.getFuelCapacity());
        this.inventory.setContainerSize(type.getInventorySlots());
    }

    // Owner
    public Optional<UUID> getOwnerUUID() {
        return this.getEntityData().get(DATA_OWNER);
    }

    public void setOwnerUUID(UUID uuid) {
        this.getEntityData().set(DATA_OWNER, Optional.ofNullable(uuid));
    }

    public boolean isOwner(Player player) {
        return this.getOwnerUUID().map(uuid -> uuid.equals(player.getUUID())).orElse(false);
    }

    // Inventory
    public SimpleContainer getInventory() {
        return inventory;
    }

    @Override
    public int getContainerSize() {
        return inventory.getContainerSize();
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (!inventory.getItem(i).isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return inventory.getItem(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return inventory.removeItem(slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return inventory.removeItemNoUpdate(slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        inventory.setItem(slot, stack);
    }

    @Override
    public void setChanged() {
        inventory.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return this.isAlive() && player.distanceToSqr(this) < 64.0;
    }

    @Override
    public void clearContent() {
        inventory.clearContent();
    }

    @Override
    public void containerChanged(net.minecraft.world.inventory.Container container) {
        // Sync inventory changes if needed
    }

    // Interaction
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand();

        // Try to add fuel
        if (stack.getItem() instanceof FuelItem fuelItem) {
            if (this.getFuel() < this.getMaxFuel()) {
                int space = this.getMaxFuel() - this.getFuel();
                int amount = Math.min(space, fuelItem.getFuelValue() * stack.getCount());
                this.addFuel(amount);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                this.playSound(SoundEvents.GENERIC_DRINK, 1.0f, 1.0f);
                return InteractionResult.SUCCESS;
            }
        }

        // Open inventory (sneak + right click)
        if (player.isShiftKeyDown() && hand == InteractionHand.MAIN_HAND) {
            if (!this.level().isClientSide()) {
                NetworkHooks.openScreen((ServerPlayer) player, this, buf -> {
                    buf.writeInt(this.getId());
                });
            }
            return InteractionResult.SUCCESS;
        }

        // Mount
        if (!this.level().isClientSide() && this.getControllingPassenger() == null) {
            player.startRiding(this);
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        // Drop inventory items
        if (!this.level().isClientSide()) {
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack stack = inventory.getItem(i);
                if (!stack.isEmpty()) {
                    this.spawnAtLocation(stack);
                }
            }

            // Drop the vehicle item
            if (vehicleType.getItem() != null) {
                this.spawnAtLocation(new ItemStack(vehicleType.getItem()));
            }
        }
        super.remove(reason);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) return false;

        // Damage logic - could reduce fuel, break parts, etc.
        this.playSound(SoundEvents.METAL_HIT, 1.0f, 1.0f);
        return super.hurt(source, amount);
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    @Override
    public void push(Entity entity) {
        if (entity instanceof Player) return;
        super.push(entity);
    }

    // Container/Menu
    @Override
    public AbstractContainerMenu createMenu(int containerId, net.minecraft.world.inventory.Inventory playerInventory, Player player) {
        return new VehicleMenu(containerId, playerInventory, this);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("entity.vehiclesmod." + vehicleType.getId());
    }

    // Sync
    public void syncFuel() {
        if (!this.level().isClientSide()) {
            VehicleNetwork.sendToTracking(this, new VehicleSyncPacket(
                this.getId(), this.getFuel(), this.currentSpeed, this.getYRot()
            ));
        }
    }

    public float getCurrentSpeed() {
        return currentSpeed;
    }

    public float getYawVelocity() {
        return yawVelocity;
    }
}