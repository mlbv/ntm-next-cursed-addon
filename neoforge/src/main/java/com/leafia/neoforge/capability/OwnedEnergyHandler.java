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
import com.hbm.capability.Binding;
import com.hbm.capability.ForeignBridges;
import com.leafia.capability.OwnedEnergyPort;
import com.leafia.capability.OwnedEnergyStaging;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.energy.EmptyEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

public final class OwnedEnergyHandler
        implements net.neoforged.neoforge.transfer.energy.EnergyHandler {

    private net.neoforged.neoforge.transfer.energy.EnergyHandler view = EmptyEnergyHandler.INSTANCE;

    private OwnedEnergyHandler() {}

    static OwnedEnergyHandler of(
            OwnedEnergyPort storage,
            BlockEntity be,
            @Nullable EnergyHandler receiver,
            @Nullable EnergyHandler provider,
            Direction side) {
        return Faces.of(be).issue(storage, be, receiver, provider, side);
    }

    @Override
    public long getAmountAsLong() {
        return view.getAmountAsLong();
    }

    @Override
    public long getCapacityAsLong() {
        return view.getCapacityAsLong();
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        return view.insert(amount, transaction);
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        return view.extract(amount, transaction);
    }

    private static final class Face
            implements net.neoforged.neoforge.transfer.energy.EnergyHandler {
        final OwnedEnergyHandler handler = new OwnedEnergyHandler();
        final Journal journal;
        final OwnedEnergyPort storage;
        final @Nullable EnergyHandler receiver, provider;
        private final @Nullable OwnedEnergyPort receiverPort, providerPort;
        private final BlockEntity be;
        private final BlockPos face;
        private final Direction side;

        Face(
                Journal journal,
                OwnedEnergyPort storage,
                BlockEntity be,
                @Nullable EnergyHandler receiver,
                @Nullable EnergyHandler provider,
                Direction side) {
            this.journal = journal;
            this.storage = storage;
            this.receiver = receiver;
            this.provider = provider;
            receiverPort = OwnedEnergyStaging.portOf(receiver);
            providerPort = OwnedEnergyStaging.portOf(provider);
            this.be = be;
            this.face = be.getBlockPos();
            this.side = side;
        }

        private @Nullable MixedEnergyPlan plan() {
            return be.getLevel() instanceof ServerLevel level
                    ? PowerNetwork.planAt(level, face)
                    : null;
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
            if (receiver == null || !live()) return 0;
            long fits = journal.staging.insertableFe(amount, receiver);
            MixedEnergyPlan plan = fits <= 0 ? null : plan();
            int slot = plan == null ? -1 : plan.slot(face.asLong(), side, false);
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
            journal.updateSnapshots(transaction);
            journal.staging.stageInsert(fits, receiver);
            return (int) fits;
        }

        @Override
        public int extract(int amount, TransactionContext transaction) {
            if (provider == null || !live()) return 0;
            long gives = journal.staging.extractableFe(amount, provider);
            MixedEnergyPlan plan = gives <= 0 ? null : plan();
            int slot = plan == null ? -1 : plan.slot(face.asLong(), side, true);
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
            journal.updateSnapshots(transaction);
            journal.staging.stageExtract(gives, provider);
            return (int) gives;
        }
    }

    private static final class Faces implements Binding {
        private final Face[] bySide = new Face[6];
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

        OwnedEnergyHandler issue(
                OwnedEnergyPort storage,
                BlockEntity be,
                @Nullable EnergyHandler receiver,
                @Nullable EnergyHandler provider,
                Direction side) {
            Face face = bySide[side.ordinal()];
            if (face != null
                    && face.storage == storage
                    && face.receiver == receiver
                    && face.provider == provider) return face.handler;
            if (face != null) face.journal.leave(face);
            bySide[side.ordinal()] =
                    face = new Face(Journal.of(storage), storage, be, receiver, provider, side);
            if (!severed) face.journal.join(face);
            return face.handler;
        }

        @Override
        public void sever() {
            severed = true;
            for (Face face : bySide) {
                if (face != null) face.journal.leave(face);
            }
        }

        @Override
        public void rearm(BlockEntity be) {
            severed = false;
            for (Face face : bySide) {
                if (face != null) face.journal.join(face);
            }
        }
    }

    private static final class Journal extends SnapshotJournal<OwnedEnergyStaging.Saved>
            implements Binding {
        private final OwnedEnergyStaging staging;
        private final ArrayList<Face> faces = new ArrayList<>(2);
        private boolean severed;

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

        void join(Face face) {
            faces.add(face);
            if (!severed) face.handler.view = face;
        }

        void leave(Face face) {
            faces.remove(face);
            face.handler.view = EmptyEnergyHandler.INSTANCE;
        }

        @Override
        public void sever() {
            severed = true;
            for (int i = 0; i < faces.size(); i++)
                faces.get(i).handler.view = EmptyEnergyHandler.INSTANCE;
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
