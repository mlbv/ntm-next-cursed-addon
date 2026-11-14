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

import com.hbm.platform.Caps;
import com.leafia.inventory.fluid.CursedTaggedFluidCapabilities;
import com.leafia.inventory.fluid.TaggedFluidTank;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.IBlockCapabilityProvider;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public final class CursedNeoForgeTaggedFluidFactory
        implements CursedTaggedFluidCapabilities.Factory {
    @Override
    public ResourceHandler<FluidResource> create(
            TaggedFluidTank tank, boolean input, boolean output, Predicate<Fluid> filter) {
        return new CursedNeoForgeTaggedFluidStorage(tank, input, output, filter);
    }

    @Override
    public int itemToTank(SimpleContainer item, TaggedFluidTank tank, Predicate<Fluid> filter) {
        var source = Caps.findFluidStore(item, 0);
        if (source == null) return 0;
        var destination = create(tank, true, false, filter);
        int transferred;
        try (var transaction = Transaction.openRoot()) {
            transferred =
                    ResourceHandlerUtil.move(
                            source,
                            destination,
                            resource -> filter.test(resource.getFluid()),
                            tank.capacity(),
                            transaction);
            if (transferred == 0) return 0;
            transaction.commit();
        }
        return transferred;
    }

    @Override
    public Component nativeName(Fluid fluid) {
        return FluidResource.of(fluid).getHoverName();
    }

    @Override
    public int nativeTemperatureCelsius(Fluid fluid) {
        return FluidResource.of(fluid).getFluidType().getTemperature() - 273;
    }

    @Override
    public boolean hasExtractable(ResourceHandler<FluidResource> store, Fluid fluid, int maximum) {
        try (var transaction = Transaction.openRoot()) {
            for (int index = 0; index < store.size(); index++) {
                var resource = store.getResource(index);
                if (resource.getFluid() == fluid
                        && store.extract(index, resource, maximum, transaction) > 0) return true;
            }
        }
        return false;
    }

    @Override
    public int move(
            ResourceHandler<FluidResource> source,
            ResourceHandler<FluidResource> destination,
            Fluid fluid,
            int maximum) {
        try (var transaction = Transaction.openRoot()) {
            int moved =
                    ResourceHandlerUtil.move(
                            source,
                            destination,
                            resource -> resource.getFluid() == fluid,
                            maximum,
                            transaction);
            transaction.commit();
            return moved;
        }
    }

    @Override
    public BlockCapability<ResourceHandler<FluidResource>, Direction> token() {
        return Capabilities.Fluid.BLOCK;
    }

    @Override
    public void registerProvider(
            Supplier<? extends Block> block,
            IBlockCapabilityProvider<ResourceHandler<FluidResource>, Direction> provider) {
        Caps.pendingBlocks.add(
                new Caps.BlockRegistration<>(
                        Capabilities.Fluid.BLOCK, (Supplier<? extends Block>) block, provider));
    }

    @Override
    public ResourceHandler<FluidResource> combine(ResourceHandler<FluidResource>... stores) {
        return new CombinedResourceHandler<>(stores);
    }

    @Override
    public ResourceHandler<FluidResource> readOnly(ResourceHandler<FluidResource> store) {
        return new CursedReadOnlyFluidStorage(store);
    }
}
