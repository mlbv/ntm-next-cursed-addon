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
import com.hbm.capability.Binding;
import com.hbm.capability.ForeignBridges;
import com.hbm.capability.NtmCapabilities.CapRole;
import com.hbm.inventory.fluid.tank.FluidTankAccess;
import com.leafia.capability.CellFaces;
import com.leafia.capability.NativeFluidPortEndpoint;
import com.leafia.capability.OwnedFluidPort;
import com.leafia.capability.OwnedFluidStaging;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

public final class OwnedFluidHandler implements ResourceHandler<FluidResource> {
    private static final ResourceHandler<FluidResource> DEAD =
            new ResourceHandler<>() {
                @Override
                public int size() {
                    return 0;
                }

                @Override
                public FluidResource getResource(int index) {
                    return FluidResource.EMPTY;
                }

                @Override
                public long getAmountAsLong(int index) {
                    return 0L;
                }

                @Override
                public long getCapacityAsLong(int index, FluidResource resource) {
                    return 0L;
                }

                @Override
                public boolean isValid(int index, FluidResource resource) {
                    return false;
                }

                @Override
                public int insert(
                        int index,
                        FluidResource resource,
                        int amount,
                        TransactionContext transaction) {
                    return 0;
                }

                @Override
                public int extract(
                        int index,
                        FluidResource resource,
                        int amount,
                        TransactionContext transaction) {
                    return 0;
                }
            };

    private ResourceHandler<FluidResource> view = DEAD;

    private OwnedFluidHandler() {}

    static OwnedFluidHandler of(
            BlockEntity host,
            Level level,
            BlockPos pos,
            @Nullable Direction side,
            OwnedFluidPort machine,
            @Nullable NativeFluidPortEndpoint nativeEndpoint) {
        return Faces.of(host).issue(host, level, pos, side, machine, nativeEndpoint);
    }

    static @Nullable FluidHandler resolve(
            Level level, BlockPos pos, Direction side, @Nullable Fluid fluid, boolean receiver) {
        return level.getCapability(
                receiver ? FluidCaps.RECEIVER : FluidCaps.PROVIDER, pos, FluidFace.of(side, fluid));
    }

    @Override
    public int size() {
        return view.size();
    }

    @Override
    public FluidResource getResource(int index) {
        return view.getResource(index);
    }

    @Override
    public long getAmountAsLong(int index) {
        return view.getAmountAsLong(index);
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        return view.getCapacityAsLong(index, resource);
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return view.isValid(index, resource);
    }

    @Override
    public int insert(
            int index, FluidResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        return view.insert(index, resource, amount, transaction);
    }

    @Override
    public int extract(
            int index, FluidResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        return view.extract(index, resource, amount, transaction);
    }

    private static final class Face implements ResourceHandler<FluidResource>, CellFaces.Face {
        final OwnedFluidHandler handler = new OwnedFluidHandler();
        final Journal journal;
        final OwnedFluidPort machine;
        private final Level level;
        private final BlockPos pos;
        private final @Nullable Direction side;
        private final @Nullable NativeFluidPortEndpoint nativeEndpoint;
        private final boolean remote;
        private boolean cellLive = true;

        Face(
                Journal journal,
                Level level,
                BlockPos pos,
                @Nullable Direction side,
                OwnedFluidPort machine,
                @Nullable NativeFluidPortEndpoint nativeEndpoint,
                boolean remote) {
            this.journal = journal;
            this.level = level;
            this.pos = pos;
            this.side = side;
            this.machine = machine;
            this.nativeEndpoint = nativeEndpoint;
            this.remote = remote;
        }

        @Override
        public void cellSuspended() {
            cellLive = false;
            journal.leave(this);
        }

        @Override
        public void cellResumed() {
            if (cellLive) return;
            cellLive = true;
            journal.join(this);
        }

        private FluidTankAccess tanks() {
            return half(null, true) != null || half(null, false) != null
                    ? machine
                    : FluidTankAccess.EMPTY;
        }

