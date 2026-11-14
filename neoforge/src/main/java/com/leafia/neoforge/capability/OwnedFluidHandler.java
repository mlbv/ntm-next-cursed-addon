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

package com.leafia.neoforge.capability;

import com.hbm.api.fluidmk2.FluidCaps;
import com.hbm.api.fluidmk2.FluidFace;
import com.hbm.api.fluidmk2.FluidHandler;
import com.hbm.capability.NtmCapabilities.CapRole;
import com.hbm.inventory.fluid.tank.FluidTankAccess;
import com.hbm.util.ChunkUtil;
import com.leafia.capability.NativeFluidPortEndpoint;
import com.leafia.capability.OwnedFluidPort;
import com.leafia.capability.OwnedFluidStaging;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

public final class OwnedFluidHandler implements ResourceHandler<FluidResource> {
    private final Level level;
    private final BlockPos pos;
    private final @Nullable Direction side;
    private final @Nullable NativeFluidPortEndpoint nativeEndpoint;
    private final OwnedFluidPort machine;
    private final Journal journal;

    OwnedFluidHandler(
            Level level,
            BlockPos pos,
            @Nullable Direction side,
            OwnedFluidPort machine,
            @Nullable NativeFluidPortEndpoint nativeEndpoint) {
        this.level = level;
        this.pos = pos;
        this.side = side;
        this.machine = machine;
        this.nativeEndpoint = nativeEndpoint;
        journal = OwnedFluidPort.journal(machine, Journal.class, Journal::new);
    }

    static @Nullable FluidHandler resolve(
            Level level, BlockPos pos, Direction side, @Nullable Fluid fluid, boolean receiver) {
        return level.getCapability(
                receiver ? FluidCaps.RECEIVER : FluidCaps.PROVIDER, pos, FluidFace.of(side, fluid));
    }

    private FluidTankAccess tanks() {
        return half(null, true) != null || half(null, false) != null
                ? machine
                : FluidTankAccess.EMPTY;
    }

    private @Nullable FluidHandler half(@Nullable Fluid fluid, boolean input) {
        if (!journal.staging.readable(machine)) return null;
        var state = ChunkUtil.blockStateIfLoaded(level, pos);
        if (state == null) return null;
        FluidHandler current;
        if (nativeEndpoint != null) {
            var port = nativeEndpoint.nativeFluidPort(pos, state, side);
            current =
                    port == null
                            ? null
                            : port.as(
                                    FluidHandler.class,
                                    input ? CapRole.FLUID_IN : CapRole.FLUID_OUT);
        } else current = resolve(level, pos, side, fluid, input);
        return OwnedFluidStaging.sameHalf(current, machine) ? current : null;
    }

    @Override
    public int size() {
        return tanks().tankCount();
    }

    @Override
    public FluidResource getResource(int index) {
        FluidTankAccess tanks = tanks();
        if (index >= tanks.tankCount()) return FluidResource.EMPTY;
        return FluidResource.of(journal.staging.resource(tanks, index));
    }

    @Override
    public long getAmountAsLong(int index) {
        FluidTankAccess tanks = tanks();
        return index >= tanks.tankCount() ? 0L : journal.staging.amountMb(tanks, index);
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        FluidTankAccess tanks = tanks();
        return index >= tanks.tankCount() || !resource.getComponentsPatch().isEmpty()
                ? 0L
                : journal.staging.capacityMb(tanks, index);
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        FluidTankAccess tanks = tanks();
        if (index >= tanks.tankCount()
                || resource.isEmpty()
                || !resource.getComponentsPatch().isEmpty()) return false;
        return journal.staging.insertableMb(
                        half(resource.getFluid(), true), tanks, index, resource.getFluid())
                > 0L;
    }

    @Override
    public int insert(
            int index, FluidResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        FluidTankAccess tanks = tanks();
        if (index >= tanks.tankCount() || !resource.getComponentsPatch().isEmpty()) return 0;
        Fluid fluid = resource.getFluid();
        FluidHandler receiver = half(fluid, true);
        if (receiver == null) return 0;
        journal.updateSnapshots(transaction);
        return (int) journal.staging.stageInsert(receiver, tanks, index, fluid, amount);
    }

    @Override
    public int extract(
            int index, FluidResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        FluidTankAccess tanks = tanks();
        if (index >= tanks.tankCount() || !resource.getComponentsPatch().isEmpty()) return 0;
        Fluid fluid = resource.getFluid();
        FluidHandler provider = half(fluid, false);
        if (provider == null) return 0;
        journal.updateSnapshots(transaction);
        return (int) journal.staging.stageExtract(provider, tanks, index, fluid, amount);
    }

    static final class Journal extends SnapshotJournal<OwnedFluidStaging.Saved> {
        final OwnedFluidStaging staging;

        Journal(OwnedFluidPort port) {
            staging = new OwnedFluidStaging(port);
        }

        @Override
        protected OwnedFluidStaging.Saved createSnapshot() {
            return staging.save();
        }

        @Override
        protected void revertToSnapshot(OwnedFluidStaging.Saved snapshot) {
            staging.restore(snapshot);
        }

        @Override
        protected void onRootCommit(OwnedFluidStaging.Saved originalState) {
            staging.commit();
        }
    }
}
