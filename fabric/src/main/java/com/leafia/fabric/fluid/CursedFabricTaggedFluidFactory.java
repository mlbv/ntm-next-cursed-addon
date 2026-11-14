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

import com.hbm.platform.Caps;
import com.leafia.inventory.fluid.CursedTaggedFluidCapabilities;
import com.leafia.inventory.fluid.TaggedFluidTank;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup.BlockApiProvider;
import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.FilteringStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

public final class CursedFabricTaggedFluidFactory implements CursedTaggedFluidCapabilities.Factory {
    @Override
    public Storage<FluidVariant> create(
            TaggedFluidTank tank, boolean input, boolean output, Predicate<Fluid> filter) {
        return new CursedFabricTaggedFluidStorage(tank, input, output, filter);
    }

    @Override
    public int itemToTank(SimpleContainer item, TaggedFluidTank tank, Predicate<Fluid> filter) {
        var source = Caps.findFluidStore(item, 0);
        if (source == null) return 0;
        var destination = create(tank, true, false, filter);
        long transferred;
        try (var transaction = Transaction.openOuter()) {
            transferred =
                    StorageUtil.move(
                            source,
                            destination,
                            variant -> filter.test(variant.getFluid()),
                            (long) tank.capacity() * 81,
                            transaction);
            if (transferred == 0) return 0;
            transaction.commit();
        }
        if (transferred % 81 != 0)
            throw new IllegalStateException("Tagged item transfer accepted a partial millibucket");
        return Math.toIntExact(transferred / 81);
    }

    @Override
    public Component nativeName(Fluid fluid) {
        return FluidVariantAttributes.getName(FluidVariant.of(fluid));
    }

    @Override
    public int nativeTemperatureCelsius(Fluid fluid) {
        return FluidVariantAttributes.getTemperature(FluidVariant.of(fluid)) - 273;
    }

    @Override
    public boolean hasExtractable(Storage<FluidVariant> store, Fluid fluid, int maximum) {
        for (var view : store.nonEmptyViews())
            if (view.getResource().getFluid() == fluid
                    && StorageUtil.simulateExtract(view, view.getResource(), maximum * 81L, null)
                            >= 81) return true;
        return false;
    }

    @Override
    public int move(
            Storage<FluidVariant> source,
            Storage<FluidVariant> destination,
            Fluid fluid,
            int maximum) {
        long moved;
        try (var transaction = Transaction.openOuter()) {
            moved =
                    StorageUtil.move(
                            source,
                            destination,
                            variant -> variant.getFluid() == fluid,
                            maximum * 81L,
                            transaction);
            if (moved % 81 != 0)
                throw new IllegalStateException(
                        "FF native bridge accepted a fractional millibucket");
            transaction.commit();
        }
        return Math.toIntExact(moved / 81);
    }

    @Override
    public BlockApiLookup<Storage<FluidVariant>, Direction> token() {
        return FluidStorage.SIDED;
    }

    @Override
    public void registerProvider(
            Supplier<? extends Block> block,
            BlockApiProvider<Storage<FluidVariant>, Direction> provider) {
        Caps.pendingBlocks.add(
                new Caps.BlockRegistration<>(
                        FluidStorage.SIDED, (Supplier<? extends Block>) block, provider));
    }

    @Override
    public Storage<FluidVariant> combine(Storage<FluidVariant>... stores) {
        return new CombinedStorage<>(List.of(stores));
    }

    @Override
    public Storage<FluidVariant> readOnly(Storage<FluidVariant> store) {
        return FilteringStorage.readOnlyOf(store);
    }
}
