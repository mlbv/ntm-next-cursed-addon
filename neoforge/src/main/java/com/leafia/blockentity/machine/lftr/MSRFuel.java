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

package com.leafia.blockentity.machine.lftr;

import org.jspecify.annotations.Nullable;

public enum MSRFuel {
    th232(0.3, 30000000, "pa233", 0, null),
    pa233(0.3, 10000, "pa234", 0.03, "u233"),
    u233(0.85, 600000000, "u235", 0, null),
    u235(0.75, 0, null, 0, null),
    pa234(0.15, 0, null, 0, null);
    public final double exponent, life, decayRate;
    public final @Nullable String byproduct, decayProduct;

    MSRFuel(
            double exponent,
            double life,
            @Nullable String byproduct,
            double decayRate,
            @Nullable String decayProduct) {
        this.exponent = exponent;
        this.life = life;
        this.byproduct = byproduct;
        this.decayRate = decayRate;
        this.decayProduct = decayProduct;
    }

    public String functionString() {
        return "x^" + exponent + "/B";
    }

    public double function(double temperature) {
        return Math.pow(temperature, exponent);
    }

    public static @Nullable MSRFuel named(String name) {
        return switch (name) {
            case "th232" -> th232;
            case "pa233" -> pa233;
            case "u233" -> u233;
            case "u235" -> u235;
            case "pa234" -> pa234;
            default -> null;
        };
    }
}
