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

import com.hbm.blocks.fluid.ClassicFluid;
import com.hbm.blocks.fluid.NeoForgeClassicFluid;
import com.hbm.registration.RegistryHandle;
import com.leafia.Cursed;
import com.leafia.blocks.fluid.CursedFiniteFluid;
import com.leafia.inventory.fluid.CursedFiniteFluidRegistry;
import com.leafia.items.CursedItems;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.transfer.fluid.BucketResourceHandler;

public final class CursedNeoForgeFluidRegistration implements CursedFiniteFluidRegistry.Factory {
    private static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(Registries.FLUID, Cursed.MOD_ID);
    private static final DeferredRegister<FluidType> TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, Cursed.MOD_ID);

    private CursedNeoForgeFluidRegistration() {}

    public static void initialize(IEventBus bus) {
        FLUIDS.register(bus);
        TYPES.register(bus);
        CursedFiniteFluidRegistry.install(
                new CursedNeoForgeFluidRegistration(), fluid -> fluid.getFluidType().getDensity());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (var bucket : CursedItems.PLACED_FLUID_BUCKETS)
            event.registerItem(
                    Capabilities.Fluid.ITEM,
                    (stack, access) -> new BucketResourceHandler(access),
                    bucket.get());
    }

    @Override
    public RegistryHandle<? extends CursedFiniteFluid> register(
            String name, CursedFiniteFluid.Spec spec) {
        Identifier id = Identifier.parse(name);
        var type =
                TYPES.register(
                        id.getPath(),
                        () ->
                                new CursedFluidType(
                                        spec.physics(),
                                        spec.density(),
                                        spec.viscosity(),
                                        spec.temperature(),
                                        spec.languageKey()));
        var fluid = FLUIDS.register(id.getPath(), () -> new NativeFinite(spec, type));
        return RegistryHandle.of(id, fluid);
    }

    @Override
    public ClassicFluid.Pair registerClassic(
            String name,
            ClassicFluid.Spec spec,
            int viscosity,
            int temperature,
            String descriptionId) {
        Identifier id = Identifier.parse(name);
        Identifier flowingId = id.withPrefix("flowing_");
        DeferredHolder<Fluid, Fluid> source = DeferredHolder.create(Registries.FLUID, id);
        DeferredHolder<Fluid, Fluid> flowing = DeferredHolder.create(Registries.FLUID, flowingId);
        var type =
                TYPES.register(
                        id.getPath(),
                        () ->
                                new CursedFluidType(
                                        spec.physics(),
                                        spec.density(),
                                        viscosity,
                                        temperature,
                                        descriptionId));
        var still =
                FLUIDS.register(
                        id.getPath(),
                        () -> new NeoForgeClassicFluid.Source(spec, source, flowing, type));
        var flow =
                FLUIDS.register(
                        flowingId.getPath(),
                        () -> new NeoForgeClassicFluid.Flowing(spec, source, flowing, type));
        return new ClassicFluid.Pair(
                RegistryHandle.of(id, still), RegistryHandle.of(flowingId, flow));
    }

    private static final class NativeFinite extends CursedFiniteFluid {
        private final Supplier<? extends FluidType> type;

        private NativeFinite(Spec spec, Supplier<? extends FluidType> type) {
            super(spec);
            this.type = type;
        }

        @Override
        public FluidType getFluidType() {
            return type.get();
        }
    }
}
