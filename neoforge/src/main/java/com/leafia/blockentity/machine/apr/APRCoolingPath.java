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

package com.leafia.blockentity.machine.apr;

import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.trait.CoolableTrait;
import com.leafia.inventory.fluid.trait.FT_APRCoolable;
import com.leafia.inventory.fluid.trait.FT_APRCoolant;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

final class APRCoolingPath {
    record Result(
            Fluid output,
            long inputBatch,
            long outputBatch,
            double heatDifference,
            double energy) {}

    private APRCoolingPath() {}

    static @Nullable Result coolant(@Nullable Fluid input) {
        FT_APRCoolant trait = NTMFluidProperties.getTrait(input, FT_APRCoolant.class);
        if (trait == null) return null;
        double difference = heatDifference(input, trait.conversion);
        quantities(input, trait.in, trait.out);
        return new Result(
                trait.conversion,
                trait.in,
                trait.out,
                difference,
                APRPhysics.coolantEnergy(difference));
    }

    static @Nullable Result chamber(@Nullable Fluid input) {
        if (input == null) return null;
        Fluid current = input;
        long inputBatch = 1, outputBatch = 1;
        double difference = 0;
        var seen = new ReferenceOpenHashSet<Fluid>();
        while (true) {
            Fluid next;
            int consumed, produced;
            FT_APRCoolant coolant = NTMFluidProperties.getTrait(current, FT_APRCoolant.class);
            if (coolant != null) {
                next = coolant.conversion;
                consumed = coolant.in;
                produced = coolant.out;
            } else {
                FT_APRCoolable apr = NTMFluidProperties.getTrait(current, FT_APRCoolable.class);
                if (apr != null) {
                    next = apr.conversion;
                    consumed = apr.in;
                    produced = apr.out;
                } else {
                    CoolableTrait nativeCooling =
                            NTMFluidProperties.getTrait(current, CoolableTrait.class);
                    if (nativeCooling == null) break;
                    next = nativeCooling.product();
                    consumed = nativeCooling.consumed();
                    produced = nativeCooling.produced();
                }
            }
            if (!seen.add(current))
                throw new IllegalArgumentException(
                        "Cyclic APR cooling path at " + BuiltInRegistries.FLUID.getKey(current));
            quantities(current, consumed, produced);
            inputBatch = Math.multiplyExact(inputBatch, consumed);
            outputBatch = Math.multiplyExact(outputBatch, produced);
            difference += heatDifference(current, next);
            current = next;
        }
        return seen.isEmpty()
                ? null
                : new Result(
                        current,
                        inputBatch,
                        outputBatch,
                        difference,
                        APRPhysics.chamberEnergy(difference));
    }

    private static double heatDifference(Fluid input, Fluid output) {
        double difference =
                (double) NTMFluidProperties.get(input).temperature()
                        - NTMFluidProperties.get(output).temperature();
        if (difference < 0)
            throw new IllegalArgumentException(
                    "APR cooling path heats "
                            + BuiltInRegistries.FLUID.getKey(input)
                            + " to "
                            + BuiltInRegistries.FLUID.getKey(output));
        return difference;
    }

    private static void quantities(Fluid fluid, int input, int output) {
        if (input <= 0 || output <= 0)
            throw new IllegalArgumentException(
                    "Nonpositive APR cooling quantities for "
                            + BuiltInRegistries.FLUID.getKey(fluid));
    }
}
