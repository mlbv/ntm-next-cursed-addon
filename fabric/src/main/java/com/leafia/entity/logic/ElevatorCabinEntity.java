/*
 * SPDX-FileCopyrightText: 2026 Leafia
 * SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
 * SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0
 *
 * Copyright (C) 2026 movblock. All rights reserved.
 * Copyright (C) 2026 Leafia. All rights reserved.
 *
 * Licensed under the PolyForm Shield License 1.0.0.
 * You may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://polyformproject.org/licenses/shield/1.0.0/
 *
 * or in the LICENSE file in this repository.
 *
 * Required Notice: Copyright 2026 Leafia (https://github.com/ntmleafia)
 * Required Notice: Copyright 2026 movblock <admin@movblock.mov> (https://github.com/mlbv)
 */

package com.leafia.entity.logic;

import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.capability.ContractLink;
import com.hbm.interfaces.ToolType;
import com.hbm.platform.Platform;
import com.hbm.sound.SoundHandle;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.elevator.ElevatorBufferBlockEntity;
import com.leafia.blockentity.machine.elevator.ElevatorButton;
import com.leafia.blockentity.machine.elevator.ElevatorCabinData;
import com.leafia.blockentity.machine.elevator.ElevatorCollision;
import com.leafia.blockentity.machine.elevator.ElevatorController;
import com.leafia.blockentity.machine.elevator.ElevatorControllerStorage;
import com.leafia.blockentity.machine.elevator.ElevatorLinks;
import com.leafia.blockentity.machine.elevator.ElevatorMotion;
import com.leafia.blockentity.machine.elevator.ElevatorPulleyBlockEntity;
import com.leafia.blockentity.machine.elevator.ElevatorPulleyIndex;
import com.leafia.blockentity.machine.elevator.ElevatorRadioData;
import com.leafia.blockentity.machine.elevator.ElevatorStyle;
import com.leafia.blockentity.machine.elevator.ElevatorView;
import com.leafia.blocks.CursedBlocks;
import com.leafia.blocks.machine.elevator.ElevatorLightBlock;
import com.leafia.blocks.machine.elevator.ElevatorShaftBlock;
import com.leafia.inventory.container.ElevatorCabinMenu;
import com.leafia.items.CursedDataComponents;
import com.leafia.items.CursedItems;
import com.leafia.items.machine.ElevatorChipItem;
import com.leafia.items.machine.ElevatorRadioItem;
import com.leafia.items.machine.ElevatorStyleItem;
import com.leafia.packet.ElevatorButtonFeedbackPayload;
import com.leafia.packet.ElevatorStatePayload;
import com.leafia.sound.CursedSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class ElevatorCabinEntity extends Entity
        implements Container, MenuProvider, ElevatorController.World {
    public static Consumer<ElevatorCabinEntity> CLIENT_TICK =
            entity -> {
                throw new IllegalStateException("Elevator client effects are not installed");
            };
    public static Consumer<ElevatorCabinEntity> CLIENT_REMOVED =
            entity -> {
                throw new IllegalStateException("Elevator client retirement is not installed");
            };
    private static final EntityDataAccessor<Optional<BlockPos>> PULLEY =
            SynchedEntityData.defineId(
                    ElevatorCabinEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    private static final EntityDataAccessor<Float>
            INNER =
                    SynchedEntityData.defineId(
                            ElevatorCabinEntity.class, EntityDataSerializers.FLOAT),
            OUTER =
                    SynchedEntityData.defineId(
                            ElevatorCabinEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer>
            FLOOR =
                    SynchedEntityData.defineId(
                            ElevatorCabinEntity.class, EntityDataSerializers.INT),
            ARROW =
                    SynchedEntityData.defineId(
                            ElevatorCabinEntity.class, EntityDataSerializers.INT),
            MUSIC =
                    SynchedEntityData.defineId(
                            ElevatorCabinEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> DISPLAY =
            SynchedEntityData.defineId(ElevatorCabinEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> EXTERIOR =
            SynchedEntityData.defineId(ElevatorCabinEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> POWER =
            SynchedEntityData.defineId(ElevatorCabinEntity.class, EntityDataSerializers.BOOLEAN);
    private static final List<EntityDataAccessor<ItemStack>> ITEMS =
            IntStream.range(0, 8)
                    .mapToObj(
                            index ->
                                    SynchedEntityData.defineId(
                                            ElevatorCabinEntity.class,
                                            EntityDataSerializers.ITEM_STACK))
                    .toList();
    private final NonNullList<ItemStack> inventory = NonNullList.withSize(8, ItemStack.EMPTY);
    public final ElevatorController controller = new ElevatorController(ElevatorController.Chip.S6);
    private final HashMap<Integer, String> displays = new HashMap<>();
    private final HashMap<Long, Integer> presses = new HashMap<>();
    private final HashMap<UUID, Vec3> passengerOffsets = new HashMap<>();
    private volatile ElevatorView view = ElevatorView.EMPTY;
    private List<ElevatorButton> clientButtons = List.of();
    private Set<Integer> clientRequested = Set.of();
    private volatile long configurationRevision;
    public long collisionKey = Long.MIN_VALUE;
    public List<AABB> collisionParts = List.of();
    public @Nullable SoundHandle radioLoop;
    private final InterpolationHandler interpolation = new InterpolationHandler(this);
    private ContractLink<ElevatorPulleyBlockEntity> link =
            new ContractLink<>(ElevatorLinks::pulley);
    private ElevatorController.@Nullable Chip installedChip;
    private @Nullable BlockPos light;
    private boolean itemsDirty = true, stateDirty = true, initialized;

    public ElevatorCabinEntity(EntityType<? extends ElevatorCabinEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(PULLEY, Optional.empty());
        builder.define(INNER, 0F);
        builder.define(OUTER, 0F);
        builder.define(FLOOR, 1);
        builder.define(ARROW, 1);
        builder.define(MUSIC, -1);
        builder.define(POWER, false);
        builder.define(DISPLAY, "1");
        builder.define(EXTERIOR, 0);
        for (var item : ITEMS) builder.define(item, ItemStack.EMPTY);
    }

    @Override
    public void onSyncedDataUpdated(List<SynchedEntityData.DataValue<?>> values) {
        super.onSyncedDataUpdated(values);
        if (level().isClientSide()) refreshView();
    }

    @Override
    protected AABB makeBoundingBox(Vec3 position) {
        return new AABB(
                position.x - 1.5,
                position.y - .25,
                position.z - 1.5,
                position.x + 1.5,
                position.y + 2.5,
                position.z + 1.5);
    }

    public AABB bodyBounds() {
        return new AABB(
                getX() - 1.5,
                getY() - 3 / 16D,
                getZ() - 1.5,
                getX() + 1.5,
                getY() + 2.5,
                getZ() + 1.5);
    }

    @Override
    public void move(MoverType type, Vec3 motion) {
        setBoundingBox(
                new AABB(
                        getX() - 15 / 16D,
                        getY() - 3 / 16D,
                        getZ() - 15 / 16D,
                        getX() + 15 / 16D,
                        getY(),
                        getZ() + 15 / 16D));
        try {
            super.move(type, motion);
        } finally {
            setBoundingBox(makeBoundingBox());
        }
    }

    @Override
    public InterpolationHandler getInterpolation() {
        return interpolation;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean canBeCollidedWith(@Nullable Entity other) {
        return false;
    }

    @Override
    public boolean canCollideWith(Entity other) {
        return !(other instanceof ElevatorCabinEntity || other instanceof ElevatorWeightEntity)
                && super.canCollideWith(other);
    }

    @Override
    public boolean hurtServer(ServerLevel server, DamageSource source, float amount) {
        return false;
    }

    public @Nullable BlockPos pulleyPosition() {
        return entityData.get(PULLEY).orElse(null);
    }

    public float innerDoor() {
        return entityData.get(INNER);
    }

    public float outerDoor() {
        return entityData.get(OUTER);
    }

    public int arrow() {
        return entityData.get(ARROW);
    }

    public int music() {
        return entityData.get(MUSIC);
    }

    public boolean hasPower() {
        return entityData.get(POWER);
    }

    public String displayFloor() {
        return entityData.get(DISPLAY);
    }

    public ElevatorView view() {
        return view;
    }

    public long configurationRevision() {
        return configurationRevision;
    }

    public List<ElevatorButton> buttons() {
        return level().isClientSide() ? view.buttons() : controller.buttons;
    }

    public @Nullable ElevatorStyle style(int index) {
        return level().isClientSide() ? view.style(index) : inventoryStyle(index);
    }

    private @Nullable ElevatorStyle inventoryStyle(int index) {
        var item = getItem(index + 1).getItem();
        return item instanceof ElevatorStyleItem style ? style.style() : null;
    }

    public boolean hasExteriorDoor(int side) {
        return (entityData.get(EXTERIOR) & (1 << side)) != 0;
    }

    private static long key(ElevatorButton button) {
        return (long) button.kind().ordinal() << 32
                | (button.kind() == ElevatorButton.Kind.FLOOR
                        ? Integer.toUnsignedLong(button.floor())
                        : 0);
    }

    public boolean buttonEnabled(ElevatorButton button) {
        return level().isClientSide()
                ? view.buttonEnabled(button)
                : button.kind() == ElevatorButton.Kind.FLOOR
                        && controller.requests.contains(button.floor());
    }

    public int pressedTicks(ElevatorButton button) {
        return level().isClientSide()
                ? view.pressedTicks(button)
                : presses.getOrDefault(key(button), -1);
    }

    public void feedback(ElevatorButton.Kind kind, int floor) {
        presses.put(
                (long) kind.ordinal() << 32
                        | (kind == ElevatorButton.Kind.FLOOR ? Integer.toUnsignedLong(floor) : 0),
                0);
        if (level().isClientSide()) refreshView();
    }

    private void refreshView() {
        view =
                new ElevatorView(
                        entityData.get(INNER),
                        entityData.get(OUTER),
                        entityData.get(ARROW),
                        entityData.get(DISPLAY),
                        entityData.get(MUSIC),
                        entityData.get(POWER),
                        pulleyPosition(),
                        entityData.get(EXTERIOR),
                        inventoryStyle(0),
                        inventoryStyle(1),
                        inventoryStyle(2),
                        inventoryStyle(3),
                        inventoryStyle(4),
                        inventoryStyle(5),
                        clientButtons,
                        clientRequested,
                        presses);
    }

    private void refreshExterior() {
        int mask = 0;
        for (int side = 0; side < 4; side++)
            if (ElevatorLinks.exterior(level(), position(), getYRot(), side) != null)
                mask |= 1 << side;
        entityData.set(EXTERIOR, mask);
    }

    public boolean attach(ElevatorPulleyBlockEntity pulley) {
        if (!pulley.bind(this)) return false;
        if (!pulley.getBlockPos().equals(pulleyPosition())) {
            entityData.set(PULLEY, Optional.of(pulley.getBlockPos()));
            link.refresh(level(), pulley.getBlockPos());
        }
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        presses.replaceAll((button, age) -> age + 1);
        presses.entrySet().removeIf(entry -> entry.getValue() > 4);
        if (level().isClientSide()) {
            Vec3 before = position();
            interpolation.interpolate();
            refreshView();
            ElevatorCollision.carryLocal(this, before, position().subtract(before));
            CLIENT_TICK.accept(this);
            return;
        }
        if (!initialized) {
            var floor = floorAt(getY() + .5);
            if (floor.isPresent()) controller.floor = controller.parkFloor = floor.getAsInt();
            initialized = true;
        }
        if (itemsDirty) updateItems();
        controller.passiveTick();
        refreshExterior();
        var position = pulleyPosition();
        if (position != null && ChunkUtil.chunkIfLoaded(level(), position) == null) {
            setDeltaMovement(Vec3.ZERO);
            publish(false);
            updateLight(false);
            return;
        }
        var pulley = position == null ? null : link.get(level(), position);
        if (pulley == null) {
            var found = ElevatorLinks.above(level(), blockPosition());
            if (found != null && attach(found)) pulley = found;
        }
        boolean powered = pulley != null && pulley.hasPower();
        Vec3 motion = getDeltaMovement();
        OptionalDouble buffer = bufferHeight();
        if (buffer.isPresent())
            motion =
                    motion.with(
                            Direction.Axis.Y,
                            ElevatorMotion.bufferedVelocity(
                                    motion.y, getY(), buffer.getAsDouble()));
        if (pulley == null) {
            entityData.set(PULLEY, Optional.empty());
            if (buffer.isEmpty()) motion = motion.add(0, -ElevatorMotion.GRAVITY, 0);
        } else {
            if (!attach(pulley)) {
                setDeltaMovement(Vec3.ZERO);
                publish(false);
                updateLight(false);
                return;
            }
            boolean guided = false;
            for (var direction : Direction.Plane.HORIZONTAL) {
                var state =
                        ChunkUtil.blockStateIfLoaded(
                                level(),
                                BlockPos.containing(getX(), getY() + .5, getZ())
                                        .relative(direction));
                if (state != null && state.getBlock() instanceof ElevatorShaftBlock) {
                    guided = true;
                    break;
                }
            }
            double divisor = guided ? 1 : 20;
            motion =
                    new Vec3(
                            (pulley.getBlockPos().getX() + .5 - getX()) / divisor,
                            0,
                            (pulley.getBlockPos().getZ() + .5 - getZ()) / divisor);
            if (powered && pulley.counterweight() != null && installedChip != null) {
                controller.tick(getY(), this);
                motion = motion.with(Direction.Axis.Y, controller.verticalMotion);
            } else entityData.set(MUSIC, -1);
        }
        if (!ElevatorLinks.loaded(level(), bodyBounds().expandTowards(motion))) {
            setDeltaMovement(Vec3.ZERO);
            publish(false);
            updateLight(false);
            return;
        }
        var weight = pulley == null ? null : pulley.counterweight();
        Vec3 allowed = ElevatorCollision.sweep(this, motion);
        if (weight != null) {
            Vec3 other = new Vec3(0, -allowed.y, 0);
            if (!ElevatorLinks.loaded(level(), weight.getBoundingBox().expandTowards(other)))
                allowed = allowed.with(Direction.Axis.Y, 0);
            else {
                double clipped =
                        Entity.collideBoundingBox(
                                        weight,
                                        other,
                                        weight.getBoundingBox(),
                                        level(),
                                        level().getEntityCollisions(
                                                        weight,
                                                        weight.getBoundingBox()
                                                                .expandTowards(other)))
                                .y;
                allowed =
                        allowed.with(
                                Direction.Axis.Y,
                                Math.copySign(
                                        Math.min(Math.abs(allowed.y), Math.abs(clipped)),
                                        allowed.y));
            }
        }
        Vec3 before = position();
        setDeltaMovement(allowed);
        move(MoverType.SELF, allowed);
        Vec3 actual = position().subtract(before);
        if (weight != null) {
            weight.setDeltaMovement(0, -actual.y, 0);
            weight.move(MoverType.SELF, new Vec3(0, -actual.y, 0));
        }
        ElevatorCollision.carry(this, before, actual);
        refreshExterior();
        if ((horizontalCollision || verticalCollision || !allowed.equals(motion))
                && motion.length() > ElevatorMotion.CRASH_SPEED
                && buffer.isEmpty()) {
            crash();
            return;
        }
        for (var direction : Direction.Plane.HORIZONTAL) {
            var at = BlockPos.containing(getX(), getY() + .5, getZ()).relative(direction);
            var floor = ElevatorLinks.floor(level(), at);
            if (floor != null && floor.getBlockPos().equals(at))
                floor.followCabin(this, controller.outerDoor);
        }
        publish(powered);
        updateLight(powered);
    }

    private OptionalDouble bufferHeight() {
        for (int x = -1; x <= 1; x++)
            for (int z = -1; z <= 1; z++)
                for (int offset = 0; offset >= -4; offset--) {
                    var pos = BlockPos.containing(getX() + x, getY() - .5 + offset, getZ() + z);
                    var state = ChunkUtil.blockStateIfLoaded(level(), pos);
                    if (state == null) continue;
                    var core = MultiblockSurface.coreOfAny(level(), pos, state);
                    if (core != null
                            && ChunkUtil.blockEntityIfLoaded(level(), core)
                                    instanceof ElevatorBufferBlockEntity)
                        return OptionalDouble.of(core.getY() + 3);
                }
        return OptionalDouble.empty();
    }

    private void updateItems() {
        for (int index = 0; index < 8; index++)
            entityData.set(ITEMS.get(index), inventory.get(index).copy());
        var next = getItem(0).getItem() instanceof ElevatorChipItem chip ? chip.chip() : null;
        if (next != installedChip) {
            installedChip = next;
            if (next != null) {
                controller.chip = next;
                controller.bellTimer =
                        controller.doorOpenTimer =
                                controller.pingpongTimer =
                                        controller.cooldown =
                                                controller.closeTimer = controller.moveCooldown = 0;
                controller.closing = controller.dinged = false;
                controller.shouldOpen =
                        controller.doorOpen && next == ElevatorController.Chip.SKYLIFT;
                controller.innerLevel =
                        next == ElevatorController.Chip.S6
                                ? ElevatorMotion.s6Level(controller.innerDoor)
                                : ElevatorMotion.symmetricLevel(controller.innerDoor);
                controller.outerLevel =
                        next == ElevatorController.Chip.S6
                                ? ElevatorMotion.s6Level(controller.outerDoor)
                                : ElevatorMotion.symmetricLevel(controller.outerDoor);
            }
        }
        itemsDirty = false;
        stateDirty = true;
    }

    private void publish(boolean powered) {
        entityData.set(INNER, controller.innerDoor);
        entityData.set(OUTER, controller.outerDoor);
        entityData.set(FLOOR, controller.floor);
        entityData.set(ARROW, controller.arrow);
        entityData.set(POWER, powered);
        var position = pulleyPosition();
        var pulley = position == null ? null : link.get(level(), position);
        entityData.set(
                DISPLAY,
                pulley != null && pulley.counterweight() == null
                        ? "Er"
                        : displays.getOrDefault(
                                controller.floor, Integer.toString(controller.floor)));
        if (stateDirty) {
            ElevatorStatePayload.send(this);
            stateDirty = false;
        }
    }

    public void synchronize() {
        if (level().isClientSide()) {
            refreshView();
            return;
        }
        if (itemsDirty) updateItems();
        refreshExterior();
        var position = pulleyPosition();
        var pulley = position == null ? null : link.get(level(), position);
        publish(pulley != null && pulley.hasPower());
    }

    private void updateLight(boolean powered) {
        BlockPos next = powered ? BlockPos.containing(getX(), getY() + 1.5, getZ()) : null;
        if (Objects.equals(next, light)) return;
        if (light != null) ElevatorLightBlock.retire((ServerLevel) level(), light, this);
        light = next;
        if (next != null) {
            var state = ChunkUtil.blockStateIfLoaded(level(), next);
            if (state != null && (state.isAir() || state.is(CursedBlocks.ELEVATOR_LIGHT.get())))
                level().setBlock(
                                next,
                                CursedBlocks.ELEVATOR_LIGHT.get().defaultBlockState(),
                                Block.UPDATE_ALL);
        }
    }

    @Override
    public OptionalInt floorAt(double y) {
        return ElevatorLinks.floorAt(level(), BlockPos.containing(getX(), y, getZ()));
    }

    @Override
    public OptionalDouble destinationHeight(int floor) {
        var owner = pulleyPosition();
        return owner == null
                ? OptionalDouble.empty()
                : ElevatorPulleyIndex.destination(
                        (ServerLevel) level(), blockPosition(), owner, floor);
    }

    @Override
    public void sound(ElevatorController.Cue cue, float volume, float pitch) {
        SoundEvent event =
                switch (cue) {
                    case S6_BEEP -> CursedSounds.S6_BEEP.get();
                    case S6_BELL -> CursedSounds.S6_BELL.get();
                    case ELECTRONIC_PING -> CursedSounds.ELECTRONIC_PING.get();
                    case SKYLIFT_ARRIVE -> CursedSounds.SKYLIFT_ARRIVE.get();
                };
        level().playSound(null, getX(), getY(), getZ(), event, SoundSource.BLOCKS, volume, pitch);
    }

    @Override
    public void music(int direction) {
        var radio = getItem(7);
        var data =
                radio.getItem() instanceof ElevatorRadioItem
                        ? radio.getOrDefault(
                                CursedDataComponents.RADIO.get(), ElevatorRadioData.SILENT)
                        : ElevatorRadioData.SILENT;
        entityData.set(MUSIC, data.forDirection(direction));
    }

    @Override
    public void requestsChanged() {
        stateDirty = true;
    }

    public boolean press(int index, @Nullable Player player) {
        if (index < 0
                || index >= buttons().size()
                || player != null && (player.isSpectator() || !near(player))) return false;
        var button = buttons().get(index);
        feedback(button.kind(), button.floor());
        ElevatorButtonFeedbackPayload.send(this, button);
        if (installedChip != null) controller.press(button.kind(), button.floor(), getY(), this);
        stateDirty = true;
        synchronize();
        return true;
    }

    public void call(int floor) {
        feedback(ElevatorButton.Kind.FLOOR, floor);
        ElevatorButtonFeedbackPayload.send(
                this,
                new ElevatorButton(
                        ElevatorButton.Kind.FLOOR, floor, Integer.toString(floor), 0, 3));
        if (installedChip != null) controller.press(ElevatorButton.Kind.FLOOR, floor, getY(), this);
        stateDirty = true;
        synchronize();
    }

    public boolean near(Player player) {
        return !isRemoved()
                && player.level() == level()
                && player.isWithinEntityInteractionRange(bodyBounds(), 0);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 hit) {
        var tool = ToolType.getType(player.getItemInHand(hand));
        if (tool == ToolType.SCREWDRIVER) {
            if (player instanceof ServerPlayer server && near(player)) server.openMenu(this);
            return InteractionResult.SUCCESS;
        }
        if (tool == ToolType.HAND_DRILL) {
            if (level() instanceof ServerLevel server && near(player)) {
                var item = new ItemStack(CursedItems.EV_SPAWN.get());
                item.set(CursedDataComponents.CABIN.get(), configuration());
                clearContent();
                spawnAtLocation(server, item);
                discard();
            }
            return InteractionResult.SUCCESS;
        }
        int button = ElevatorCollision.buttonAt(this, player);
        if (button >= 0) {
            if (!level().isClientSide()) press(button, player);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private void crash() {
        var server = (ServerLevel) level();
        var drops = new ArrayList<ItemStack>();
        for (int index = 0; index < 8; index++) {
            var stack = removeItemNoUpdate(index);
            if (!stack.isEmpty()) drops.add(stack);
        }
        discard();
        server.explode(null, getX(), getY(), getZ(), 3, true, Level.ExplosionInteraction.BLOCK);
        for (var stack : drops) {
            var dropped = spawnAtLocation(server, stack);
            if (dropped != null)
                dropped.setDeltaMovement(
                        server.getRandom().nextGaussian() * .5,
                        server.getRandom().nextGaussian() * .5,
                        server.getRandom().nextGaussian() * .5);
        }
    }

    @Override
    public void onClientRemoval() {
        super.onClientRemoval();
        CLIENT_REMOVED.accept(this);
    }

    @Override
    public void onRemoval(RemovalReason reason) {
        super.onRemoval(reason);
        link.release();
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        if (level().isClientSide()) return;
        if (light != null) ElevatorLightBlock.retire((ServerLevel) level(), light, this);
        if (reason.shouldDestroy()) {
            var pos = pulleyPosition();
            if (pos != null) {
                var pulley = ElevatorLinks.pulley(level(), pos);
                if (pulley != null) pulley.releaseCabin(getUUID());
            }
        }
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return true;
    }

    @Override
    protected void addPassenger(Entity passenger) {
        Vec3 offset =
                passenger.position().subtract(position()).yRot((float) Math.toRadians(getYRot()));
        super.addPassenger(passenger);
        passengerOffsets.put(passenger.getUUID(), offset);
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        passengerOffsets.remove(passenger.getUUID());
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction movement) {
        var offset =
                passengerOffsets.get(passenger.getUUID()).yRot((float) Math.toRadians(-getYRot()));
        movement.accept(passenger, getX() + offset.x, getY() + offset.y, getZ() + offset.z);
    }

    public ElevatorCabinData configuration() {
        return new ElevatorCabinData(
                ItemContainerContents.fromItems(inventory),
                buttons(),
                displays.entrySet().stream()
                        .map(
                                entry ->
                                        new ElevatorCabinData.FloorDisplay(
                                                entry.getKey(), entry.getValue()))
                        .toList());
    }

    public List<ElevatorCabinData.FloorDisplay> displayEntries() {
        return displays.entrySet().stream()
                .map(entry -> new ElevatorCabinData.FloorDisplay(entry.getKey(), entry.getValue()))
                .toList();
    }

    public String display(int floor) {
        return displays.getOrDefault(floor, Integer.toString(floor));
    }

    public void buttonsChanged() {
        configurationRevision++;
        stateDirty = true;
        synchronize();
    }

    public void configuration(ElevatorCabinData configuration) {
        configuration.inventory().copyInto(inventory);
        for (int index = 0; index < 8; index++)
            if (!inventory.get(index).isEmpty() && !canPlaceItem(index, inventory.get(index)))
                throw new IllegalArgumentException("Invalid configured elevator slot " + index);
        controller.buttons.clear();
        controller.buttons.addAll(configuration.buttons());
        displays.clear();
        for (var entry : configuration.displays()) displays.put(entry.floor(), entry.value());
        setChanged();
    }

    public void applyState(
            List<ElevatorButton> buttons,
            List<ElevatorCabinData.FloorDisplay> displays,
            List<Integer> requested) {
        clientButtons = List.copyOf(buttons);
        clientRequested = Set.copyOf(requested);
        this.displays.clear();
        for (var entry : displays) this.displays.put(entry.floor(), entry.value());
        refreshView();
    }

    public void applyState(
            long revision,
            List<ElevatorButton> buttons,
            List<ElevatorCabinData.FloorDisplay> displays,
            List<Integer> requested) {
        configurationRevision = revision;
        applyState(buttons, displays, requested);
    }

    public void display(int floor, String label) {
        if (label.isEmpty() || label.equals(Integer.toString(floor))) displays.remove(floor);
        else displays.put(floor, label);
        buttonsChanged();
    }

    @Override
    public int getContainerSize() {
        return 8;
    }

    @Override
    public boolean isEmpty() {
        for (var stack : inventory) if (!stack.isEmpty()) return false;
        return true;
    }

    @Override
    public ItemStack getItem(int index) {
        return level().isClientSide() ? entityData.get(ITEMS.get(index)) : inventory.get(index);
    }

    @Override
    public ItemStack removeItem(int index, int count) {
        var result = ContainerHelper.removeItem(inventory, index, count);
        if (!result.isEmpty()) setChanged();
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int index) {
        return ContainerHelper.takeItem(inventory, index);
    }

    @Override
    public void setItem(int index, ItemStack stack) {
        inventory.set(index, stack);
        setChanged();
        if (level().isClientSide()) {
            entityData.set(ITEMS.get(index), stack.copy());
            refreshView();
        } else synchronize();
    }

    @Override
    public boolean canPlaceItem(int index, ItemStack stack) {
        if (!Platform.canFitInsideContainerItems(stack)) return false;
        if (index == 0) return stack.getItem() instanceof ElevatorChipItem;
        if (index == 7) return stack.getItem() instanceof ElevatorRadioItem;
        if (stack.getItem() instanceof ElevatorStyleItem style)
            return style.style().surface()
                    == (index == 1
                            ? ElevatorStyle.Surface.FLOOR
                            : index == 2
                                    ? ElevatorStyle.Surface.CEILING
                                    : ElevatorStyle.Surface.WALL);
        return false;
    }

    @Override
    public void setChanged() {
        itemsDirty = true;
        stateDirty = true;
    }

    @Override
    public boolean stillValid(Player player) {
        return near(player);
    }

    @Override
    public void clearContent() {
        inventory.clear();
        setChanged();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("item.leafia.ev_spawn");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new ElevatorCabinMenu(id, inventory, this);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.store("configuration", ElevatorCabinData.CODEC, configuration());
        output.putLong("configuration_revision", configurationRevision);
        ElevatorControllerStorage.save(output.child("controller"), controller);
        entityData.get(PULLEY).ifPresent(pos -> output.store("pulley", BlockPos.CODEC, pos));
        link.save(output, "pulley_connected");
        var offsets = output.childrenList("rider_offsets");
        for (var entry : passengerOffsets.entrySet()) {
            var rider = offsets.addChild();
            rider.store("id", UUIDUtil.CODEC, entry.getKey());
            rider.store("offset", Vec3.CODEC, entry.getValue());
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        configuration(
                input.read("configuration", ElevatorCabinData.CODEC)
                        .orElse(ElevatorCabinData.EMPTY));
        ElevatorControllerStorage.load(input.childOrEmpty("controller"), controller);
        initialized = true;
        configurationRevision = input.getLongOr("configuration_revision", 0);
        installedChip = getItem(0).getItem() instanceof ElevatorChipItem chip ? chip.chip() : null;
        entityData.set(PULLEY, input.read("pulley", BlockPos.CODEC));
        link.release();
        link = new ContractLink<>(ElevatorLinks::pulley);
        link.load(input, "pulley_connected");
        passengerOffsets.clear();
        for (var rider : input.childrenListOrEmpty("rider_offsets"))
            passengerOffsets.put(
                    rider.read("id", UUIDUtil.CODEC).orElseThrow(),
                    rider.read("offset", Vec3.CODEC).orElseThrow());
        for (int index = 0; index < 8; index++)
            entityData.set(ITEMS.get(index), inventory.get(index).copy());
        entityData.set(INNER, controller.innerDoor);
        entityData.set(OUTER, controller.outerDoor);
        entityData.set(FLOOR, controller.floor);
        entityData.set(ARROW, controller.arrow);
        entityData.set(
                DISPLAY,
                displays.getOrDefault(controller.floor, Integer.toString(controller.floor)));
    }
}
