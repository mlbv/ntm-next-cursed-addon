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

package com.leafia.handler.fallout;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record FalloutField(double x, double z, double radius, long elapsed) {
    public static final Codec<FalloutField> CODEC =
            RecordCodecBuilder.create(
                    instance ->
                            instance.group(
                                            Codec.DOUBLE.fieldOf("x").forGetter(FalloutField::x),
                                            Codec.DOUBLE.fieldOf("z").forGetter(FalloutField::z),
                                            Codec.DOUBLE
                                                    .fieldOf("radius")
                                                    .forGetter(FalloutField::radius),
                                            Codec.LONG
                                                    .fieldOf("elapsed")
                                                    .forGetter(FalloutField::elapsed))
                                    .apply(instance, FalloutField::new));

    public FalloutField {
        if (!Double.isFinite(x)
                || !Double.isFinite(z)
                || !Double.isFinite(radius)
                || radius <= 0
                || elapsed < 0) {
            throw new IllegalArgumentException("Invalid persistent fallout field");
        }
    }

    public double lifetime() {
        return 600 + radius / 100 * (12000 * 10);
    }

    public double density() {
        return density(0);
    }

    public double density(long additionalTicks) {
        return Math.max(1 - (elapsed + (double) additionalTicks) / lifetime(), 0);
    }

    public boolean contains(double atX, double atZ) {
        return Math.hypot(x - atX, z - atZ) <= radius;
    }

    public double distanceMultiplier(double atX, double atZ) {
        return Math.min(Math.sqrt(Math.max(0, (1 - Math.hypot(x - atX, z - atZ) / radius) * 2)), 1);
    }
}
