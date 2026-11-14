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

package com.leafia.entity.effect;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class LeafiaTorexCurves {
    public static final int NONE = -1, EXPO_OUT = 0, BACK_IN = 1, QUAD_IN = 2;
    private static final String[] FAMILIES = {
        "linear",
        "sine",
        "quad",
        "cube",
        "quart",
        "quint",
        "expo",
        "circ",
        "back",
        "elastic",
        "bounce",
        "smooth_step",
        "smoother_step"
    };
    private static final List<String> NAMES = names();

    private LeafiaTorexCurves() {}

    private static List<String> names() {
        var names = new ArrayList<String>(List.of("expoOut", "backIn", "quadIn"));
        for (String family : FAMILIES)
            if (family.equals("linear")) names.add(family);
            else
                for (String suffix : List.of("In", "Out", "InOut")) {
                    String name = family + suffix;
                    if (!names.contains(name)) names.add(name);
                }
        return List.copyOf(names);
    }

    public static List<String> commandNames() {
        var names = new ArrayList<String>();
        for (String family : FAMILIES)
            if (family.equals("linear")) names.add(family);
            else for (String suffix : List.of("In", "Out", "InOut")) names.add(family + suffix);
        return List.copyOf(names);
    }

    public static int parse(String name) {
        String normalized = name.toLowerCase(Locale.ROOT);
        if (normalized.equals("none")) return NONE;
        for (int index = 0; index < NAMES.size(); index++)
            if (NAMES.get(index).toLowerCase(Locale.ROOT).equals(normalized)) return index;
        throw new IllegalArgumentException("Unknown shake ease: " + name);
    }

    public static boolean valid(int curve) {
        return curve >= NONE && curve < NAMES.size();
    }

    public static double exponentialOut(double ratio) {
        return ratio >= 1 ? 1 : ratio <= 0 ? 0 : 1 - Math.pow(2, -10 * ratio);
    }

    public static double fade(int curve, double ratio) {
        if (curve == NONE) return 1;
        if (!valid(curve))
            throw new IllegalArgumentException("Unknown source shake curve " + curve);
        ratio = Math.clamp(ratio, 0, 1);
        if (curve == EXPO_OUT) return ratio == 1 ? 0 : Math.pow(2, -10 * ratio);
        if (curve == BACK_IN)
            return 1
                    - Math.clamp(2.70158 * Math.pow(ratio, 3) - 1.70158 * Math.pow(ratio, 2), 0, 1);
        if (curve == QUAD_IN) return 1 - ratio * ratio;
        return 1 - Math.clamp(value(NAMES.get(curve), ratio), 0, 1);
    }

    private static double value(String name, double x) {
        if (name.equals("linear")) return x;
        if (name.endsWith("InOut")) return inOut(name.substring(0, name.length() - 5), x);
        if (name.endsWith("Out")) return out(name.substring(0, name.length() - 3), x);
        return in(name.substring(0, name.length() - 2), x);
    }

    private static double in(String family, double x) {
        return switch (family) {
            case "linear" -> x;
            case "sine" -> 1 - Math.cos(x * Math.PI / 2);
            case "quad" -> Math.pow(x, 2);
            case "cube" -> Math.pow(x, 3);
            case "quart" -> Math.pow(x, 4);
            case "quint" -> Math.pow(x, 5);
            case "expo" -> x <= 0 ? 0 : Math.pow(2, (x - 1) * 10);
            case "circ" -> 1 - Math.sqrt(1 - Math.pow(x, 2));
            case "back" -> 2.70158 * Math.pow(x, 3) - 1.70158 * Math.pow(x, 2);
            case "elastic" ->
                    x <= 0
                            ? 0
                            : x >= 1
                                    ? 1
                                    : -Math.pow(2, (x - 1) * 10)
                                            * Math.sin((x * 10 - 10.75) * ((Math.PI / 2) / 3));
            case "bounce" -> 1 - out(family, x);
            case "smooth_step", "smoother_step" -> 2 * inOut(family, x / 2);
            default -> throw new IllegalArgumentException("Unknown shake family " + family);
        };
    }

    private static double out(String family, double x) {
        if (family.equals("bounce")) {
            double n = 7.5625, d = 2.75;
            if (x < 1 / d) return n * x * x;
            if (x < 2 / d) {
                x -= 1.5;
                return n * (x / d) * x + .75;
            }
            if (x < 2.5 / d) {
                x -= 2.25;
                return n * (x / d) * x + .9375;
            }
            x -= 2.625;
            return n * (x / d) * x + .984375;
        }
        if (family.equals("smooth_step") || family.equals("smoother_step"))
            return 2 * inOut(family, x / 2 + .5) - 1;
        return 1 - in(family, 1 - x);
    }

    private static double inOut(String family, double x) {
        return switch (family) {
            case "sine" -> -(Math.cos(Math.PI * x) - 1) / 2;
            case "bounce" ->
                    x < .5 ? (1 - out(family, 1 - 2 * x)) / 2 : (1 + out(family, 2 * x - 1)) / 2;
            case "smooth_step" -> x * x * (x * -2 + 3);
            case "smoother_step" -> x * x * x * (x * (x * 6 - 15) + 10);
            default -> x <= .5 ? in(family, x * 2) / 2 : 1 - in(family, 1 - (x * 2 - 1)) / 2 + .5;
        };
    }
}
