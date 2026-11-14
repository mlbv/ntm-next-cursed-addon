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

package com.leafia.blockentity.machine.dfc;

import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.trait.HeatableTrait;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

final class DfcHeatingChain {
    record Result(Fluid output, int compression, long inputBatch, long outputBatch) {}

    private DfcHeatingChain() {}

    private static HeatableTrait.@Nullable Step firstStep(Fluid input) {
        HeatableTrait trait = NTMFluidProperties.getTrait(input, HeatableTrait.class);
        return trait == null ? null : trait.first();
    }

    static @Nullable Result resolve(Fluid input, int requested) {
        if (requested <= 0)
            throw new IllegalArgumentException("Nonpositive DFC exchanger compression");
        Fluid current = input;
        long consumed = 1;
        long produced = 1;
        int steps = 0;
        var seen = new ReferenceOpenHashSet<Fluid>();
        while (steps < requested) {
            var step = firstStep(current);
            if (step == null) break;
            if (!seen.add(current))
                throw new IllegalArgumentException(
                        "Cyclic DFC heating chain at " + BuiltInRegistries.FLUID.getKey(current));
            Fluid next = step.product();
            if (step.consumed() <= 0 || step.produced() <= 0)
                throw new IllegalArgumentException(
                        "Nonpositive DFC heating ratio at "
                                + BuiltInRegistries.FLUID.getKey(current));
            long common = gcd(produced, step.consumed());
            consumed = Math.multiplyExact(consumed, step.consumed() / common);
            produced = Math.multiplyExact(step.produced(), produced / common);
            current = next;
            steps++;
        }
        return steps == 0 ? null : new Result(current, steps, consumed, produced);
    }

    static long affordableBatches(
            double coreTemperature,
            int inputTemperature,
            int outputTemperature,
            int requestedInput,
            int inputAvailable,
            int outputSpace,
            long inputBatch,
            long outputBatch) {
        if (!Double.isFinite(coreTemperature))
            throw new IllegalArgumentException("Non-finite DFC core temperature");
        long heatRise = (long) outputTemperature - inputTemperature;
        if (heatRise <= 0 || coreTemperature <= outputTemperature) return 0;
        double thermalInput = (coreTemperature - outputTemperature) / heatRise * 1000;
        long batches = Math.min(requestedInput, (long) thermalInput) / inputBatch;
        return batches * inputBatch <= inputAvailable && batches <= outputSpace / outputBatch
                ? batches
                : 0;
    }

    static double temperatureAfter(
            double temperature, long drained, int inputTemperature, int outputTemperature) {
        return Math.max(
                temperature - drained * ((long) outputTemperature - inputTemperature) / 1000D / 20D,
                0);
    }

    private static long gcd(long first, long second) {
        while (second != 0) {
            long remainder = first % second;
            first = second;
            second = remainder;
        }
        return first;
    }
}
