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

import com.hbm.api.energymk2.EnergyConversion;
import com.hbm.api.energymk2.EnergyHandler;
import com.hbm.api.energymk2.MixedEnergyPlan;
import com.hbm.api.energymk2.MixedEnergyQuota;
import com.hbm.api.energymk2.PowerNetwork;
import com.hbm.capability.ForeignBridges;
import com.leafia.capability.OwnedEnergyPort;
import com.leafia.capability.OwnedEnergyStaging;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

public final class OwnedEnergyHandler
        implements net.neoforged.neoforge.transfer.energy.EnergyHandler {
    private final Journal journal;
    private final @Nullable EnergyHandler receiver, provider;
    private final @Nullable OwnedEnergyPort receiverPort, providerPort;
    private final BlockEntity be;
    private final BlockPos face;
    private final Direction side;

    OwnedEnergyHandler(
            OwnedEnergyPort storage,
            BlockEntity be,
            @Nullable EnergyHandler receiver,
            @Nullable EnergyHandler provider,
            BlockPos face,
            Direction side) {
        journal = Journal.of(storage);
        this.receiver = receiver;
        this.provider = provider;
        receiverPort = OwnedEnergyStaging.portOf(receiver);
        providerPort = OwnedEnergyStaging.portOf(provider);
        this.be = be;
        this.face = face.immutable();
        this.side = side;
    }

    private @Nullable MixedEnergyPlan plan() {
        return be.getLevel() instanceof ServerLevel level ? PowerNetwork.planAt(level, face) : null;
    }

    private boolean live() {
        return OwnedEnergyStaging.sameView(receiver, receiverPort)
                && OwnedEnergyStaging.sameView(provider, providerPort);
    }

    @Override
    public long getAmountAsLong() {
        return live() ? journal.staging.amountFe() : 0;
    }

    @Override
    public long getCapacityAsLong() {
        return live() ? journal.staging.capacityFe() : 0;
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        if (receiver == null || !live()) return 0;
        long fits = journal.staging.insertableFe(amount, receiver);
        MixedEnergyPlan plan = fits <= 0 ? null : plan();
        int slot = plan == null ? -1 : plan.slot(face.asLong(), side, false);
        long[] reserved = {0};
        if (slot >= 0)
            fits =
                    MixedEnergyQuota.reserve(
                            plan, slot, fits, EnergyConversion.feQuantum(), transaction, reserved);
        if (fits <= 0) return 0;
        journal.updateSnapshots(transaction);
        journal.staging.stageInsert(fits, receiver);
        return (int) fits;
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        if (provider == null || !live()) return 0;
        long gives = journal.staging.extractableFe(amount, provider);
        MixedEnergyPlan plan = gives <= 0 ? null : plan();
        int slot = plan == null ? -1 : plan.slot(face.asLong(), side, true);
        long[] reserved = {0};
        if (slot >= 0)
            gives =
                    MixedEnergyQuota.reserve(
                            plan, slot, gives, EnergyConversion.feQuantum(), transaction, reserved);
        if (gives <= 0) return 0;
        journal.updateSnapshots(transaction);
        journal.staging.stageExtract(gives, provider);
        return (int) gives;
    }

    private static final class Journal extends SnapshotJournal<OwnedEnergyStaging.Saved> {
        private final OwnedEnergyStaging staging;

        private Journal(OwnedEnergyPort storage) {
            staging = new OwnedEnergyStaging(storage);
        }

        static Journal of(OwnedEnergyPort storage) {
            var bridges = ForeignBridges.of(storage.storageOwner());
            if (bridges.energy(storage.storageBuffers()) instanceof Journal held) return held;
            var journal = new Journal(storage);
            bridges.energy(storage.storageBuffers(), journal);
            return journal;
        }

        @Override
        protected OwnedEnergyStaging.Saved createSnapshot() {
            return staging.save();
        }

        @Override
        protected void revertToSnapshot(OwnedEnergyStaging.Saved snapshot) {
            staging.restore(snapshot);
        }

        @Override
        protected void onRootCommit(OwnedEnergyStaging.Saved originalState) {
            staging.commit();
        }
    }
}
