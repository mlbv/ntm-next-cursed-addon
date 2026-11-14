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

public record TurbinePart(
        Role role,
        int size,
        int shaftHeight,
        double weight,
        int[] dimensions,
        int[][] extra,
        int offset,
        int acceptsSize,
        Skin skin) {
    public enum Role {
        CORE(true),
        SHAFT(true),
        BLADES(false),
        SEPARATOR(true),
        PORT(false),
        INLINE_PORT(true),
        FLYWHEEL(true),
        GENERATOR(true);
        final boolean separates;

        Role(boolean separates) {
            this.separates = separates;
        }

        boolean port() {
            return this == PORT || this == INLINE_PORT;
        }
    }

    public enum Skin {
        DEFAULT,
        GLASS,
        SMOOTH,
        GLASS_SMOOTH
    }

    public static TurbinePart core() {
        return new TurbinePart(Role.CORE, 0, 0, 0, new int[6], new int[0][], 0, 0, Skin.DEFAULT);
    }

    public static TurbinePart shaft() {
        return new TurbinePart(
                Role.SHAFT, 1, 0, .001, new int[6], new int[0][], 0, 0, Skin.DEFAULT);
    }

    public static TurbinePart blades(int size, Skin skin) {
        return new TurbinePart(
                Role.BLADES,
                size,
                size / 2,
                size == 2 ? 5 : (size - 1) * 5D,
                new int[] {size == 2 ? 1 : (size + 1) / 2, 0, 0, 0, size / 2, size / 2},
                rotorExtra(size),
                0,
                size,
                skin);
    }

    public static TurbinePart flywheel(int size) {
        return new TurbinePart(
                Role.FLYWHEEL,
                size,
                size / 2,
                size == 2 ? 120 : (size - 1) * 80D,
                new int[] {size == 2 ? 1 : (size + 1) / 2, 0, 0, 0, size / 2, size / 2},
                rotorExtra(size),
                0,
                size == 2 ? 3 : size,
                Skin.DEFAULT);
    }

    public static TurbinePart separator(int size) {
        int top =
                switch (size) {
                    case 3 -> 2;
                    case 5 -> 4;
                    case 7 -> 5;
                    case 9 -> 7;
                    default ->
                            throw new IllegalArgumentException(
                                    "Invalid turbine separator size " + size);
                };
        int[][] extra =
                switch (size) {
                    case 3, 5 -> new int[0][];
                    case 7 -> new int[][] {{6, -6, 0, 0, 2, 2}};
                    case 9 -> new int[][] {{8, -8, 0, 0, 3, 3}};
                    default -> throw new AssertionError();
                };
        return new TurbinePart(
                Role.SEPARATOR,
                size,
                size / 2,
                .1,
                new int[] {top, 0, 0, 0, size / 2, size / 2},
                extra,
                0,
                0,
                Skin.DEFAULT);
    }

    public static TurbinePart port(int size, boolean inline) {
        var base = separator(size);
        return new TurbinePart(
                inline ? Role.INLINE_PORT : Role.PORT,
                size,
                base.shaftHeight,
                base.weight,
                base.dimensions,
                base.extra,
                0,
                0,
                Skin.DEFAULT);
    }

    public static TurbinePart generator() {
        return new TurbinePart(
                Role.GENERATOR,
                3,
                1,
                .1,
                new int[] {2, 0, 1, 1, 1, 1},
                new int[0][],
                1,
                0,
                Skin.DEFAULT);
    }

    private static int[][] rotorExtra(int size) {
        return switch (size) {
            case 2 -> new int[][] {{2, -2, 0, 0, 0, 0}};
            case 3 -> new int[0][];
            case 5 -> new int[][] {{4, -4, 0, 0, 1, 1}};
            case 7 -> new int[][] {{6, -6, 0, 0, 1, 1}, {5, -5, 0, 0, 2, 2}};
            case 9 -> new int[][] {{7, -7, 0, 0, 2, 2}, {6, -6, 0, 0, 3, 3}};
            default -> throw new IllegalArgumentException("Invalid turbine rotor size " + size);
        };
    }

    boolean compatible(TurbinePart previous) {
        return acceptsSize == 0
                || previous.acceptsSize == 0
                || acceptsSize == previous.size
                || previous.acceptsSize == size;
    }
}
