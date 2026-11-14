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

package com.leafia.blockentity.machine;

public final class WindTurbineMath {
    public static final int LUBE_CAPACITY = 3600 * 20 / 60;

    private WindTurbineMath() {}

    public static long generation(
            double power, double dimensionMultiplier, int lubricant, boolean obstructed) {
        long generated = 0;
        if (!obstructed)
            generated = (long) (Math.min(power * dimensionMultiplier * 0.5 / 40, 1) * 5000 / 20);
        double multiplier = Math.pow(lubricant / (double) LUBE_CAPACITY, 0.25) * 0.95 + 0.05;
        return (long) (generated * multiplier * 3);
    }

    public static float bladeStep(long generated) {
        return (float) Math.pow(generated * 20 / 5000f, 0.5) / 20 * 360 * 2;
    }

    public static double coolingAcceleration(double power, double dimensionMultiplier) {
        return 0.0025 * Math.pow(power / 100, 0.65) * dimensionMultiplier;
    }
}
