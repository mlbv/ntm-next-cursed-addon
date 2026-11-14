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

package com.leafia.command;

import com.leafia.entity.effect.LeafiaTorexCurves;
import java.util.Arrays;
import java.util.List;

public record OperatorShakeSettings(
        boolean smooth,
        float range,
        float intensity,
        float curve,
        float speed,
        float duration,
        double blurDulling,
        double blurExponent,
        double bloomDulling,
        double bloomExponent,
        int ease) {
    private static final String[] NUMERICS = {
        "range",
        "intensity",
        "curve",
        "speed",
        "duration",
        "blurDulling",
        "blurExponent",
        "bloomDulling",
        "bloomExponent"
    };

    public static List<String> numericNames() {
        return List.of(NUMERICS);
    }

    public OperatorShakeSettings {
        double[] values = {
            range,
            intensity,
            curve,
            speed,
            duration,
            blurDulling,
            blurExponent,
            bloomDulling,
            bloomExponent
        };
        for (double value : values)
            if (!Double.isFinite(value))
                throw new IllegalArgumentException("Nonfinite shake value");
        if (range == 0
                || duration == 0
                || blurDulling == 0
                || bloomDulling == 0
                || curve < 0
                || blurExponent < 0
                || bloomExponent < 0
                || !LeafiaTorexCurves.valid(ease))
            throw new IllegalArgumentException("Undefined shake parameters");
        double peak = smooth ? (double) intensity * speed : (double) intensity * 4;
        validatePower(peak / blurDulling, blurExponent, .005);
        validatePower(peak / bloomDulling / 5, bloomExponent, .25);
    }

    private static void validatePower(double base, double exponent, double multiplier) {
        double result = Math.pow(base, exponent) * multiplier;
        if (!Double.isFinite(base)
                || (base < 0 && exponent != Math.rint(exponent))
                || !Double.isFinite(result)
                || Math.abs(result) > Float.MAX_VALUE)
            throw new IllegalArgumentException("Undefined shake postprocessing");
    }

    public static OperatorShakeSettings parse(String parameters) {
        Float[] assigned = new Float[NUMERICS.length];
        float[] adds = new float[NUMERICS.length], multipliers = new float[NUMERICS.length];
        Arrays.fill(multipliers, 1);
        String type = "simple", preset = "";
        int ease = LeafiaTorexCurves.EXPO_OUT;
        boolean removeEase = false;
        for (String parameter :
                parameters.isBlank() ? new String[0] : parameters.trim().split("\\s+")) {
            if (parameter.startsWith("type=")) {
                type = parameter.substring(5);
                continue;
            }
            if (parameter.startsWith("preset=")) {
                preset = parameter.substring(7);
                continue;
            }
            if (parameter.startsWith("ease=")) {
                int parsed = LeafiaTorexCurves.parse(parameter.substring(5));
                if (parsed == LeafiaTorexCurves.NONE) removeEase = true;
                else ease = parsed;
                continue;
            }
            boolean found = false;
            for (int index = 0; index < NUMERICS.length; index++)
                if (parameter.startsWith(NUMERICS[index])) {
                    String operation = parameter.substring(NUMERICS[index].length());
                    if (operation.length() < 2)
                        throw new IllegalArgumentException(
                                "Malformed numeric shake parameter: " + parameter);
                    float value = (float) Double.parseDouble(operation.substring(1));
                    if (!Float.isFinite(value))
                        throw new IllegalArgumentException(
                                "Nonfinite numeric shake parameter: " + parameter);
                    switch (operation.charAt(0)) {
                        case '=' -> assigned[index] = value;
                        case '+' -> adds[index] = value;
                        case '-' -> adds[index] = -value;
                        case '*' -> multipliers[index] = value;
                        case '/' -> {
                            if (value == 0)
                                throw new IllegalArgumentException("Shake division by zero");
                            multipliers[index] = 1 / value;
                        }
                        default ->
                                throw new IllegalArgumentException(
                                        "Unknown numeric shake operator: " + parameter);
                    }
                    found = true;
                    break;
                }
            if (!found) throw new IllegalArgumentException("Unknown shake parameter: " + parameter);
        }
        if (!type.equals("simple") && !type.equals("smooth"))
            throw new IllegalArgumentException("Unknown shake type: " + type);
        double[] values = {25, 4, 2, 4, assigned[4] == null ? 5 : assigned[4], 16, 2, 16, 6};
        switch (preset) {
            case "" -> {}
            case "RUPTURE" -> {
                values[0] = 25;
                values[1] = 8;
                values[2] = 2;
                values[3] = 8;
            }
            case "EXPLOSION" -> {
                values[0] = 62.5;
                values[1] = 12;
                values[2] = 3;
                values[3] = 8;
            }
            case "QUAKE" -> {
                values[0] = 350;
                values[1] = 4;
                values[2] = 3;
                values[3] = 4;
            }
            case "PWR_NEAR" -> {
                values[1] *= 2;
                values[3] *= 2;
                values[4] = (float) (values[4] / 1.5);
                values[7] *= .75;
            }
            case "PWR_FAR" -> {
                values[1] /= 2;
                values[3] /= 2;
                values[5] *= 2;
            }
            default -> throw new IllegalArgumentException("Unknown shake preset: " + preset);
        }
        for (int index = 0; index < values.length; index++) {
            if (index != 4 && assigned[index] != null) values[index] = assigned[index];
            if (index < 5) {
                float value = (float) values[index];
                value *= multipliers[index];
                value += adds[index];
                values[index] = value;
            } else {
                values[index] *= multipliers[index];
                values[index] += adds[index];
            }
        }
        return new OperatorShakeSettings(
                type.equals("smooth"),
                (float) values[0],
                (float) values[1],
                (float) values[2],
                (float) values[3],
                (float) values[4],
                values[5],
                values[6],
                values[7],
                values[8],
                removeEase ? LeafiaTorexCurves.NONE : ease);
    }
}
