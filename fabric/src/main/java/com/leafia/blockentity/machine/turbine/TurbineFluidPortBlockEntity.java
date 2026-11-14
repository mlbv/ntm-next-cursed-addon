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

package com.leafia.blockentity.machine.turbine;

import com.hbm.api.fluidmk2.FluidFlushOutputs;
import com.hbm.api.fluidmk2.FluidTankHandler;
import com.hbm.api.fluidmk2.FlushLanes;
import com.hbm.blocks.network.FluidPipeBlock;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.machine.turbine.TurbineFluidPortBlock;
import com.leafia.capability.OwnedFluidHost;
import com.leafia.capability.OwnedFluidPort;
import io.netty.buffer.ByteBuf;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public final class TurbineFluidPortBlockEntity extends TurbineComponentBlockEntity
        implements OwnedFluidHost, FluidTankHandler {
    private static final FluidTankNTM[] EMPTY = new FluidTankNTM[0];
    private @Nullable Fluid identifier;
    private OwnedFluidPort view = OwnedFluidPort.none();
    private FluidTankNTM[] input = EMPTY, output = EMPTY;
    private final FluidFlushOutputs flush = new FluidFlushOutputs();

    public TurbineFluidPortBlockEntity(BlockPos pos, BlockState state) {
        super(CursedBlockEntities.MODULAR_TURBINE_FLUID_PORT.get(), pos, state);
    }

    public @Nullable Fluid identifier() {
        return identifier;
    }

    public boolean identifier(@Nullable Fluid next) {
        if (next != null && TurbineSteam.index(next) < 0) return false;
        if (identifier == next) return false;
        structureChanged();
        identifier = next;
        markChanged();
        syncUnitsChanged(-1, 2L);
        return true;
    }

    public void retireForUnload() {
        if (view.storageOwner() != null) view.retire();
        view = OwnedFluidPort.none();
        input = output = EMPTY;
        flush.invalidate();
    }

    void retireView() {
        retireForUnload();
        publishView();
    }

    void rebuildView() {
        retireView();
        var core = controller();
        if (core == null || stage == null) return;
        int index = core.stages.indexOf(stage);
        if (index < 0) throw new IllegalStateException("Turbine port references a foreign stage");
        TurbineStage captured = stage;
        view =
                OwnedFluidPort.owned(
                        core,
                        core.tanks,
                        new int[] {index * 2},
                        new int[] {index * 2 + 1},
                        core::tanksChanged,
                        () -> {
                            if (stage == captured
                                    && controller() == core
                                    && captured.receiving.add(shaftIndex())) core.tanksChanged();
                        });
        input = new FluidTankNTM[] {stage.input};
        output = new FluidTankNTM[] {stage.output};
        publishView();
    }

    private void publishView() {
        flush.invalidate();
        if (level instanceof ServerLevel server) {
            ((TurbineFluidPortBlock) getBlockState().getBlock())
                    .invalidateCellCaps(
                            server,
                            worldPosition,
                            getBlockState().getValue(TurbineFluidPortBlock.FACING));
            FluidPipeBlock.scheduleConnections(this);
        }
    }

    @Override
    public void tickServer() {
        super.tickServer();
        if (stage != null && controller() != null) flush.provide((ServerLevel) level, this);
    }

    @Override
    public OwnedFluidPort ownedFluidAccess(BlockPos cell, @Nullable Direction side) {
        return view;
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
        return input;
    }

    @Override
    public FluidTankNTM[] getSendingTanks() {
        return output;
    }

    @Override
    public long transferFluid(
            Fluid fluid, DataComponentPatch components, int pressure, long amount) {
        return view.transferFluid(fluid, components, pressure, amount);
    }

    @Override
    public void useUpFluid(Fluid fluid, DataComponentPatch components, int pressure, long amount) {
        view.useUpFluid(fluid, components, pressure, amount);
    }

    @Override
    public void declareFlush(FlushLanes lanes) {
        if (stage == null) return;
        var block = (TurbineFluidPortBlock) getBlockState().getBlock();
        lanes.add(
                view,
                stage.output,
                (server, position, out) ->
                        block.forEachContact(
                                position,
                                direction(),
                                (contact, outward) -> out.contact(contact, outward.getOpposite())));
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        if (identifier != null)
            out.putString("identifier", BuiltInRegistries.FLUID.getKey(identifier).toString());
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        String id = in.getStringOr("identifier", "");
        identifier =
                id.isEmpty()
                        ? null
                        : BuiltInRegistries.FLUID.getOptional(Identifier.parse(id)).orElseThrow();
        if (identifier != null && TurbineSteam.index(identifier) < 0)
            throw new IllegalArgumentException("Invalid saved turbine steam identifier " + id);
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 2L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf out) {
        if (unit == 1)
            out.writeInt(identifier == null ? -1 : BuiltInRegistries.FLUID.getId(identifier));
        else super.writeSyncUnit(unit, out);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf in) {
        if (unit != 1) {
            super.readSyncUnit(unit, in);
            return;
        }
        int id = in.readInt();
        identifier = id < 0 ? null : BuiltInRegistries.FLUID.byId(id);
        if (identifier == Fluids.EMPTY || identifier != null && TurbineSteam.index(identifier) < 0)
            throw new IllegalArgumentException("Invalid turbine identifier synchronization");
    }
}
