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

import java.util.Arrays;

public final class APRPhysics {
    public static final int MIN_RADIUS = 6, MAX_RADIUS = 32, MAX_DAMAGE = 600;

    private APRPhysics() {}

    static int[] radii(int[] requested) {
        if (requested.length > (MAX_RADIUS - MIN_RADIUS) / 4 + 1)
            throw new IllegalArgumentException("Too many APR chambers");
        int[] sorted = requested.clone();
        Arrays.sort(sorted);
        int previous = MIN_RADIUS - 4;
        for (int radius : sorted) {
            if (radius < MIN_RADIUS || radius > MAX_RADIUS || radius - previous <= 3)
                throw new IllegalArgumentException(
                        "Invalid APR chamber radius or spacing: " + radius);
            previous = radius;
        }
        return sorted;
    }

    static int capacity(int radius) {
        return Math.multiplyExact(radius, 50_000);
    }

    static int availableCycles(
            int inputBatch,
            int outputBatch,
            int inputAmount,
            int outputAmount,
            int outputCapacity) {
        return Math.min(inputAmount / inputBatch, (outputCapacity - outputAmount) / outputBatch);
    }

    static double coolantEnergy(double heatDifference) {
        return Math.pow(heatDifference, .75);
    }

    static double chamberEnergy(double totalHeatDifference) {
        return Math.pow(totalHeatDifference, .65);
    }

    static double energyFor(double energy, int amount) {
        return amount * energy / 1000;
    }

    static double rotationAfterEnergy(double rps, int particleCapacity, double energy) {
        double ratio = Math.min((rps - 30) / (110 - 30), 1);
        double negativeFeedback = 1 - ratio * .85;
        return rps + energy / 1600 / Math.pow(particleCapacity / 30000D, .75) * negativeFeedback;
    }

    static int availableParticleFraction(int amount, double particles, int particleCapacity) {
        return (int) (amount * (particles / particleCapacity));
    }

    static double blanketAfterEnergy(double temperature, double energy) {
        double ratio = (temperature - 20) / (8192 - 20);
        return temperature + energy / 100 * (1 - ratio * .5);
    }

    static double blanketAfterTick(double temperature) {
        return (temperature - 20) * .998 + 20;
    }

    static double hullAfterBlankets(double temperature, double highestBlanket) {
        return temperature + (highestBlanket - temperature) * .05;
    }

    static double hullAfterCoolant(double temperature, int consumed, int capacity) {
        double fraction = consumed / (double) capacity;
        return (temperature - 20) * (1 - Math.pow(Math.max(fraction, 0), .25) * .65) + 20;
    }

    static double rotationAfterTick(double rps, int particleCapacity) {
        return rps * Math.pow(.99, 1 / (particleCapacity / 30000D));
    }

    static double controlAfterTick(double control, double desired) {
        return Math.abs(desired - control) < 20D / 20
                ? desired
                : control + Math.signum(desired - control) * (20D / 20);
    }

    static long power(double rps, int particleCapacity) {
        return (long) (rps * particleCapacity * 100 / 3 / 20 / 5);
    }
}
