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
import com.leafia.blocks.fluid.CursedFiniteFluid;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public final class CursedFluidDensities {
    public static final int UNKNOWN = Integer.MAX_VALUE;
    private static final Map<Fluid, Integer> FOREIGN = new IdentityHashMap<>();

    private CursedFluidDensities() {}

    public static void register(Fluid fluid, int density) {
        if (density == UNKNOWN || fluid == Fluids.EMPTY)
            throw new IllegalArgumentException("Invalid explicit fluid density");
        Integer previous = FOREIGN.putIfAbsent(fluid, density);
        if (previous != null && previous != density)
            throw new IllegalStateException("Conflicting explicit foreign fluid density");
    }

    public static int of(Fluid fluid) {
        if (fluid instanceof CursedFiniteFluid finite) return finite.spec().density();
        if (fluid instanceof ClassicFluid classic) return classic.spec().density();
        if (fluid == Fluids.WATER || fluid == Fluids.FLOWING_WATER) return 1000;
        if (fluid == Fluids.LAVA || fluid == Fluids.FLOWING_LAVA) return 3000;
        Integer explicit = FOREIGN.get(fluid);
        return explicit != null ? explicit : CursedFiniteFluidRegistry.foreignDensity(fluid);
    }
}
