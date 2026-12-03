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

package com.leafia.fabric.capability;

import com.hbm.api.fluidmk2.FluidCaps;
import com.hbm.api.fluidmk2.FluidFace;
import com.hbm.api.fluidmk2.FluidHandler;
import com.hbm.capability.Binding;
import com.hbm.capability.ForeignBridges;
import com.hbm.capability.NtmCapabilities.CapRole;
import com.hbm.inventory.fluid.tank.FluidTankAccess;
import com.leafia.capability.CellFaces;
import com.leafia.capability.NativeFluidEndpoint;
import com.leafia.capability.NativeFluidPortEndpoint;
import com.leafia.capability.OwnedFluidHost;
import com.leafia.capability.OwnedFluidPort;
import com.leafia.capability.OwnedFluidStaging;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

public final class CursedFabricFluidFaces {
    private static final long DROPLETS_PER_MB = 81L;

    private CursedFabricFluidFaces() {}

    public static BlockApiLookup.BlockApiProvider<Storage<FluidVariant>, @Nullable Direction> wrap(
            BlockApiLookup.BlockApiProvider<Storage<FluidVariant>, @Nullable Direction>
                    projection) {
        return (level, pos, state, be, side) -> {
            var nativeOwner = NativeFluidEndpoint.ownerAt(level, pos, state, be);
            if (nativeOwner != null) return nativeOwner.nativeFluidStore(pos, state, side);
            BlockEntity host = OwnedFluidHost.at(level, pos, state, be);
            if (host instanceof NativeFluidPortEndpoint endpoint) {
                var port = endpoint.nativeFluidPort(pos, state, side);
                if (port == null) return null;
                if (port.storageOwner() != host)
                    throw new IllegalStateException("Native fluid port belongs to another owner");
                return Faces.of(host).face(host, level, pos, side, port, endpoint);
            }
            if (side != null && host instanceof OwnedFluidHost) {
                FluidHandler machine = resolve(FluidCaps.RECEIVER, level, pos, side, null);
                if (machine == null) machine = resolve(FluidCaps.PROVIDER, level, pos, side, null);
                if (machine instanceof OwnedFluidPort port && port.storageOwner() != null) {
                    if (port.tankCount() == 0 || OwnedFluidStaging.ownerOf(port) == null)
                        return null;
                    return Faces.of(host).face(host, level, pos, side, port, null);
                }
            }
            return projection.find(level, pos, state, be, side);
        };
    }

    private static @Nullable FluidHandler resolve(
            BlockApiLookup<FluidHandler, FluidFace> token,
            Level level,
            BlockPos pos,
            Direction side,
            @Nullable Fluid fluid) {
        return token.find(level, pos, FluidFace.of(side, fluid));
    }

    private interface Backing {

        boolean supports(boolean in);

        long move(Fluid fluid, long budgetMb, TransactionContext transaction, boolean in);

        long extract(int index, Fluid fluid, long budgetMb, TransactionContext transaction);

        int tankCount();

        FluidVariant resource(int index);

        long amountMb(int index);

        long capacityMb(int index);
    }

    private enum Severed implements Backing {
        BACKING;

        @Override
        public boolean supports(boolean in) {
            return false;
        }

        @Override
        public long move(Fluid fluid, long budgetMb, TransactionContext transaction, boolean in) {
            return 0L;
        }

        @Override
        public long extract(int index, Fluid fluid, long budgetMb, TransactionContext transaction) {
            return 0L;
        }

        @Override
        public int tankCount() {
            return 0;
        }

        @Override
        public FluidVariant resource(int index) {
            return FluidVariant.blank();
        }

        @Override
        public long amountMb(int index) {
            return 0L;
        }

        @Override
        public long capacityMb(int index) {
            return 0L;
        }
    }

    private static final class Faces implements Binding {
        private static final int NULL_SIDE = 6;
        private final Long2ObjectOpenHashMap<Port[]> ports = new Long2ObjectOpenHashMap<>();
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

        Face face(
                BlockEntity host,
                Level level,
                BlockPos pos,
                @Nullable Direction side,
                OwnedFluidPort machine,
                @Nullable NativeFluidPortEndpoint endpoint) {
            Port[] bySide =
                    ports.computeIfAbsent(
                            pos.asLong(), _ -> new Port[NULL_SIDE + 1]);
            int index = side == null ? NULL_SIDE : side.ordinal();
            Port port = bySide[index];
            if (port != null && port.machine == machine) return port.face;
            if (port != null && !severed) disarm(port);
            bySide[index] =
                    port =
                            new Port(
                                    Staging.of(machine),
                                    level,
                                    pos.immutable(),
                                    side,
                                    machine,
                                    endpoint,
                                    CellFaces.remote(level, host, pos));
            if (!severed) arm(port);
            return port.face;
        }

