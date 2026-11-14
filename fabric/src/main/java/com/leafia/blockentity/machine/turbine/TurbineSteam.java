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

package com.leafia.blockentity.machine.turbine;

import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.NTMFluids;
import com.hbm.inventory.fluid.trait.CoolableTrait;
import com.leafia.inventory.fluid.CursedFluids;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

public final class TurbineSteam {
    private TurbineSteam() {}

    static Fluid fluid(int index) {
        return switch (index) {
            case 0 -> CursedFluids.deathsteam();
            case 1 -> NTMFluids.ULTRAHOTSTEAM;
            case 2 -> NTMFluids.SUPERHOTSTEAM;
            case 3 -> NTMFluids.HOTSTEAM;
            case 4 -> NTMFluids.STEAM;
            case 5 -> NTMFluids.SPENTSTEAM;
            default -> throw new IllegalArgumentException("Invalid turbine steam stage " + index);
        };
    }

    public static int index(@Nullable Fluid fluid) {
        for (int i = 0; i < 6; i++) if (fluid == fluid(i)) return i;
        return -1;
    }

    static @Nullable Fluid next(Fluid type, boolean decompress) {
        int index = index(type);
        return index < 0 || decompress && index == 5 ? null : decompress ? fluid(index + 1) : type;
    }

    static @Nullable CoolableTrait expansion(Fluid type) {
        return NTMFluidProperties.getTrait(type, CoolableTrait.class);
    }

    static double massEquivalent(Fluid type) {
        if (type == NTMFluids.SPENTSTEAM) return 1;
        var expansion = expansion(type);
        return expansion == null
                ? 0
                : massEquivalent(expansion.product())
                        * expansion.produced()
                        / (double) expansion.consumed();
    }

    static double stepWork(Fluid type) {
        var expansion = expansion(type);
        if (expansion == null) return 0;
        double efficiency = expansion.efficiency(CoolableTrait.Mode.TURBINE);
        if (efficiency == 0) efficiency = 1;
        return expansion.heat() * efficiency / (double) expansion.consumed();
    }

    static double remainingWork(Fluid type) {
        var expansion = expansion(type);
        return expansion == null
                ? 0
                : stepWork(type)
                        + remainingWork(expansion.product())
                                * expansion.produced()
                                / (double) expansion.consumed();
    }

    static double specificRemainingWork(Fluid type) {
        return remainingWork(type) / massEquivalent(type);
    }

    static double specificStageWork(Fluid type, boolean decompress, double partialExpansion) {
        double specific = specificRemainingWork(type);
        if (!decompress) return specific * partialExpansion;
        Fluid next = next(type, true);
        return next == null ? specific : Math.max(specific - specificRemainingWork(next), 0);
    }

    static double stageWork(Fluid type, boolean decompress, double partialExpansion) {
        return specificStageWork(type, decompress, partialExpansion) * 125;
    }

    static int inputAmount(Fluid type, boolean decompress) {
        if (!decompress) return 1;
        var expansion = expansion(type);
        return expansion == null ? 0 : expansion.consumed();
    }

    static int outputAmount(Fluid type, boolean decompress) {
        if (!decompress) return 1;
        var expansion = expansion(type);
        return expansion == null ? 0 : expansion.produced();
    }

    static double outputRatio(Fluid type, boolean decompress) {
        int input = inputAmount(type, decompress);
        return input <= 0 ? 0 : outputAmount(type, decompress) / (double) input;
    }

    static int capacity(Fluid type, int blades, int size) {
        int index = index(type);
        double buffer =
                Math.pow(10, index)
                        / Math.pow(4, index)
                        * blades
                        * Math.pow(8, (size - 1) / 2D)
                        * (4500D / NTMFluidProperties.get(CursedFluids.deathsteam()).temperature())
                        * 12D;
        if (type == NTMFluids.SPENTSTEAM) buffer /= 1000;
        return (int) Math.min((long) buffer, Integer.MAX_VALUE);
    }
}
