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

public final class SellacityMask {
    private static final int RADIUS = 64, TILE = 16;
    private static final double SQRT_3 = Math.sqrt(3),
            F2 = .5 * (SQRT_3 - 1),
            G2 = (3 - SQRT_3) / 6;
    private static final int[] DX = {1, -1, 1, -1, 1, -1, 1, -1, 0, 0, 0, 0};
    private static final int[] DZ = {1, 1, -1, -1, 0, 0, 0, 0, 1, -1, 1, -1};
    private final int[] permutations = new int[4 * 512];
    private final long[] keys = new long[64];
    private final byte[] tiles = new byte[64 * TILE * TILE];
    private long valid;

    public SellacityMask(long seed) {
        var random = new Random(seed);
        initialize(random::nextInt, random::nextDouble);
    }

    public SellacityMask(IntUnaryOperator integers, DoubleSupplier doubles) {
        initialize(integers, doubles);
    }

    private void initialize(IntUnaryOperator integers, DoubleSupplier doubles) {
        for (int octave = 0; octave < 4; octave++) {
            int base = octave * 512;
            doubles.getAsDouble();
            doubles.getAsDouble();
            doubles.getAsDouble();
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

    public int at(int quartX, int quartZ) {
        int tx = Math.floorDiv(quartX, TILE), tz = Math.floorDiv(quartZ, TILE);
        long key = ((long) tx << 32) | (tz & 0xffffffffL);
        int slot = (tx & 7) | ((tz & 7) << 3);
        int offset = Math.floorMod(quartX, TILE) + Math.floorMod(quartZ, TILE) * TILE;
        synchronized (this) {
            if ((valid & (1L << slot)) != 0 && keys[slot] == key)
                return tiles[slot * TILE * TILE + offset];
        }
        var page = area(tx * TILE, tz * TILE, TILE, TILE);
        synchronized (this) {
            System.arraycopy(page, 0, tiles, slot * TILE * TILE, TILE * TILE);
            keys[slot] = key;
            valid |= 1L << slot;
        }
        return page[offset];
    }

    public byte[] area(int quartX, int quartZ, int width, int height) {
        return grid(10, quartX, quartZ, width, height);
    }

    private byte[] grid(int stage, int x, int z, int width, int height) {
        return switch (stage) {
            case 0 -> core(x, z, width, height);
            case 5 -> separate(x, z, width, height);
            case 9 -> expand(x, z, width, height);
            default -> zoom(stage, x, z, width, height);
        };
    }

    private static long step(long value) {
        return value * (value * 6364136223846793005L + 1442695040888963407L);
    }

    private static long seed(long x, long z) {
        long value = x;
        value = step(value) + z;
        value = step(value) + x;
        return step(value) + z;
    }

    private static int choose(long seed, int bound) {
        int value = (int) ((seed >> 24) % bound);
        return value < 0 ? value + bound : value;
    }

    private byte[] core(int x, int z, int width, int height) {
        int stride = width + 2;
        var source = new byte[stride * (height + 2)];
        for (int dx = 0; dx < width + 2; dx++)
            for (int dz = 0; dz < height + 2; dz++) {
                long wx = (long) x + dx - 1, wz = (long) z + dz - 1;
                long state = step(seed(wx / 3, wz / 3));
                if (choose(state, 3) == Math.floorMod(wx, 3)
                        && choose(step(state), 3) == Math.floorMod(wz, 3)
                        && noise((wx << 7) + 64, (wz << 7) + 64) > 0) source[dx + dz * stride] = 1;
            }
        var result = new byte[width * height];
        for (int dx = 0; dx < width; dx++)
            for (int dz = 0; dz < height; dz++) {
                int index = dx + 1 + (dz + 1) * stride;
                if (source[index] == 0) continue;
                boolean isolated = true;
                for (int ox = -1; ox <= 1 && isolated; ox++)
                    for (int oz = -1; oz <= 1 && isolated; oz++)
                        if ((ox != 0 || oz != 0) && source[index + ox + oz * stride] > 0)
                            isolated = false;
                if (isolated) result[dx + dz * width] = 1;
            }
        return result;
    }

    private byte[] separate(int x, int z, int width, int height) {
        int stride = width + 2;
        var source = grid(4, x - 1, z - 1, stride, height + 2);
        var result = new byte[width * height];
        for (int dx = 0; dx < width; dx++)
            for (int dz = 0; dz < height; dz++) {
                int index = dx + 1 + (dz + 1) * stride;
                if (source[index] > 0)
                    result[dx + dz * width] =
                            (byte)
                                    (source[index - 1] > 0
                                                    && source[index + 1] > 0
                                                    && source[index - stride] > 0
                                                    && source[index + stride] > 0
                                            ? 2
                                            : 1);
            }
        return result;
    }

    private byte[] expand(int x, int z, int width, int height) {
        int sw = width + RADIUS * 2,
                sh = height + RADIUS * 2,
                stride = sw + 1,
                span = RADIUS * 2 + 1;
        var source = grid(8, x - RADIUS, z - RADIUS, sw, sh);
        var sums = new int[stride * (sh + 1)];
        for (int row = 0; row < sh; row++) {
            int count = 0;
            for (int column = 0; column < sw; column++) {
                if (source[column + row * sw] > 0) count++;
                sums[column + 1 + (row + 1) * stride] = count + sums[column + 1 + row * stride];
            }
        }
        var result = new byte[width * height];
        for (int dx = 0; dx < width; dx++)
            for (int dz = 0; dz < height; dz++) {
                int count =
                        sums[dx + span + (dz + span) * stride]
                                - sums[dx + (dz + span) * stride]
                                - sums[dx + span + dz * stride]
                                + sums[dx + dz * stride];
                if (count / (span * span / 20d)
                                - Math.pow(-noise((long) x + dx, (long) z + dz) + 1.5, 2) / 4
                        > 0) {
                    byte center = source[dx + RADIUS + (dz + RADIUS) * sw];
                    result[dx + dz * width] = center > 0 ? center : 3;
                }
            }
        return result;
    }

    private byte[] zoom(int stage, int x, int z, int width, int height) {
        int px = x >> 1,
                pz = z >> 1,
                pw = (width >> 1) + 2,
                ph = (height >> 1) + 2,
                stride = (pw - 1) << 1;
        var source = grid(stage - 1, px, pz, pw, ph);
        var expanded = new byte[stride * ((ph - 1) << 1)];
        for (int dz = 0; dz < ph - 1; dz++)
            for (int dx = 0; dx < pw - 1; dx++) {
                byte a = source[dx + dz * pw], b = source[dx + (dz + 1) * pw];
                byte c = source[dx + 1 + dz * pw], d = source[dx + 1 + (dz + 1) * pw];
                long state = seed((long) ((dx + px) << 1), (long) ((dz + pz) << 1));
                int index = (dx << 1) + (dz << 1) * stride;
                expanded[index] = a;
                expanded[index + stride] = choose(state, 2) == 0 ? a : b;
                state = step(state);
                expanded[index + 1] = choose(state, 2) == 0 ? a : c;
                expanded[index + stride + 1] = mode(a, c, b, d, step(state));
            }
        var result = new byte[width * height];
        for (int row = 0; row < height; row++)
            System.arraycopy(
                    expanded, (row + (z & 1)) * stride + (x & 1), result, row * width, width);
        return result;
    }

    private static byte mode(byte a, byte b, byte c, byte d, long state) {
        if (b == c && c == d) return b;
        if (a == b && a == c) return a;
        if (a == b && a == d) return a;
        if (a == c && a == d) return a;
        if (a == b && c != d) return a;
        if (a == c && b != d) return a;
        if (a == d && b != c) return a;
        if (b == c && a != d) return b;
        if (b == d && a != c) return b;
        if (c == d && a != b) return c;
        return switch (choose(state, 4)) {
            case 0 -> a;
            case 1 -> b;
            case 2 -> c;
            default -> d;
        };
    }

    private double noise(long x, long z) {
        double base = Math.max(octaves(x / 10d * .002, z / 10d * .002, 2) * 2 - .5, 0);
        double detail = octaves(x / 5d * 5.53 * .002, z / 5d * 5.53 * .002, 4) * .1 * base;
        return base + detail;
    }

    private double octaves(double x, double z, int count) {
        double result = 0, frequency = 1;
        for (int octave = 0; octave < count; octave++) {
            result += simplex(octave, x * frequency, z * frequency) / frequency;
            frequency /= 2;
        }
        return result;
    }

    private static int floor(double value) {
        return value > 0 ? (int) value : (int) value - 1;
    }

    private static double corner(int gradient, double x, double z) {
        double weight = .5 - x * x - z * z;
        if (weight < 0) return 0;
        weight *= weight;
        return weight * weight * (DX[gradient] * x + DZ[gradient] * z);
    }

    private double simplex(int octave, double x, double z) {
        double skew = (x + z) * F2;
        int ix = floor(x + skew), iz = floor(z + skew);
        double unskew = (ix + iz) * G2;
        double x0 = x - (ix - unskew), z0 = z - (iz - unskew);
        int ox = x0 > z0 ? 1 : 0, oz = x0 > z0 ? 0 : 1;
        double x1 = x0 - ox + G2, z1 = z0 - oz + G2, x2 = x0 - 1 + 2 * G2, z2 = z0 - 1 + 2 * G2;
        int px = ix & 255, pz = iz & 255, base = octave * 512;
        int g0 = permutations[base + px + permutations[base + pz]] % 12;
        int g1 = permutations[base + px + ox + permutations[base + pz + oz]] % 12;
        int g2 = permutations[base + px + 1 + permutations[base + pz + 1]] % 12;
        return 70 * (corner(g0, x0, z0) + corner(g1, x1, z1) + corner(g2, x2, z2));
    }
}
