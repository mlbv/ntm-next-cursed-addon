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

package com.leafia.blockentity.machine.apr;

import com.hbm.api.fluidmk2.FluidFlushOutputs;
import com.hbm.api.fluidmk2.FluidTankHandler;
import com.hbm.api.fluidmk2.FlushFaces;
import com.hbm.api.fluidmk2.FlushLanes;
import com.hbm.blockentity.BlockEntityTicks;
import com.hbm.blockentity.GraphResident;
import com.hbm.capability.ContractLink;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.platform.Caps;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.capability.OwnedFluidHost;
import com.leafia.capability.OwnedFluidPort;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public final class APRFluidIOBlockEntity extends BlockEntity
        implements BlockEntityTicks, FluidTankHandler, GraphResident, OwnedFluidHost {
    private final ContractLink<APRCoreBlockEntity> owner =
            new ContractLink<>(
                    (level, pos) ->
                            ChunkUtil.blockEntityIfLoaded(level, pos)
                                            instanceof APRCoreBlockEntity core
                                    ? core
                                    : null);
    private final FluidFlushOutputs flush = new FluidFlushOutputs();
    private @Nullable BlockPos target;
    private @Nullable APRCoreBlockEntity cached;
    private @Nullable FluidTankNTM[] cachedLayout;
    private int chamber, boundRadius;
    private final FluidTankNTM[] receiving = new FluidTankNTM[2], sending = new FluidTankNTM[1];

    public APRFluidIOBlockEntity(BlockPos position, BlockState state) {
        this(CursedBlockEntities.APR_PORT.get(), position, state);
    }

    public APRFluidIOBlockEntity(BlockEntityType<?> type, BlockPos position, BlockState state) {
        super(type, position, state);
    }

    boolean bind(BlockPos position, int radius) {
        boolean changed = !position.equals(target) || boundRadius != radius;
        if (changed) {
            target = position.immutable();
            boundRadius = radius;
            cached = null;
            cachedLayout = null;
            flush.invalidate();
            ChunkUtil.markUnsaved(this);
        }
        owner.refresh(level, target);
        if (changed) Caps.invalidateCaps(level, worldPosition);
        return changed;
    }

    void publishLayout(APRCoreBlockEntity core) {
        if (!core.getBlockPos().equals(target)) return;
        if (owner.refresh(level, target)) ChunkUtil.markUnsaved(this);
        resolve();
        flush.invalidate();
    }

    private @Nullable APRCoreBlockEntity resolve() {
        if (target == null) return null;
        var core = owner.get(level, target);
        if (core == null) return null;
        byte role =
                core.requirements.get(
                        BlockPos.asLong(
                                worldPosition.getX() - target.getX(),
                                worldPosition.getY() - target.getY(),
                                worldPosition.getZ() - target.getZ()));
        if (role != APRRequirements.SUPPORT) return null;
        if (cached != core || cachedLayout != core.layoutIdentity()) {
            int index = core.chamberIndex(boundRadius);
            if (index < 0) return null;
            chamber = index;
            cached = core;
            cachedLayout = core.layoutIdentity();
            receiving[0] = core.chamberInput(chamber);
            receiving[1] = core.coolant;
            sending[0] = core.chamberOutput(chamber);
            flush.invalidate();
        }
        return core;
    }

    @Override
    public void forEachTank(Consumer<FluidTankNTM> visitor) {}

    @Override
    public int tankCount() {
        return 0;
    }

    @Override
    public FluidTankNTM tank(int index) {
        return NO_TANKS[index];
    }

    @Override
    public FluidTankNTM[] getReceivingTanks() {
        return resolve() == null ? NO_TANKS : receiving;
    }

    @Override
    public FluidTankNTM[] getSendingTanks() {
        return resolve() == null ? NO_TANKS : sending;
    }

    @Override
    public OwnedFluidPort ownedFluidAccess(BlockPos cell, @Nullable Direction side) {
        var core = resolve();
        return core == null ? OwnedFluidPort.none() : core.chamberView(chamber);
    }

    @Override
    public long transferFluid(
            Fluid fluid, DataComponentPatch components, int pressure, long amount) {
        var core = resolve();
        if (core == null) return amount;
        long refused = FluidTankHandler.super.transferFluid(fluid, components, pressure, amount);
        if (refused != amount) core.tanksChanged();
        return refused;
    }

    @Override
    public void useUpFluid(Fluid fluid, DataComponentPatch components, int pressure, long amount) {
        var core = resolve();
        if (core == null) return;
        long before = getFluidAvailable(fluid, components, pressure);
        FluidTankHandler.super.useUpFluid(fluid, components, pressure, amount);
        if (before != getFluidAvailable(fluid, components, pressure)) core.tanksChanged();
    }

    @Override
    public void declareFlush(FlushLanes lanes) {
        var core = resolve();
        if (core != null) lanes.add(core.chamberView(chamber), sending[0], FlushFaces.sixFaces());
    }

    @Override
    public void tickServer() {
        if (resolve() != null) flush.provide((ServerLevel) level, this);
    }

    @Override
    public void onGraphLoad(ServerLevel server) {
        if (target != null) owner.refresh(server, target);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        owner.release();
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        if (target != null) {
            out.putLong("core", target.asLong());
            out.putInt("radius", boundRadius);
        }
        owner.save(out, "connected");
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        target = in.getLong("core").map(BlockPos::of).orElse(null);
        boundRadius = in.getIntOr("radius", 0);
        if (target != null
                && (boundRadius < APRPhysics.MIN_RADIUS || boundRadius > APRPhysics.MAX_RADIUS))
            throw new IllegalArgumentException("Invalid saved APR port radius " + boundRadius);
        owner.load(in, "connected");
    }
}
