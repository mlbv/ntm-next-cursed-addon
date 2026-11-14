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
import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup.BlockApiProvider;
import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

public final class CursedTaggedFluidCapabilities {
    public interface Factory {
        Storage<FluidVariant> create(
                TaggedFluidTank tank, boolean input, boolean output, Predicate<Fluid> filter);

        BlockApiLookup<Storage<FluidVariant>, Direction> token();

        void registerProvider(
                Supplier<? extends Block> block,
                BlockApiProvider<Storage<FluidVariant>, Direction> provider);

        Component nativeName(Fluid fluid);

        int nativeTemperatureCelsius(Fluid fluid);

        Storage<FluidVariant> combine(Storage<FluidVariant>... stores);

        boolean hasExtractable(Storage<FluidVariant> store, Fluid fluid, int maximum);

        int move(
                Storage<FluidVariant> source,
                Storage<FluidVariant> destination,
                Fluid fluid,
                int maximum);

        Storage<FluidVariant> readOnly(Storage<FluidVariant> store);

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

    public static Storage<FluidVariant> create(
            TaggedFluidTank tank, boolean input, boolean output, Predicate<Fluid> filter) {
        return factory.create(tank, input, output, filter);
    }

    public static BlockApiLookup<Storage<FluidVariant>, Direction> token() {
        return factory.token();
    }

    public static void registerProvider(
            Supplier<? extends Block> block,
            BlockApiProvider<Storage<FluidVariant>, Direction> provider) {
        factory.registerProvider(block, provider);
    }

    public static Component nativeName(Fluid fluid) {
        return factory.nativeName(fluid);
    }

    public static int nativeTemperatureCelsius(Fluid fluid) {
        return factory.nativeTemperatureCelsius(fluid);
    }

    public static Storage<FluidVariant> combine(Storage<FluidVariant>... stores) {
        return factory.combine(stores);
    }

    public static Storage<FluidVariant> readOnly(Storage<FluidVariant> store) {
        return factory.readOnly(store);
    }

    public static boolean hasExtractable(Storage<FluidVariant> store, Fluid fluid, int maximum) {
        return factory.hasExtractable(store, fluid, maximum);
    }

    public static int move(
            Storage<FluidVariant> source,
            Storage<FluidVariant> destination,
            Fluid fluid,
            int maximum) {
        return maximum <= 0 ? 0 : factory.move(source, destination, fluid, maximum);
    }

    public static int itemToTank(
            SimpleContainer item, TaggedFluidTank tank, Predicate<Fluid> filter) {
        return factory.itemToTank(item, tank, filter);
    }
}
