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

import com.hbm.api.energymk2.EnergyConversion;
import com.hbm.api.energymk2.EnergyHandler;
import com.hbm.api.energymk2.MixedEnergyPlan;
import com.hbm.api.energymk2.MixedEnergyQuota;
import com.hbm.api.energymk2.PowerNetwork;
import com.hbm.capability.Binding;
import com.hbm.capability.ForeignBridges;
import com.hbm.capability.MachineCaps;
import com.hbm.capability.NtmCapabilities.CapRole;
import com.hbm.platform.NtmEnergyFace;
import com.leafia.capability.OwnedEnergyPort;
import com.leafia.capability.OwnedEnergyStaging;
import java.util.ArrayList;
import java.util.function.BiFunction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

public final class CursedFabricEnergyFaces {
    private CursedFabricEnergyFaces() {}

    public static BiFunction<BlockEntity, @Nullable Direction, @Nullable EnergyStorage> wrap(
            BiFunction<BlockEntity, @Nullable Direction, @Nullable EnergyStorage> projection) {
        return (be, side) -> {
            var storage = be instanceof EnergyHandler e ? OwnedEnergyStaging.portOf(e) : null;
            if (side == null || storage == null) return projection.apply(be, side);
            var e = (EnergyHandler) be;
            int bits = MachineCaps.declaredDomains(be);
            EnergyHandler in =
                    MachineCaps.accepts(be, side, CapRole.POWER_IN)
                                    && (bits & MachineCaps.POWER_IN) != 0
                            ? e
                            : null;
            EnergyHandler out =
                    MachineCaps.accepts(be, side, CapRole.POWER_OUT)
                                    && (bits & MachineCaps.POWER_OUT) != 0
                            ? e
                            : null;
            return in == null && out == null
                    ? null
                    : Faces.of(be).face(storage, be.getBlockPos(), side, in, out);
        };
    }

    private static final class Faces implements Binding {
        private final Port[] bySide = new Port[6];
        private boolean severed;

        static Faces of(BlockEntity be) {
            var bridges = ForeignBridges.of(be);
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

        MachineFace face(
                OwnedEnergyPort storage,
                BlockPos pos,
                Direction side,
                @Nullable EnergyHandler receiver,
                @Nullable EnergyHandler provider) {
            Port port = bySide[side.ordinal()];
            if (port != null
                    && port.storage == storage
                    && port.receiver == receiver
                    && port.provider == provider) return port.face;
            if (port != null) port.staging.leave(port);
            bySide[side.ordinal()] =
                    port =
                            new Port(
                                    MachineStaging.of(storage),
                                    storage,
                                    pos,
                                    side,
                                    receiver,
                                    provider);
            if (!severed) port.staging.join(port);
            return port.face;
        }

        @Override
        public void sever() {
            severed = true;
            for (Port port : bySide) {
                if (port != null) port.staging.leave(port);
            }
        }

        @Override
        public void rearm(BlockEntity be) {
            severed = false;
            for (Port port : bySide) {
                if (port != null) port.staging.join(port);
            }
        }
    }

