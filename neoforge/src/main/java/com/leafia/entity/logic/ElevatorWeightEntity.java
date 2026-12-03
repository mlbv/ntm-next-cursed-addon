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

import com.hbm.capability.ContractLink;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.elevator.ElevatorLinks;
import com.leafia.blockentity.machine.elevator.ElevatorMotion;
import com.leafia.blockentity.machine.elevator.ElevatorPulleyBlockEntity;
import com.leafia.blocks.machine.elevator.ElevatorPulleyBlock;
import com.leafia.blocks.machine.elevator.ElevatorShaftBlock;
import com.leafia.items.CursedItems;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class ElevatorWeightEntity extends Entity {
    private static final EntityDataAccessor<Optional<BlockPos>> PULLEY =
            SynchedEntityData.defineId(
                    ElevatorWeightEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    private static final EntityDataAccessor<Direction> FACING =
            SynchedEntityData.defineId(ElevatorWeightEntity.class, EntityDataSerializers.DIRECTION);
    private ContractLink<ElevatorPulleyBlockEntity> link =
            new ContractLink<>(ElevatorLinks::pulley);
    private final InterpolationHandler interpolation = new InterpolationHandler(this);

    public ElevatorWeightEntity(EntityType<? extends ElevatorWeightEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(PULLEY, Optional.empty());
        builder.define(FACING, Direction.NORTH);
    }

    public @Nullable BlockPos pulleyPosition() {
        return entityData.get(PULLEY).orElse(null);
    }

    public Direction pulleyFacing() {
        return entityData.get(FACING);
    }

    @Override
    public InterpolationHandler getInterpolation() {
        return interpolation;
    }

    @Override
    protected AABB makeBoundingBox(Vec3 position) {
        double angle = Math.toRadians(-getYRot()),
                cos = Math.abs(Math.cos(angle)),
                sin = Math.abs(Math.sin(angle));
        double x = cos * .09375 + sin * .75, z = sin * .09375 + cos * .75;
        return new AABB(
                position.x - x,
                position.y,
                position.z - z,
                position.x + x,
                position.y + 3.0625,
                position.z + z);
    }

    @Override
    public boolean hurtServer(ServerLevel server, DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean canCollideWith(Entity other) {
        return !(other instanceof ElevatorCabinEntity || other instanceof ElevatorWeightEntity)
                && super.canCollideWith(other);
    }

    public boolean attach(ElevatorPulleyBlockEntity pulley) {
        if (!pulley.bind(this)) return false;
        if (!pulley.getBlockPos().equals(pulleyPosition())) {
            entityData.set(PULLEY, Optional.of(pulley.getBlockPos()));
            link.refresh(level(), pulley.getBlockPos());
        }
        entityData.set(FACING, pulley.getBlockState().getValue(ElevatorPulleyBlock.FACING));
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            interpolation.interpolate();
            setBoundingBox(makeBoundingBox());
            return;
        }
        var shaft = ChunkUtil.blockStateIfLoaded(level(), blockPosition());
        if (shaft == null) {
            setDeltaMovement(Vec3.ZERO);
            return;
        }
        if (!(shaft.getBlock() instanceof ElevatorShaftBlock)) {
            dropWeight();
            return;
        }
        var position = pulleyPosition();
        if (position != null && ChunkUtil.chunkIfLoaded(level(), position) == null) {
            setDeltaMovement(Vec3.ZERO);
            return;
        }
        var pulley = position == null ? null : link.get(level(), position);
        if (pulley == null) {
            var offset = new Vec3(-1.5, 0, 0).yRot((float) Math.toRadians(-getYRot()));
            var found = ElevatorLinks.above(level(), BlockPos.containing(position().add(offset)));
            if (found != null && attach(found)) pulley = found;
        }
        if (pulley != null) {
            if (!attach(pulley)) {
                setDeltaMovement(Vec3.ZERO);
                return;
            }
            var facing = pulleyFacing();
            var side = facing.getClockWise();
            Vec3 alignment =
                    new Vec3(
                            pulley.getBlockPos().getX() + .5 + side.getStepX() * 1.40625 - getX(),
                            0,
                            pulley.getBlockPos().getZ() + .5 + side.getStepZ() * 1.40625 - getZ());
            move(MoverType.SELF, alignment);
            setYRot(facing.getOpposite().toYRot());
            setBoundingBox(makeBoundingBox());
            setDeltaMovement(Vec3.ZERO);
        } else {
            entityData.set(PULLEY, Optional.empty());
            Vec3 motion = getDeltaMovement().add(0, -ElevatorMotion.GRAVITY, 0);
            if (!ElevatorLinks.loaded(level(), getBoundingBox().expandTowards(motion))) {
                setDeltaMovement(Vec3.ZERO);
                return;
            }
            setDeltaMovement(motion);
            move(MoverType.SELF, motion);
            if (onGround()) dropWeight();
        }
    }

    private void dropWeight() {
        if (isRemoved()) return;
        spawnAtLocation((ServerLevel) level(), new ItemStack(CursedItems.WEIGHT_SPAWN.get()));
        discard();
    }

    @Override
    public void onRemoval(RemovalReason reason) {
        super.onRemoval(reason);
        link.release();
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        if (reason.shouldDestroy() && !level().isClientSide()) {
            var position = pulleyPosition();
            if (position != null) {
                var pulley = ElevatorLinks.pulley(level(), position);
                if (pulley != null) pulley.releaseWeight(getUUID());
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        entityData
                .get(PULLEY)
                .ifPresent(position -> output.store("pulley", BlockPos.CODEC, position));
        output.store("facing", Direction.CODEC, pulleyFacing());
        link.save(output, "pulley_connected");
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        entityData.set(PULLEY, input.read("pulley", BlockPos.CODEC));
        entityData.set(FACING, input.read("facing", Direction.CODEC).orElse(Direction.NORTH));
        link.release();
        link = new ContractLink<>(ElevatorLinks::pulley);
        link.load(input, "pulley_connected");
    }
}
