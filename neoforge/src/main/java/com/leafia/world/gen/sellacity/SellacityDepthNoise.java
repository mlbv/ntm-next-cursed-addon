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

package com.leafia.world.gen.sellacity;

import java.util.Random;
import java.util.function.DoubleSupplier;
import java.util.function.IntUnaryOperator;

public final class SellacityDepthNoise {
    private static final int[] GX = {1, -1, 1, -1, 1, -1, 1, -1, 0, 0, 0, 0, 1, 0, -1, 0};
    private static final int[] GZ = {0, 0, 0, 0, 1, 1, -1, -1, 1, 1, -1, -1, 0, 1, 0, -1};
    private final int[] permutations = new int[16 * 512];
    private final double[] offsets = new double[16 * 2];

    public SellacityDepthNoise(long seed) {
        var random = new Random(seed);
        initialize(random::nextInt, random::nextDouble);
    }

    public SellacityDepthNoise(IntUnaryOperator integers, DoubleSupplier doubles) {
        initialize(integers, doubles);
    }

    private void initialize(IntUnaryOperator integers, DoubleSupplier doubles) {
        for (int octave = -54; octave < 16; octave++) {
            double x = doubles.getAsDouble() * 256;
            doubles.getAsDouble();
            double z = doubles.getAsDouble() * 256;
            if (octave < 0) {
                for (int index = 0; index < 256; index++) integers.applyAsInt(256 - index);
                continue;
            }
            int base = octave * 512;
            offsets[octave * 2] = x;
            offsets[octave * 2 + 1] = z;
            for (int index = 0; index < 256; index++) permutations[base + index] = index;
            for (int index = 0; index < 256; index++) {
                int other = index + integers.applyAsInt(256 - index),
                        value = permutations[base + index];
                permutations[base + index] = permutations[base + other];
                permutations[base + other] = value;
                permutations[base + index + 256] = permutations[base + index];
            }
        }
    }

    public double raw(int quartX, int quartZ) {
        double result = 0, frequency = 1;
        for (int octave = 0; octave < 16; octave++) {
            double x = wrap(quartX * frequency * 200), z = wrap(quartZ * frequency * 200);
            result += sample(octave, x, z) * (1 / frequency);
            frequency /= 2;
        }
        return result;
    }

    public double shaped(int quartX, int quartZ) {
        return SellacityHeightMath.shapeDepth(raw(quartX, quartZ));
    }

    private static double wrap(double value) {
        long floor = (long) value;
        if (value < floor) floor--;
        return value - floor + (floor % 16777216L);
    }

    private static int floor(double value) {
        int result = (int) value;
        return value < result ? result - 1 : result;
    }

    private static double fade(double value) {
        return value * value * value * (value * (value * 6 - 15) + 10);
    }

    private static double lerp(double t, double a, double b) {
        return a + t * (b - a);
    }

    private static double grad2(int index, double x, double z) {
        int gradient = index & 15;
        return GX[gradient] * x + GZ[gradient] * z;
    }

    private static double grad(int index, double x, double z) {
        int gradient = index & 15;
        return GX[gradient] * x + 0.0 + GZ[gradient] * z;
    }

    private double sample(int octave, double x, double z) {
        x += offsets[octave * 2];
        z += offsets[octave * 2 + 1];
        int ix = floor(x), iz = floor(z);
        x -= ix;
        z -= iz;
        int base = octave * 512, px = ix & 255, pz = iz & 255;
        int left = permutations[base + permutations[base + px]] + pz,
                right = permutations[base + permutations[base + px + 1]] + pz;
        double a =
                lerp(
                        fade(x),
                        grad2(permutations[base + left], x, z),
                        grad(permutations[base + right], x - 1, z));
        double b =
                lerp(
                        fade(x),
                        grad(permutations[base + left + 1], x, z - 1),
                        grad(permutations[base + right + 1], x - 1, z - 1));
        return lerp(fade(z), a, b);
    }
}