    private static final class MachineStaging extends SnapshotParticipant<OwnedEnergyStaging.Saved>
            implements Binding {
        private final OwnedEnergyStaging staging;
        private final BlockEntity be;
        private final ArrayList<Port> ports = new ArrayList<>(2);
        private boolean severed;

        private MachineStaging(OwnedEnergyPort storage) {
            staging = new OwnedEnergyStaging(storage);
            be = staging.owner();
        }

        static MachineStaging of(OwnedEnergyPort storage) {
            var bridges = ForeignBridges.of(storage.storageOwner());
            if (bridges.energy(storage.storageBuffers()) instanceof MachineStaging held)
                return held;
            var staging = new MachineStaging(storage);
            bridges.energy(storage.storageBuffers(), staging);
            return staging;
        }

        void join(Port port) {
            ports.add(port);
            if (!severed) port.face.backing = port;
        }

        void leave(Port port) {
            ports.remove(port);
            port.face.backing = EnergyStorage.EMPTY;
        }

        @Override
        public void sever() {
            severed = true;
            for (int i = 0; i < ports.size(); i++) ports.get(i).face.backing = EnergyStorage.EMPTY;
        }

        @Override
        public void rearm(BlockEntity owner) {
            severed = false;
            for (int i = 0; i < ports.size(); i++) {
                Port port = ports.get(i);
                port.face.backing = port;
            }
        }

        private int slot(
                @Nullable MixedEnergyPlan plan, BlockPos pos, Direction side, boolean toForeign) {
            return plan == null ? -1 : plan.slot(pos.asLong(), side, toForeign);
        }

        private @Nullable MixedEnergyPlan plan(BlockPos pos) {
            return be.getLevel() instanceof ServerLevel level
                    ? PowerNetwork.planAt(level, pos)
                    : null;
        }

        @Override
        protected OwnedEnergyStaging.Saved createSnapshot() {
            return staging.save();
        }

        @Override
        protected void readSnapshot(OwnedEnergyStaging.Saved snapshot) {
            staging.restore(snapshot);
        }

        @Override
        protected void onFinalCommit() {
            staging.commit();
        }

        long stageInsert(
                long maxFe,
                EnergyHandler receiver,
                BlockPos pos,
                Direction side,
                TransactionContext transaction) {
            long fits = staging.insertableFe(maxFe, receiver);
            MixedEnergyPlan plan = fits <= 0 ? null : plan(pos);
            int slot = slot(plan, pos, side, false);
            long[] reserved = {0};
            if (slot >= 0)
                fits =
                        MixedEnergyQuota.reserve(
                                plan,
                                slot,
                                fits,
                                EnergyConversion.feQuantum(),
                                transaction,
                                reserved);
            if (fits <= 0) return 0;
            updateSnapshots(transaction);
            staging.stageInsert(fits, receiver);
            return fits;
        }

        long stageExtract(
                long maxFe,
                EnergyHandler provider,
                BlockPos pos,
                Direction side,
                TransactionContext transaction) {
            long gives = staging.extractableFe(maxFe, provider);
            MixedEnergyPlan plan = gives <= 0 ? null : plan(pos);
            int slot = slot(plan, pos, side, true);
            long[] reserved = {0};
            if (slot >= 0)
                gives =
                        MixedEnergyQuota.reserve(
                                plan,
                                slot,
                                gives,
                                EnergyConversion.feQuantum(),
                                transaction,
                                reserved);
            if (gives <= 0) return 0;
            updateSnapshots(transaction);
            staging.stageExtract(gives, provider);
            return gives;
        }
    }

    private static final class Port implements EnergyStorage {
        final MachineFace face = new MachineFace();
        final MachineStaging staging;
        final OwnedEnergyPort storage;
        final @Nullable EnergyHandler receiver, provider;
        private final @Nullable OwnedEnergyPort receiverPort, providerPort;
        private final BlockPos pos;
        private final Direction side;

        Port(
                MachineStaging staging,
                OwnedEnergyPort storage,
                BlockPos pos,
                Direction side,
                @Nullable EnergyHandler receiver,
                @Nullable EnergyHandler provider) {
            this.staging = staging;
            this.storage = storage;
            this.pos = pos;
            this.side = side;
            this.receiver = receiver;
            this.provider = provider;
            receiverPort = OwnedEnergyStaging.portOf(receiver);
            providerPort = OwnedEnergyStaging.portOf(provider);
        }

        boolean live() {
            return OwnedEnergyStaging.sameView(receiver, receiverPort)
                    && OwnedEnergyStaging.sameView(provider, providerPort);
        }

        @Override
        public boolean supportsInsertion() {
            return receiver != null && live();
        }

        @Override
        public boolean supportsExtraction() {
            return provider != null && live();
        }

        @Override
        public long insert(long maxAmount, TransactionContext transaction) {
            if (maxAmount <= 0 || receiver == null || !live()) return 0;
            return staging.stageInsert(maxAmount, receiver, pos, side, transaction);
        }

        @Override
        public long extract(long maxAmount, TransactionContext transaction) {
            if (maxAmount <= 0 || provider == null || !live()) return 0;
            return staging.stageExtract(maxAmount, provider, pos, side, transaction);
        }

        @Override
        public long getAmount() {
            return live() ? staging.staging.amountFe() : 0;
        }

        @Override
        public long getCapacity() {
            return live() ? staging.staging.capacityFe() : 0;
        }
    }

    private static final class MachineFace implements EnergyStorage, NtmEnergyFace {
        private EnergyStorage backing = EnergyStorage.EMPTY;

        @Override
        public boolean supportsInsertion() {
            return backing.supportsInsertion();
        }

        @Override
        public boolean supportsExtraction() {
            return backing.supportsExtraction();
        }

        @Override
        public long insert(long maxAmount, TransactionContext transaction) {
            return backing.insert(maxAmount, transaction);
        }

        @Override
        public long extract(long maxAmount, TransactionContext transaction) {
            return backing.extract(maxAmount, transaction);
        }

        @Override
        public long getAmount() {
            return backing.getAmount();
        }

        @Override
        public long getCapacity() {
            return backing.getCapacity();
        }
    }
}