        private @Nullable FluidHandler half(@Nullable Fluid fluid, boolean input) {
            if (!journal.staging.readable(machine)) return null;
            FluidHandler current;
            if (nativeEndpoint != null) {
                var port = nativeEndpoint.nativeFluidPort(pos, level.getBlockState(pos), side);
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
            FluidTankAccess tanks = tanks();
            if (index >= tanks.tankCount() || !resource.getComponentsPatch().isEmpty()) return 0;
            Fluid fluid = resource.getFluid();
            FluidHandler provider = half(fluid, false);
            if (provider == null) return 0;
            journal.updateSnapshots(transaction);
            return (int) journal.staging.stageExtract(provider, tanks, index, fluid, amount);
        }
    }

    private static final class Faces implements Binding {
        private static final int NULL_SIDE = 6;
        private final Long2ObjectOpenHashMap<Face[]> faces = new Long2ObjectOpenHashMap<>();
        private boolean severed;

        static Faces of(BlockEntity host) {
            var bridges = ForeignBridges.of(host);
            var issued = bridges.bindings();
            if (issued != null) {
                for (int i = issued.size() - 1; i >= 0; i--) {
                    if (issued.get(i) instanceof Faces held) return held;
                }
            }
            var created = new Faces();
            bridges.bind(created);
            return created;
        }

        OwnedFluidHandler issue(
                BlockEntity host,
                Level level,
                BlockPos pos,
                @Nullable Direction side,
                OwnedFluidPort machine,
                @Nullable NativeFluidPortEndpoint nativeEndpoint) {
            Face[] row =
                    faces.computeIfAbsent(
                            pos.asLong(), _ -> new Face[NULL_SIDE + 1]);
            int index = side == null ? NULL_SIDE : side.ordinal();
            Face face = row[index];
            if (face != null && face.machine == machine) return face.handler;
            if (face != null && !severed) disarm(face);
            row[index] =
                    face =
                            new Face(
                                    OwnedFluidPort.journal(machine, Journal.class, Journal::new),
                                    level,
                                    pos.immutable(),
                                    side,
                                    machine,
                                    nativeEndpoint,
                                    CellFaces.remote(level, host, pos));
            if (!severed) arm(face);
            return face.handler;
        }

        @Override
        public void sever() {
            severed = true;
            for (Face[] row : faces.values()) {
                for (Face face : row) {
                    if (face != null) disarm(face);
                }
            }
        }

        @Override
        public void rearm(BlockEntity be) {
            severed = false;
            for (Face[] row : faces.values()) {
                for (Face face : row) {
                    if (face != null) arm(face);
                }
            }
        }

        private static void arm(Face face) {
            if (face.remote) face.cellLive = CellFaces.of(face.level).file(face.pos, face);
            if (face.cellLive) face.journal.join(face);
        }

        private static void disarm(Face face) {
            face.journal.leave(face);
            if (face.remote) CellFaces.of(face.level).leave(face.pos, face);
        }
    }

    static final class Journal extends SnapshotJournal<OwnedFluidStaging.Saved> implements Binding {
        final OwnedFluidStaging staging;
        private final ArrayList<Face> faces = new ArrayList<>(2);
        private boolean severed;

        Journal(OwnedFluidPort port) {
            staging = new OwnedFluidStaging(port);
        }

        void join(Face face) {
            faces.add(face);
            if (!severed) face.handler.view = face;
        }

        void leave(Face face) {
            faces.remove(face);
            face.handler.view = DEAD;
        }

        @Override
        public void sever() {
            severed = true;
            for (int i = 0; i < faces.size(); i++) faces.get(i).handler.view = DEAD;
        }

        @Override
        public void rearm(BlockEntity be) {
            severed = false;
            for (int i = 0; i < faces.size(); i++) {
                Face face = faces.get(i);
                face.handler.view = face;
            }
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
