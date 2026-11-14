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
import com.hbm.capability.ForeignBridges;
import com.hbm.capability.MachineCaps;
import com.hbm.capability.NtmCapabilities.CapRole;
import com.hbm.platform.NtmEnergyFace;
import com.leafia.capability.OwnedEnergyPort;
import com.leafia.capability.OwnedEnergyStaging;
import java.util.EnumMap;
import java.util.Map;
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
                    : MachineStaging.of(storage).face(be.getBlockPos(), side, in, out);
        };
    }

    private static final class MachineStaging
            extends SnapshotParticipant<OwnedEnergyStaging.Saved> {
        private final OwnedEnergyStaging staging;
        private final BlockEntity be;
        private final Map<Direction, MachineFace> faces = new EnumMap<>(Direction.class);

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

        MachineFace face(
                BlockPos pos,
                Direction side,
                @Nullable EnergyHandler receiver,
                @Nullable EnergyHandler provider) {
            MachineFace face = faces.get(side);
            if (face == null
                    || face.receiver != receiver
                    || face.provider != provider
                    || !face.pos.equals(pos)
                    || !face.live())
                faces.put(
                        side,
                        face = new MachineFace(this, pos.immutable(), side, receiver, provider));
            return face;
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

    private record MachineFace(
            MachineStaging staging,
            BlockPos pos,
            Direction side,
            @Nullable EnergyHandler receiver,
            @Nullable EnergyHandler provider,
            @Nullable OwnedEnergyPort receiverPort,
            @Nullable OwnedEnergyPort providerPort)
            implements EnergyStorage, NtmEnergyFace {
        MachineFace(
                MachineStaging staging,
                BlockPos pos,
                Direction side,
                @Nullable EnergyHandler receiver,
                @Nullable EnergyHandler provider) {
            this(
                    staging,
                    pos,
                    side,
                    receiver,
                    provider,
                    OwnedEnergyStaging.portOf(receiver),
                    OwnedEnergyStaging.portOf(provider));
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
}
