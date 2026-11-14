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

final class TurbineRotorMath {
    static final double TWO_PI = Math.PI * 2D;
    static final double GEAR_SCALE = .05D;

    private TurbineRotorMath() {}

    static int overdriveBoost(int level) {
        return switch (level) {
            case 1 -> 10;
            case 2 -> 25;
            case 3 -> 40;
            default -> 0;
        };
    }

    static double radius(int size) {
        return Math.max(size, 2) * .35D;
    }

    static double inletWhirl(double specificWork, double coefficient) {
        return specificWork <= 0 ? 0 : Math.sqrt(2 * Math.max(specificWork, 0)) * coefficient;
    }

    static double generatorTorque(double omega, double load, double limit) {
        return Math.min(Math.max(load * omega, -limit), limit);
    }

    static double frictionTorque(double rps, double coulomb, double epsilon, double viscous) {
        return coulomb * Math.tanh(rps / epsilon) + viscous * rps;
    }

    static double windageTorque(double rps, double windage) {
        return windage * rps * Math.abs(rps);
    }

    private static double netTorque(
            double rps,
            double intercept,
            double slope,
            double load,
            double limit,
            double coulomb,
            double epsilon,
            double viscous,
            double windage) {
        double omega = rps * TWO_PI;
        return intercept
                - slope * omega
                - generatorTorque(omega, load, limit)
                - frictionTorque(rps, coulomb, epsilon, viscous)
                - windageTorque(rps, windage);
    }

    static double equilibrium(
            double intercept,
            double slope,
            double load,
            double limit,
            double coulomb,
            double epsilon,
            double viscous,
            double windage) {
        if (netTorque(0, intercept, slope, load, limit, coulomb, epsilon, viscous, windage) <= 0)
            return 0;
        double linearNoLoad = 0;
        if (slope > 1e-6D) linearNoLoad = intercept / (slope * TWO_PI);
        double low = 0, high = Math.max(linearNoLoad, 1);
        double highTorque =
                netTorque(high, intercept, slope, load, limit, coulomb, epsilon, viscous, windage);
        while (highTorque > 0 && high < 1e6D) {
            low = high;
            high *= 2;
            highTorque =
                    netTorque(
                            high, intercept, slope, load, limit, coulomb, epsilon, viscous,
                            windage);
        }
        if (highTorque > 0) return high;
        for (int i = 0; i < 48; i++) {
            double middle = (low + high) / 2;
            if (netTorque(middle, intercept, slope, load, limit, coulomb, epsilon, viscous, windage)
                    > 0) low = middle;
            else high = middle;
        }
        return (low + high) / 2;
    }

    static double advance(
            double rps,
            double drive,
            double generator,
            double friction,
            double windage,
            double weight,
            double inertiaScale) {
        double omega = rps * TWO_PI;
        omega += (drive - generator - friction - windage) / (weight * inertiaScale) * (1D / 20D);
        return omega / TWO_PI;
    }

    static double advanceBounded(
            double rps,
            double drive,
            double generator,
            double friction,
            double windage,
            double weight,
            double inertiaScale,
            double equilibrium) {
        double next = advance(rps, drive, generator, friction, windage, weight, inertiaScale);
        if (!Double.isFinite(next) || !Double.isFinite(equilibrium))
            throw new IllegalStateException("Non-finite turbine rotational step");
        return Math.clamp(next, Math.min(rps, equilibrium), Math.max(rps, equilibrium));
    }

    static long generated(double generatorTorque, double rps, double scale) {
        return (long) Math.max(generatorTorque * (rps * TWO_PI) * scale, 0);
    }

    static double bladeDrive(
            double omega, double gear, double radius, double whirl, double torqueScale) {
        return torqueScale * (whirl - omega * gear * radius) * gear;
    }

    static double surge(double targetRps, double rps, double governedRps) {
        return Math.pow(Math.max(Math.min(targetRps, governedRps) - rps, 0) / 24, 5) / 5;
    }

    static double bladeStackTurbulence(int stacked, int optimal, int consumed) {
        return Math.pow(stacked / (double) optimal, 5) * .015 * Math.min(consumed, 1);
    }

    static double visualDeltaAngle(double rps) {
        return Math.pow(rps * 360, .9) / 20;
    }

    static float soundRatio(double rps) {
        return (float) Math.pow(rps / 60, .75);
    }

    static float soundVolume(double rps) {
        return .25F * soundRatio(rps);
    }

    static float soundPitch(double rps) {
        return .5F + soundRatio(rps);
    }

    static double soundAtDistance(float volume, double distance) {
        return volume * Math.pow(Math.max(0, 1 - Math.max(0, distance - 5) / 30), 3.5);
    }

    static double stressVolume(double rps) {
        return Math.pow(Math.max(rps - 65, 0) / 35, 3) * .4;
    }
}
