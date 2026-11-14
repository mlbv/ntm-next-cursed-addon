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

package com.leafia.fabric.fluid;

import com.leafia.inventory.fluid.TaggedFluidStack;
import com.leafia.inventory.fluid.TaggedFluidStaging;
import com.leafia.inventory.fluid.TaggedFluidTank;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.world.level.material.Fluid;

public final class CursedFabricTaggedFluidStorage
        extends SnapshotParticipant<TaggedFluidStaging.Saved>
        implements SingleSlotStorage<FluidVariant> {
    private static final long DROPLETS_PER_MB = FluidConstants.BUCKET / 1000;
    private final TaggedFluidStaging staging;

    public CursedFabricTaggedFluidStorage(
            TaggedFluidTank tank, boolean input, boolean output, Predicate<Fluid> filter) {
        staging = new TaggedFluidStaging(tank, input, output, filter);
    }

    @Override
    public boolean supportsInsertion() {
        return staging.supportsInsertion();
    }

    @Override
    public boolean supportsExtraction() {
        return staging.supportsExtraction();
    }

    @Override
    public long insert(FluidVariant resource, long maximum, TransactionContext transaction) {
        StoragePreconditions.notBlankNotNegative(resource, maximum);
        int amount = (int) Math.min(Integer.MAX_VALUE, maximum / DROPLETS_PER_MB);
        TaggedFluidStack offered =
                new TaggedFluidStack(resource.getFluid(), amount, resource.getComponentsPatch());
        if (staging.insertable(offered) <= 0) return 0;
        updateSnapshots(transaction);
        return staging.insert(offered) * DROPLETS_PER_MB;
    }

    @Override
    public long extract(FluidVariant resource, long maximum, TransactionContext transaction) {
        StoragePreconditions.notBlankNotNegative(resource, maximum);
        int amount = (int) Math.min(Integer.MAX_VALUE, maximum / DROPLETS_PER_MB);
        TaggedFluidStack requested =
                new TaggedFluidStack(resource.getFluid(), amount, resource.getComponentsPatch());
        if (staging.extractable(requested) <= 0) return 0;
        updateSnapshots(transaction);
        return staging.extract(requested).amount() * DROPLETS_PER_MB;
    }

    @Override
    public FluidVariant getResource() {
        TaggedFluidStack contents = staging.contents();
        return FluidVariant.of(contents.fluid(), contents.components());
    }

    @Override
    public boolean isResourceBlank() {
        return staging.contents().isEmpty();
    }

    @Override
    public long getAmount() {
        return staging.contents().amount() * DROPLETS_PER_MB;
    }

    @Override
    public long getCapacity() {
        return staging.capacity() * DROPLETS_PER_MB;
    }

    @Override
    protected TaggedFluidStaging.Saved createSnapshot() {
        return staging.save();
    }

    @Override
    protected void readSnapshot(TaggedFluidStaging.Saved saved) {
        staging.restore(saved);
    }

    @Override
    protected void onFinalCommit() {
        staging.commit();
    }
}
