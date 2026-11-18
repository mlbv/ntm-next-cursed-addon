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

package com.leafia.blockentity.machine.elevator;

import com.hbm.api.energymk2.EnergyHandler;
import com.hbm.blockentity.GraphResident;
import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.packet.SyncUnitSchema;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.entity.logic.ElevatorCabinEntity;
import com.leafia.entity.logic.ElevatorWeightEntity;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.OptionalDouble;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

public final class ElevatorPulleyBlockEntity extends MachineBlockEntity
        implements EnergyHandler, GraphResident, SyncUnitSchema {
    public static final long CONSUMPTION = 10;
    private long power;
    private @Nullable UUID cabinId, weightId;
    private @Nullable BlockPos cabinLast, weightLast;
    private @Nullable ElevatorCabinEntity cabin;
    private @Nullable ElevatorWeightEntity weight;
    private OptionalDouble cabinDistance = OptionalDouble.empty(),
            weightDistance = OptionalDouble.empty();

    public ElevatorPulleyBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.ELEVATOR_PULLEY.get(), position, state, 0);
    }

    @Override
    public long getPower() {
        return power;
    }

    @Override
    public long getMaxPower() {
        return CONSUMPTION * 5;
    }

    @Override
    public void setPower(long value) {
        long next = Math.clamp(value, 0, getMaxPower());
        if (power != next) {
            power = next;
            markChanged();
            syncUnitsChanged(-1, 1L);
        }
    }

    public boolean hasPower() {
        return power >= CONSUMPTION;
    }

    public OptionalDouble cabinDistance() {
        return cabinDistance;
    }

    public OptionalDouble weightDistance() {
        return weightDistance;
    }

    @Override
    public void onGraphLoad(ServerLevel server) {
        ElevatorPulleyIndex.add(server, worldPosition);
    }

    @Override
    public void onGraphDetach(ServerLevel server) {
        ElevatorPulleyIndex.remove(server, worldPosition);
    }

    public @Nullable ElevatorCabinEntity cabin() {
        if (cabin != null && (cabin.isRemoved() || !cabin.getUUID().equals(cabinId))) cabin = null;
        if (cabin == null
                && cabinId != null
                && level instanceof ServerLevel server
                && server.getEntity(cabinId) instanceof ElevatorCabinEntity found) cabin = found;
        if (cabin == null && level.isClientSide())
            for (var found : level.getEntitiesOfClass(ElevatorCabinEntity.class, column()))
                if (worldPosition.equals(found.pulleyPosition())) {
                    cabin = found;
                    cabinId = found.getUUID();
                    break;
                }
        return cabin;
    }

    public @Nullable ElevatorWeightEntity counterweight() {
        if (weight != null && (weight.isRemoved() || !weight.getUUID().equals(weightId)))
            weight = null;
        if (weight == null
                && weightId != null
                && level instanceof ServerLevel server
                && server.getEntity(weightId) instanceof ElevatorWeightEntity found) weight = found;
        return weight;
    }

    private AABB column() {
        return new AABB(
                worldPosition.getX() - 2,
                level.getMinY(),
                worldPosition.getZ() - 2,
                worldPosition.getX() + 3,
                level.getMaxY() + 1,
                worldPosition.getZ() + 3);
    }

    public boolean bind(ElevatorCabinEntity entity) {
        if (cabinId != null && !cabinId.equals(entity.getUUID())) {
            retireMissing();
            if (cabinId != null) return false;
        }
        boolean changed = cabinId == null || cabinDistance.isEmpty();
        cabinId = entity.getUUID();
        cabin = entity;
        cabinLast = entity.blockPosition();
        if (cabinDistance.isEmpty())
            cabinDistance = OptionalDouble.of(worldPosition.getY() - entity.getY());
        if (changed) markChanged();
        return true;
    }

    public boolean bind(ElevatorWeightEntity entity) {
        if (weightId != null && !weightId.equals(entity.getUUID())) {
            retireMissing();
            if (weightId != null) return false;
        }
        boolean changed = weightId == null || weightDistance.isEmpty();
        weightId = entity.getUUID();
        weight = entity;
        weightLast = entity.blockPosition();
        if (weightDistance.isEmpty())
            weightDistance = OptionalDouble.of(worldPosition.getY() - entity.getY());
        if (changed) markChanged();
        return true;
    }

    public void releaseCabin(UUID id) {
        if (id.equals(cabinId)) {
            cabinId = null;
            cabin = null;
            cabinLast = null;
            cabinDistance = OptionalDouble.empty();
            markChanged();
        }
    }

    public void releaseWeight(UUID id) {
        if (id.equals(weightId)) {
            weightId = null;
            weight = null;
            weightLast = null;
            weightDistance = OptionalDouble.empty();
            markChanged();
        }
    }

    private void retireMissing() {
        if (!(level instanceof ServerLevel server)) return;
        if (cabinId != null
                && cabinLast != null
                && server.areEntitiesLoaded(ChunkPos.pack(cabinLast))
                && server.getEntity(cabinId) == null) releaseCabin(cabinId);
        if (weightId != null
                && weightLast != null
                && server.areEntitiesLoaded(ChunkPos.pack(weightLast))
                && server.getEntity(weightId) == null) releaseWeight(weightId);
    }

    public void tickServer() {
        networkPackNTTracking();
        retireMissing();
        var cabin = cabin();
        var weight = counterweight();
        if (cabin != null && !cabinLast.equals(cabin.blockPosition())) {
            cabinLast = cabin.blockPosition();
            markChanged();
        }
        if (weight != null && !weightLast.equals(weight.blockPosition())) {
            weightLast = weight.blockPosition();
            markChanged();
        }
        if (power >= CONSUMPTION) setPower(power - CONSUMPTION);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("power", power);
        if (cabinId != null) output.store("cabin", UUIDUtil.CODEC, cabinId);
        if (weightId != null) output.store("weight", UUIDUtil.CODEC, weightId);
        if (cabinLast != null) output.store("cabin_last", BlockPos.CODEC, cabinLast);
        if (weightLast != null) output.store("weight_last", BlockPos.CODEC, weightLast);
        cabinDistance.ifPresent(value -> output.putDouble("cabin_distance", value));
        weightDistance.ifPresent(value -> output.putDouble("weight_distance", value));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        power = Math.clamp(input.getLongOr("power", 0), 0, getMaxPower());
        cabinId = input.read("cabin", UUIDUtil.CODEC).orElse(null);
        weightId = input.read("weight", UUIDUtil.CODEC).orElse(null);
        cabinLast = input.read("cabin_last", BlockPos.CODEC).orElse(null);
        weightLast = input.read("weight_last", BlockPos.CODEC).orElse(null);
        var first = input.read("cabin_distance", Codec.DOUBLE);
        var second = input.read("weight_distance", Codec.DOUBLE);
        cabinDistance = first.isPresent() ? OptionalDouble.of(first.get()) : OptionalDouble.empty();
        weightDistance =
                second.isPresent() ? OptionalDouble.of(second.get()) : OptionalDouble.empty();
        cabin = null;
        weight = null;
    }

    @Override
    public long syncUnitMask() {
        return 1L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf output) {
        if (unit != 0) throw new IllegalArgumentException("Invalid pulley sync unit " + unit);
        output.writeLong(power);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf input) {
        if (unit != 0) throw new IllegalArgumentException("Invalid pulley sync unit " + unit);
        power = input.readLong();
    }
}
