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

import com.hbm.blocks.fluid.ClassicFluid;
import com.hbm.registration.Registrar;
import com.hbm.registration.RegistryHandle;
import com.leafia.blocks.fluid.CursedFiniteFluid;
import com.leafia.inventory.fluid.CursedFiniteFluidRegistry;
import com.leafia.inventory.fluid.CursedFluidDensities;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributeHandler;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

public final class CursedFabricFluidRegistration implements CursedFiniteFluidRegistry.Factory {
    private CursedFabricFluidRegistration() {}

    public static void initialize() {
        CursedFiniteFluidRegistry.install(
                new CursedFabricFluidRegistration(), ignored -> CursedFluidDensities.UNKNOWN);
    }

    @Override
    public RegistryHandle<? extends CursedFiniteFluid> register(
            String name, CursedFiniteFluid.Spec spec) {
        Identifier id = Identifier.parse(name);
        CursedFiniteFluid fluid =
                Registry.register(BuiltInRegistries.FLUID, id, new CursedFiniteFluid(spec));
        attributes(fluid, spec.density(), spec.viscosity(), spec.temperature(), spec.languageKey());
        return RegistryHandle.bound(id, fluid);
    }

    @Override
    public ClassicFluid.Pair registerClassic(
            String name,
            ClassicFluid.Spec spec,
            int viscosity,
            int temperature,
            String descriptionId) {
        ClassicFluid.Pair pair = Registrar.registerClassicFluid(name, spec);
        attributes(pair.source().get(), spec.density(), viscosity, temperature, descriptionId);
        attributes(pair.flowing().get(), spec.density(), viscosity, temperature, descriptionId);
        return pair;
    }

    private static void attributes(
            Fluid fluid, int density, int viscosity, int temperature, String key) {
        FluidVariantAttributes.register(
                fluid,
                new FluidVariantAttributeHandler() {
                    @Override
                    public Component getName(FluidVariant variant) {
                        return Component.translatable(key);
                    }

                    @Override
                    public int getTemperature(FluidVariant variant) {
                        return temperature;
                    }

                    @Override
                    public int getViscosity(FluidVariant variant, @Nullable Level level) {
                        return viscosity;
                    }

                    @Override
                    public boolean isLighterThanAir(FluidVariant variant) {
                        return density < 0;
                    }
                });
    }
}
