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

package com.leafia.blockentity.machine.pwr;

import com.leafia.items.machine.LeafiaFuelItem;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.world.item.ItemStack;

public final class PWRFuelTransfer extends SnapshotParticipant<Boolean> {
    private final PWRFuelBlockEntity owner;

    public PWRFuelTransfer(PWRFuelBlockEntity owner) {
        this.owner = owner;
    }

    @Override
    protected Boolean createSnapshot() {
        return owner.pendingFuelGeneration();
    }

    @Override
    protected void readSnapshot(Boolean value) {
        owner.pendingFuelGeneration(value);
    }

    @Override
    protected void onFinalCommit() {
        owner.commitFuelGeneration();
    }

    private void noteGeneration(TransactionContext transaction) {
        updateSnapshots(transaction);
        owner.pendingFuelGeneration(true);
    }

    public static boolean transactionOpen() {
        return Transaction.isOpen();
    }

    boolean deferContainerSetter(ItemStack value) {
        var lifecycle = Transaction.getLifecycle();
        if (lifecycle == Transaction.Lifecycle.NONE) return false;
        if (lifecycle == Transaction.Lifecycle.OPEN
                && owner.localFuel().isEmpty()
                && value.getItem() instanceof LeafiaFuelItem)
            noteGeneration(Transaction.getCurrentUnsafe());
        owner.transactionFuel(value);
        return true;
    }
}
