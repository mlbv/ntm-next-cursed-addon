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

package com.leafia.inventory.fluid;

import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.IBlockCapabilityProvider;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

public final class CursedTaggedFluidCapabilities {
    public interface Factory {
        ResourceHandler<FluidResource> create(
                TaggedFluidTank tank, boolean input, boolean output, Predicate<Fluid> filter);

        BlockCapability<ResourceHandler<FluidResource>, Direction> token();

        void registerProvider(
                Supplier<? extends Block> block,
                IBlockCapabilityProvider<ResourceHandler<FluidResource>, Direction> provider);

        Component nativeName(Fluid fluid);

        int nativeTemperatureCelsius(Fluid fluid);

        ResourceHandler<FluidResource> combine(ResourceHandler<FluidResource>... stores);

        boolean hasExtractable(ResourceHandler<FluidResource> store, Fluid fluid, int maximum);

        int move(
                ResourceHandler<FluidResource> source,
                ResourceHandler<FluidResource> destination,
                Fluid fluid,
                int maximum);

        ResourceHandler<FluidResource> readOnly(ResourceHandler<FluidResource> store);

        int itemToTank(SimpleContainer item, TaggedFluidTank tank, Predicate<Fluid> filter);
    }

    private static Factory factory;

    private CursedTaggedFluidCapabilities() {}

    public static void install(Factory value) {
        if (factory != null)
            throw new IllegalStateException(
                    "Cursed tagged fluid capabilities are already installed");
        factory = value;
    }

    public static ResourceHandler<FluidResource> create(
            TaggedFluidTank tank, boolean input, boolean output, Predicate<Fluid> filter) {
        return factory.create(tank, input, output, filter);
    }

    public static BlockCapability<ResourceHandler<FluidResource>, Direction> token() {
        return factory.token();
    }

    public static void registerProvider(
            Supplier<? extends Block> block,
            IBlockCapabilityProvider<ResourceHandler<FluidResource>, Direction> provider) {
        factory.registerProvider(block, provider);
    }

    public static Component nativeName(Fluid fluid) {
        return factory.nativeName(fluid);
    }

    public static int nativeTemperatureCelsius(Fluid fluid) {
        return factory.nativeTemperatureCelsius(fluid);
    }

    public static ResourceHandler<FluidResource> combine(ResourceHandler<FluidResource>... stores) {
        return factory.combine(stores);
    }

    public static ResourceHandler<FluidResource> readOnly(ResourceHandler<FluidResource> store) {
        return factory.readOnly(store);
    }

    public static boolean hasExtractable(
            ResourceHandler<FluidResource> store, Fluid fluid, int maximum) {
        return factory.hasExtractable(store, fluid, maximum);
    }

    public static int move(
            ResourceHandler<FluidResource> source,
            ResourceHandler<FluidResource> destination,
            Fluid fluid,
            int maximum) {
        return maximum <= 0 ? 0 : factory.move(source, destination, fluid, maximum);
    }

    public static int itemToTank(
            SimpleContainer item, TaggedFluidTank tank, Predicate<Fluid> filter) {
        return factory.itemToTank(item, tank, filter);
    }
}
