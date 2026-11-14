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

package com.leafia.blockentity.machine.ams;

public final class AMSPhysics {
    public static final int DRIVER_MAX_HEAT = 2500;
    public static final int BASE_MAX_HEAT = 5000;
    public static final long BASE_MAX_POWER = 1_000_000_000_000_000L;

    private AMSPhysics() {}

    public static float gauss(float amplitude, float normalizedHeat) {
        return (float)
                ((1 / Math.sqrt(amplitude * Math.PI))
                        * Math.pow(Math.E, -Math.pow(normalizedHeat, 2) / 0.10));
    }

    public static int driverEfficiency(long power, int heat, long maximum) {
        if (power <= 0) return 0;
        float amplitude = power;
        float centered = heat - DRIVER_MAX_HEAT / 2;
        float effect =
                (float)
                        (gauss(1 / amplitude, centered / DRIVER_MAX_HEAT)
                                * Math.sqrt(Math.PI * 2)
                                / (Math.sqrt(2) * Math.sqrt(maximum)));
        return Math.round(effect * 100);
    }

    public static long driverConsumption(long power) {
        return (long) Math.ceil(power * 0.025);
    }

    public static int driverHeat(
            int heat, int efficiency, int threshold, int coolingRate, boolean enoughCoolant) {
        if (!enoughCoolant) return Math.addExact(heat, efficiency);
        if (heat <= threshold)
            heat =
                    efficiency > 0
                            ? Math.addExact(heat, efficiency)
                            : Math.max(0, heat - coolingRate);
        if (heat > threshold) heat = Math.max(threshold, heat - coolingRate);
        return heat;
    }

    public static int field(int east, int west, int south, int north) {
        return Math.round(
                (float) (east + west + south + north)
                        * (east * 25 + west * 25 + south * 25 + north * 25)
                        / 40000);
    }

    public static int averageColor(int first, int second) {
        int red = (((first >>> 16) & 255) + ((second >>> 16) & 255)) / 2;
        int green = (((first >>> 8) & 255) + ((second >>> 8) & 255)) / 2;
        int blue = ((first & 255) + (second & 255)) / 2;
        return red << 16 | green << 8 | blue;
    }

    public static long generation(
            long basePower,
            float catalystModifier,
            int heat,
            int firstFuelPower,
            int secondFuelPower) {
        float normalized = (heat - BASE_MAX_HEAT / 2) / (float) BASE_MAX_HEAT;
        double generated =
                (basePower * catalystModifier * gauss(1, normalized))
                        / 1000
                        * firstFuelPower
                        * secondFuelPower;
        if (!Double.isFinite(generated) || generated < 0)
            throw new IllegalArgumentException("Invalid AMS generation");
        return generated >= BASE_MAX_POWER ? BASE_MAX_POWER : (long) generated;
    }

    public static int reactionHeat(int coreHeatBase, float catalystModifier, int field) {
        if (field <= 0) throw new IllegalArgumentException("AMS reaction requires containment");
        double produced = (coreHeatBase * catalystModifier) / (field / 100F);
        if (!Double.isFinite(produced) || produced < 0 || produced > Integer.MAX_VALUE)
            throw new IllegalArgumentException("Invalid AMS reaction heat");
        return (int) produced;
    }

    public static long addPower(long stored, long generated) {
        if (stored < 0 || stored > BASE_MAX_POWER || generated < 0)
            throw new IllegalArgumentException("Invalid AMS power");
        return generated >= BASE_MAX_POWER - stored ? BASE_MAX_POWER : stored + generated;
    }

    public static double coreScale(int firstFuel, int secondFuel) {
        return .5D + (firstFuel / 8000D + secondFuel / 8000D) * 2.25D;
    }

    public static int explosionRadius(int firstFuel, int secondFuel) {
        return (int) (50 + (firstFuel + secondFuel) / 16000D * 150);
    }
}