        @Override
        public void sever() {
            severed = true;
            for (Port[] bySide : ports.values()) {
                for (Port port : bySide) {
                    if (port != null) disarm(port);
                }
            }
        }

        @Override
        public void rearm(BlockEntity be) {
            severed = false;
            for (Port[] bySide : ports.values()) {
                for (Port port : bySide) {
                    if (port != null) arm(port);
                }
            }
        }

        private static void arm(Port port) {
            if (port.remote) port.cellLive = CellFaces.of(port.level).file(port.pos, port);
            if (port.cellLive) port.owner.join(port);
        }

        private static void disarm(Port port) {
            port.owner.leave(port);
            if (port.remote) CellFaces.of(port.level).leave(port.pos, port);
        }
    }

    static final class Staging extends SnapshotParticipant<OwnedFluidStaging.Saved>
            implements Binding {
        private final BlockEntity be;
        final OwnedFluidStaging staging;
        private final ArrayList<Port> ports = new ArrayList<>(2);
        private boolean severed;

        private Staging(OwnedFluidPort port) {
            staging = new OwnedFluidStaging(port);
            be = staging.owner();
        }

        static Staging of(OwnedFluidPort port) {
            return OwnedFluidPort.journal(port, Staging.class, Staging::new);
        }

        void join(Port port) {
            ports.add(port);
            if (!severed) port.face.backing = port;
        }

        void leave(Port port) {
            ports.remove(port);
            port.face.backing = Severed.BACKING;
        }

        @Override
        public void sever() {
            severed = true;
            for (int i = 0; i < ports.size(); i++) ports.get(i).face.backing = Severed.BACKING;
        }

        @Override
        public void rearm(BlockEntity owner) {
            severed = false;
            for (int i = 0; i < ports.size(); i++) {
                Port port = ports.get(i);
                port.face.backing = port;
            }
        }

        @Override
        protected OwnedFluidStaging.Saved createSnapshot() {
            return staging.save();
        }

        @Override
        protected void readSnapshot(OwnedFluidStaging.Saved snapshot) {
            staging.restore(snapshot);
        }

        @Override
        protected void onFinalCommit() {
            staging.commit();
        }
    }

    private static final class Port implements Backing, CellFaces.Face {
        final Face face = new Face();
        final Staging owner;
        final OwnedFluidPort machine;
        private final Level level;
        private final BlockPos pos;
        private final @Nullable Direction side;
        private final @Nullable NativeFluidPortEndpoint nativeEndpoint;
        private final boolean remote;
        private boolean cellLive = true;

        Port(
                Staging owner,
                Level level,
                BlockPos pos,
                @Nullable Direction side,
                OwnedFluidPort machine,
                @Nullable NativeFluidPortEndpoint endpoint,
                boolean remote) {
            this.owner = owner;
            this.level = level;
            this.pos = pos;
            this.side = side;
            this.machine = machine;
            nativeEndpoint = endpoint;
            this.remote = remote;
        }

        @Override
        public void cellSuspended() {
            cellLive = false;
            owner.leave(this);
        }

        @Override
        public void cellResumed() {
            if (cellLive) return;
            cellLive = true;
            owner.join(this);
        }

        private @Nullable FluidHandler half(
                BlockApiLookup<FluidHandler, FluidFace> token, @Nullable Fluid fluid) {
            if (!owner.staging.readable(machine)) return null;
            Level level = owner.be.getLevel();
            FluidHandler current;
            if (nativeEndpoint != null) {
                var port = nativeEndpoint.nativeFluidPort(pos, level.getBlockState(pos), side);
                current =
                        port == null
                                ? null
                                : port.as(
                                        FluidHandler.class,
                                        token == FluidCaps.RECEIVER
                                                ? CapRole.FLUID_IN
                                                : CapRole.FLUID_OUT);
            } else current = resolve(token, level, pos, side, fluid);
            return OwnedFluidStaging.sameHalf(current, machine) ? current : null;
        }

        private FluidTankAccess tanks() {
            return half(FluidCaps.RECEIVER, null) != null || half(FluidCaps.PROVIDER, null) != null
                    ? machine
                    : FluidTankAccess.EMPTY;
        }

