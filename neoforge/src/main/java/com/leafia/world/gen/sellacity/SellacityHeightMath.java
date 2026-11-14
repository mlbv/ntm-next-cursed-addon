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

public final class SellacityHeightMath {
    private SellacityHeightMath() {}

    public static float weight(int dx, int dz) {
        return 10F / (float) Math.sqrt((float) (dx * dx + dz * dz) + .2F);
    }

    public static double mean(float height, double depth) {
        float normalized = (height * 4F - 1F) / 8F;
        double bias = normalized + depth * .2D;
        bias = bias * 8.5D / 8D;
        return (8.5D + bias * 4D) * 8D;
    }

    public static double factor(float variation) {
        float scale = variation * .9F + .1F;
        return .75D / scale;
    }

    public static double shapeDepth(double value) {
        value /= 8000;
        if (value < 0) value = -value * .3;
        value = value * 3 - 2;
        if (value < 0) {
            value /= 2;
            if (value < -1) value = -1;
            value /= 1.4;
            value /= 2;
        } else {
            if (value > 1) value = 1;
            value /= 8;
        }
        return value;
    }
}
