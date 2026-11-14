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

package com.leafia.hazard;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record RadiationSpectrum(
        double alpha,
        double beta,
        double xray,
        double gamma,
        double neutrons,
        double radon,
        double activation) {
    private static final Codec<Double> LEVEL =
            Codec.DOUBLE.validate(
                    value ->
                            Double.isFinite(value) && value >= 0
                                    ? DataResult.success(value)
                                    : DataResult.error(
                                            () ->
                                                    "Spectral radiation levels must be finite and nonnegative: "
                                                            + value));
    public static final Codec<RadiationSpectrum> CODEC =
            RecordCodecBuilder.create(
                    instance ->
                            instance.group(
                                            LEVEL.optionalFieldOf("alpha", 0D)
                                                    .forGetter(RadiationSpectrum::alpha),
                                            LEVEL.optionalFieldOf("beta", 0D)
                                                    .forGetter(RadiationSpectrum::beta),
                                            LEVEL.optionalFieldOf("xray", 0D)
                                                    .forGetter(RadiationSpectrum::xray),
                                            LEVEL.optionalFieldOf("gamma", 0D)
                                                    .forGetter(RadiationSpectrum::gamma),
                                            LEVEL.optionalFieldOf("neutrons", 0D)
                                                    .forGetter(RadiationSpectrum::neutrons),
                                            LEVEL.optionalFieldOf("radon", 0D)
                                                    .forGetter(RadiationSpectrum::radon),
                                            LEVEL.optionalFieldOf("activation", 0D)
                                                    .forGetter(RadiationSpectrum::activation))
                                    .apply(instance, RadiationSpectrum::new));

    public RadiationSpectrum(
            double alpha, double beta, double xray, double gamma, double neutrons) {
        this(alpha, beta, xray, gamma, neutrons, 0, 0);
    }

    public RadiationSpectrum multiply(double factor) {
        return new RadiationSpectrum(
                alpha * factor,
                beta * factor,
                xray * factor,
                gamma * factor,
                neutrons * factor,
                radon * factor,
                activation * factor);
    }
}