        @Override
        public boolean supports(boolean in) {
            return half(in ? FluidCaps.RECEIVER : FluidCaps.PROVIDER, null) != null;
        }

        @Override
        public long move(Fluid fluid, long budgetMb, TransactionContext transaction, boolean in) {
            FluidHandler half = half(in ? FluidCaps.RECEIVER : FluidCaps.PROVIDER, fluid);
            if (half == null) return 0L;
            FluidTankAccess tanks = tanks();
            if (!owner.staging.matches(machine)) return 0L;
            owner.updateSnapshots(transaction);
            long moved = 0L;
            for (int i = 0; i < tanks.tankCount() && budgetMb > 0L; i++) {
                long step =
                        in
                                ? owner.staging.stageInsert(half, tanks, i, fluid, budgetMb)
                                : owner.staging.stageExtract(half, tanks, i, fluid, budgetMb);
                moved += step;
                budgetMb -= step;
            }
            return moved;
        }

        @Override
        public long extract(int index, Fluid fluid, long budgetMb, TransactionContext transaction) {
            FluidTankAccess tanks = tanks();
            if (index >= tanks.tankCount() || !owner.staging.matches(machine)) return 0L;
            FluidHandler provider = half(FluidCaps.PROVIDER, fluid);
            if (provider == null) return 0L;
            owner.updateSnapshots(transaction);
            return owner.staging.stageExtract(provider, tanks, index, fluid, budgetMb);
        }

        @Override
        public int tankCount() {
            return tanks().tankCount();
        }

        @Override
        public FluidVariant resource(int index) {
            FluidTankAccess tanks = tanks();
            if (index >= tanks.tankCount() || !owner.staging.matches(machine))
                return FluidVariant.blank();
            Fluid fluid = owner.staging.resource(tanks, index);
            return fluid.isSame(Fluids.EMPTY) ? FluidVariant.blank() : FluidVariant.of(fluid);
        }

        @Override
        public long amountMb(int index) {
            FluidTankAccess tanks = tanks();
            if (index >= tanks.tankCount() || !owner.staging.matches(machine)) return 0L;
            return owner.staging.amountMb(tanks, index);
        }

        @Override
        public long capacityMb(int index) {
            FluidTankAccess tanks = tanks();
            return index < tanks.tankCount() && owner.staging.matches(machine)
                    ? tanks.tank(index).getMaxFill()
                    : 0L;
        }
    }

    static final class Face implements Storage<FluidVariant> {
        private Backing backing = Severed.BACKING;
        private final List<StorageView<FluidVariant>> views = new ArrayList<>();

        @Override
        public boolean supportsInsertion() {
            return backing.supports(true);
        }

        @Override
        public boolean supportsExtraction() {
            return backing.supports(false);
        }

        @Override
        public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            return move(resource, maxAmount, transaction, true);
        }

        @Override
        public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            return move(resource, maxAmount, transaction, false);
        }

        private long move(
                FluidVariant resource, long maxAmount, TransactionContext transaction, boolean in) {
            if (resource.isBlank()
                    || !resource.getComponentsPatch().isEmpty()
                    || maxAmount < DROPLETS_PER_MB) return 0L;
            return backing.move(resource.getFluid(), maxAmount / DROPLETS_PER_MB, transaction, in)
                    * DROPLETS_PER_MB;
        }

        @Override
        public Iterator<StorageView<FluidVariant>> iterator() {
            int tanks = backing.tankCount();
            while (views.size() < tanks) views.add(new TankView(this, views.size()));
            return views.subList(0, Math.min(tanks, views.size())).iterator();
        }
    }

    private record TankView(Face face, int index) implements StorageView<FluidVariant> {

        @Override
        public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            if (resource.isBlank()
                    || !resource.getComponentsPatch().isEmpty()
                    || maxAmount < DROPLETS_PER_MB) return 0L;
            return face.backing.extract(
                            index, resource.getFluid(), maxAmount / DROPLETS_PER_MB, transaction)
                    * DROPLETS_PER_MB;
        }

        @Override
        public boolean isResourceBlank() {
            return getResource().isBlank();
        }

        @Override
        public FluidVariant getResource() {
            return face.backing.resource(index);
        }

        @Override
        public long getAmount() {
            return face.backing.amountMb(index) * DROPLETS_PER_MB;
        }

        @Override
        public long getCapacity() {
            return face.backing.capacityMb(index) * DROPLETS_PER_MB;
        }
    }
}
