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

package com.leafia.neoforge.fluid;

import com.leafia.inventory.fluid.TaggedFluidStack;
import com.leafia.inventory.fluid.TaggedFluidStaging;
import com.leafia.inventory.fluid.TaggedFluidTank;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public final class CursedNeoForgeTaggedFluidStorage
        extends SnapshotJournal<TaggedFluidStaging.Saved>
        implements ResourceHandler<FluidResource> {
    private final TaggedFluidStaging staging;

    public CursedNeoForgeTaggedFluidStorage(
            TaggedFluidTank tank, boolean input, boolean output, Predicate<Fluid> filter) {
        staging = new TaggedFluidStaging(tank, input, output, filter);
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public FluidResource getResource(int index) {
        Objects.checkIndex(index, 1);
        TaggedFluidStack contents = staging.contents();
        return FluidResource.of(contents.fluid(), contents.components());
    }

    @Override
    public long getAmountAsLong(int index) {
        Objects.checkIndex(index, 1);
        return staging.contents().amount();
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        Objects.checkIndex(index, 1);
        return resource.isEmpty() || staging.accepts(resource.getFluid()) ? staging.capacity() : 0;
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        Objects.checkIndex(index, 1);
        return !resource.isEmpty() && staging.accepts(resource.getFluid());
    }

    @Override
    public int insert(
            int index, FluidResource resource, int amount, TransactionContext transaction) {
        Objects.checkIndex(index, 1);
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        TaggedFluidStack offered =
                new TaggedFluidStack(resource.getFluid(), amount, resource.getComponentsPatch());
        if (staging.insertable(offered) <= 0) return 0;
        updateSnapshots(transaction);
        return staging.insert(offered);
    }

    @Override
    public int extract(
            int index, FluidResource resource, int amount, TransactionContext transaction) {
        Objects.checkIndex(index, 1);
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        TaggedFluidStack requested =
                new TaggedFluidStack(resource.getFluid(), amount, resource.getComponentsPatch());
        if (staging.extractable(requested) <= 0) return 0;
        updateSnapshots(transaction);
        return staging.extract(requested).amount();
    }

    @Override
    protected TaggedFluidStaging.Saved createSnapshot() {
        return staging.save();
    }

    @Override
    protected void revertToSnapshot(TaggedFluidStaging.Saved saved) {
        staging.restore(saved);
    }

    @Override
    protected void onRootCommit(TaggedFluidStaging.Saved original) {
        staging.commit();
    }
}
