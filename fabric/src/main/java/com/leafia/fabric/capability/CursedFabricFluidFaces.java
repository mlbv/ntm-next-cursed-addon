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
import com.hbm.capability.NtmCapabilities.CapRole;
import com.hbm.inventory.fluid.tank.FluidTankAccess;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.util.ChunkUtil;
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
                if (!NativeFluidPortEndpoint.readable(host, level, pos)) return null;
                var port = endpoint.nativeFluidPort(pos, state, side);
                if (port == null) return null;
                if (port.storageOwner() != host)
                    throw new IllegalStateException("Native fluid port belongs to another owner");
                return Staging.of(port).face(pos, side, port, endpoint);
            }
            if (side != null && host instanceof OwnedFluidHost) {
                FluidHandler machine = resolve(FluidCaps.RECEIVER, level, pos, side, null);
                if (machine == null) machine = resolve(FluidCaps.PROVIDER, level, pos, side, null);
                if (machine instanceof OwnedFluidPort port && port.storageOwner() != null) {
                    if (port.tankCount() == 0 || OwnedFluidStaging.ownerOf(port) == null)
                        return null;
                    return Staging.of(port).face(pos, side, port, null);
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

    static final class Staging extends SnapshotParticipant<OwnedFluidStaging.Saved> {
        private final BlockEntity be;
        final OwnedFluidStaging staging;
        private final Long2ObjectOpenHashMap<Face[]> faces = new Long2ObjectOpenHashMap<>();

        private Staging(OwnedFluidPort port) {
            staging = new OwnedFluidStaging(port);
            be = staging.owner();
        }

        static Staging of(OwnedFluidPort port) {
            return OwnedFluidPort.journal(port, Staging.class, Staging::new);
        }

        Face face(
                BlockPos pos,
                @Nullable Direction side,
                OwnedFluidPort machine,
                @Nullable NativeFluidPortEndpoint endpoint) {
            Face[] bySide = faces.computeIfAbsent(pos.asLong(), k -> new Face[7]);
            int index = side == null ? 6 : side.ordinal();
            Face face = bySide[index];
            if (face == null || face.machine != machine)
                bySide[index] = face = new Face(this, pos.immutable(), side, machine, endpoint);
            return face;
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

    static final class Face implements Storage<FluidVariant> {
        private final Staging owner;
        private final BlockPos pos;
        private final @Nullable Direction side;
        private final @Nullable NativeFluidPortEndpoint nativeEndpoint;
        private final OwnedFluidPort machine;
        private final List<StorageView<FluidVariant>> views = new ArrayList<>();

        Face(
                Staging owner,
                BlockPos pos,
                @Nullable Direction side,
                OwnedFluidPort machine,
                @Nullable NativeFluidPortEndpoint endpoint) {
            this.owner = owner;
            this.pos = pos;
            this.side = side;
            this.machine = machine;
            nativeEndpoint = endpoint;
        }

        private @Nullable Level level() {
            return owner.staging.readable(machine) ? owner.be.getLevel() : null;
        }

        private @Nullable FluidHandler half(
                BlockApiLookup<FluidHandler, FluidFace> token, @Nullable Fluid fluid) {
            Level level = level();
            if (level == null) return null;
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
        public boolean supportsInsertion() {
            return half(FluidCaps.RECEIVER, null) != null;
        }

        @Override
        public boolean supportsExtraction() {
            return half(FluidCaps.PROVIDER, null) != null;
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
            Fluid fluid = resource.getFluid();
            FluidHandler half = half(in ? FluidCaps.RECEIVER : FluidCaps.PROVIDER, fluid);
            if (half == null) return 0L;
            FluidTankAccess tanks = tanks();
            if (!owner.staging.matches(machine)) return 0L;
            long budget = maxAmount / DROPLETS_PER_MB;
            owner.updateSnapshots(transaction);
            long moved = 0L;
            for (int i = 0; i < tanks.tankCount() && budget > 0L; i++) {
                long step =
                        in
                                ? owner.staging.stageInsert(half, tanks, i, fluid, budget)
                                : owner.staging.stageExtract(half, tanks, i, fluid, budget);
                moved += step;
                budget -= step;
            }
            return moved * DROPLETS_PER_MB;
        }

        @Override
        public Iterator<StorageView<FluidVariant>> iterator() {
            int tanks = tanks().tankCount();
            while (views.size() < tanks) views.add(new TankView(this, views.size()));
            return views.subList(0, Math.min(tanks, views.size())).iterator();
        }
    }

    private record TankView(Face face, int index) implements StorageView<FluidVariant> {
        private @Nullable FluidTankNTM tank() {
            FluidTankAccess tanks = face.tanks();
            return index < tanks.tankCount() && face.owner.staging.matches(face.machine)
                    ? tanks.tank(index)
                    : null;
        }

        @Override
        public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            if (resource.isBlank()
                    || !resource.getComponentsPatch().isEmpty()
                    || maxAmount < DROPLETS_PER_MB) return 0L;
            FluidTankAccess tanks = face.tanks();
            if (index >= tanks.tankCount() || !face.owner.staging.matches(face.machine)) return 0L;
            Fluid fluid = resource.getFluid();
            FluidHandler provider = face.half(FluidCaps.PROVIDER, fluid);
            if (provider == null) return 0L;
            face.owner.updateSnapshots(transaction);
            return face.owner.staging.stageExtract(
                            provider, tanks, index, fluid, maxAmount / DROPLETS_PER_MB)
                    * DROPLETS_PER_MB;
        }

        @Override
        public boolean isResourceBlank() {
            return getResource().isBlank();
        }

        @Override
        public FluidVariant getResource() {
            FluidTankAccess tanks = face.tanks();
            if (index >= tanks.tankCount() || !face.owner.staging.matches(face.machine))
                return FluidVariant.blank();
            Fluid fluid = face.owner.staging.resource(tanks, index);
            return fluid.isSame(Fluids.EMPTY) ? FluidVariant.blank() : FluidVariant.of(fluid);
        }

        @Override
        public long getAmount() {
            FluidTankAccess tanks = face.tanks();
            if (index >= tanks.tankCount() || !face.owner.staging.matches(face.machine)) return 0L;
            return face.owner.staging.amountMb(tanks, index) * DROPLETS_PER_MB;
        }

        @Override
        public long getCapacity() {
            FluidTankNTM tank = tank();
            return tank == null ? 0L : (long) tank.getMaxFill() * DROPLETS_PER_MB;
        }
    }
}
