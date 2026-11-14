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

package com.leafia.blockentity.machine.lftr;

import com.leafia.inventory.fluid.LftrFluidData;
import com.leafia.inventory.fluid.TaggedFluidStack;
import com.leafia.inventory.fluid.TaggedFluidTank;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;

public final class MSRReactions {
    private MSRReactions() {}

    public static void decay(TaggedFluidTank tank) {
        TaggedFluidStack stack = tank.contents();
        if (stack.isEmpty()) return;
        Map<String, Double> mixture = new LinkedHashMap<>(LftrFluidData.mixture(stack.data()));
        double buckets = stack.amount() / 1000D;
        for (String name : new ArrayList<>(mixture.keySet())) {
            double concentration = mixture.getOrDefault(name, 0D);
            MSRFuel fuel = MSRFuel.named(name);
            if (concentration <= 0 || fuel == null || fuel.decayProduct == null) continue;
            double converted = fuel.decayRate * concentration * buckets * 0.05;
            add(mixture, fuel.decayProduct, converted);
            consume(mixture, name, concentration - converted);
        }
        tank.replace(stack.withData(LftrFluidData.withMixture(stack.data(), mixture)));
    }

    public static void react(
            TaggedFluidTank tank,
            TaggedFluidTank target,
            double ownBaseTemperature,
            double restriction,
            double targetRestriction,
            double distance,
            double multiplier) {
        if (distance <= 0)
            throw new IllegalArgumentException("LFTR reaction distance must be positive");
        TaggedFluidStack own = tank.contents(), other = target.contents();
        if (own.isEmpty()) return;
        CompoundTag data = own.data();
        double desiredHeat = 0;
        double buckets = other.amount() / 2000D + own.amount() / 2000D;
        multiplier *= (1 - Math.max(restriction, targetRestriction));
        multiplier /= distance / 2;
        if (!other.isEmpty()) {
            Map<String, Double> mixture = new LinkedHashMap<>(LftrFluidData.mixture(data));
            for (String name : new ArrayList<>(mixture.keySet())) {
                double concentration = mixture.getOrDefault(name, 0D);
                MSRFuel fuel = MSRFuel.named(name);
                if (concentration <= 0 || fuel == null) continue;
                double added =
                        fuel.function(LftrFluidData.heat(other.data()) + ownBaseTemperature)
                                * concentration
                                * buckets
                                * multiplier;
                desiredHeat += added;
                if (fuel.byproduct != null) {
                    double converted = added / fuel.life;
                    add(mixture, fuel.byproduct, converted);
                    consume(mixture, name, concentration - converted);
                }
            }
            data = LftrFluidData.withMixture(data, mixture);
        }
        double heat = LftrFluidData.heat(data), difference = desiredHeat - heat;
        heat += Math.pow(Math.abs(difference), 0.2) * Math.signum(difference);
        tank.replace(own.withData(LftrFluidData.withHeat(data, heat)));
    }

    private static void add(Map<String, Double> mixture, String name, double amount) {
        mixture.put(name, mixture.getOrDefault(name, 0D) + amount);
    }

    private static void consume(Map<String, Double> mixture, String name, double remaining) {
        if (remaining <= 0) mixture.remove(name);
        else mixture.put(name, remaining);
    }
}
