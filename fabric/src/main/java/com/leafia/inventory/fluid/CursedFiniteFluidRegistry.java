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

import com.hbm.blocks.fluid.ClassicFluid;
import com.hbm.registration.RegistryHandle;
import com.leafia.blocks.fluid.CursedFiniteFluid;
import java.util.function.ToIntFunction;
import net.minecraft.world.level.material.Fluid;

public final class CursedFiniteFluidRegistry {
    public interface Factory {
        RegistryHandle<? extends CursedFiniteFluid> register(
                String name, CursedFiniteFluid.Spec spec);

        ClassicFluid.Pair registerClassic(
                String name,
                ClassicFluid.Spec spec,
                int viscosity,
                int temperature,
                String descriptionId);
    }

    private static Factory factory;
    private static ToIntFunction<Fluid> foreignDensity;

    private CursedFiniteFluidRegistry() {}

    public static void install(Factory value, ToIntFunction<Fluid> density) {
        if (factory != null)
            throw new IllegalStateException("Cursed world-fluid registrar is already installed");
        factory = value;
        foreignDensity = density;
    }

    public static RegistryHandle<? extends CursedFiniteFluid> register(
            String name, CursedFiniteFluid.Spec spec) {
        return factory.register(name, spec);
    }

    public static ClassicFluid.Pair registerClassic(
            String name,
            ClassicFluid.Spec spec,
            int viscosity,
            int temperature,
            String descriptionId) {
        return factory.registerClassic(name, spec, viscosity, temperature, descriptionId);
    }

    static int foreignDensity(Fluid fluid) {
        return foreignDensity.applyAsInt(fluid);
    }
}
