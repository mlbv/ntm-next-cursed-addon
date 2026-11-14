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
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public final class PWRFuelTransfer extends SnapshotJournal<Boolean> {
    private final PWRFuelBlockEntity owner;

    public PWRFuelTransfer(PWRFuelBlockEntity owner) {
        this.owner = owner;
    }

    @Override
    protected Boolean createSnapshot() {
        return owner.pendingFuelGeneration();
    }

    @Override
    protected void revertToSnapshot(Boolean value) {
        owner.pendingFuelGeneration(value);
    }

    @Override
    protected void onRootCommit(Boolean original) {
        owner.commitFuelGeneration();
    }

    void containerTransfer(int delta, TransactionContext transaction) {
        if (delta > 0
                && owner.localFuel().getCount() == delta
                && owner.localFuel().getItem() instanceof LeafiaFuelItem) {
            updateSnapshots(transaction);
            owner.pendingFuelGeneration(true);
        }
    }

    public static boolean transactionOpen() {
        return Transaction.getLifecycle() != Transaction.Lifecycle.NONE;
    }

    boolean deferContainerSetter(ItemStack value) {
        return false;
    }
}
