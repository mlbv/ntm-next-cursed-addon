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

package com.leafia.blockentity.machine;

import com.google.common.math.LongMath;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.trait.HeatableTrait;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

public record HPBoilerPlan(
        Fluid output, int compression, int inputAmount, int outputAmount, int heatRequired) {
    public static final int MAX_COMPRESSION = 99, RESERVE_BATCHES = 64000;

    public int inputCapacity() {
        return Math.multiplyExact(RESERVE_BATCHES, inputAmount);
    }

    public int outputCapacity() {
        return Math.multiplyExact(RESERVE_BATCHES, outputAmount);
    }

    public static @Nullable HPBoilerPlan resolve(Fluid input, int requested) {
        if (input == Fluids.EMPTY || requested < 1 || requested > MAX_COMPRESSION) return null;
        Fluid current = NTMFluidProperties.kindOf(input), output = Fluids.EMPTY;
        int compression = 0;
        long inputAmount = 0, outputAmount = 0, heat = 0;
        for (int stepIndex = 0; stepIndex < requested; stepIndex++) {
            var trait = NTMFluidProperties.getTrait(current, HeatableTrait.class);
            if (trait == null || trait.efficiency(HeatableTrait.Mode.BOILER) <= 0) break;
            var step = trait.first();
            var produced = step.product();
            if (produced == Fluids.EMPTY) break;
            if (step.consumed() <= 0 || step.produced() <= 0 || step.heat() <= 0)
                throw new IllegalStateException(
                        "Invalid high-pressure boiler heating step for " + current);
            if (compression == 0) {
                inputAmount = step.consumed();
                outputAmount = step.produced();
                heat = step.heat();
            } else {
                long divisor = LongMath.gcd(outputAmount, step.consumed()),
                        prefix = step.consumed() / divisor,
                        suffix = outputAmount / divisor;
                inputAmount = Math.multiplyExact(inputAmount, prefix);
                outputAmount = Math.multiplyExact(step.produced(), suffix);
                heat =
                        Math.addExact(
                                Math.multiplyExact(heat, prefix),
                                Math.multiplyExact(step.heat(), suffix));
            }
            compression++;
            output = current = produced;
        }
        if (compression == 0) return null;
        heat = (long) (heat / Math.pow(1.5, compression - 1));
        if (heat <= 0) return null;
        long divisor = LongMath.gcd(LongMath.gcd(inputAmount, outputAmount), heat);
        inputAmount /= divisor;
        outputAmount /= divisor;
        heat /= divisor;
        if (inputAmount > Integer.MAX_VALUE / RESERVE_BATCHES
                || outputAmount > Integer.MAX_VALUE / RESERVE_BATCHES
                || heat > Integer.MAX_VALUE) return null;
        return new HPBoilerPlan(
                output, compression, (int) inputAmount, (int) outputAmount, (int) heat);
    }
}
