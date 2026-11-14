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

package com.leafia.client;

public final class PWRWreckColor {
    public record Tint(float red, float green, float blue) {}

    private static final Tint[] COLORS = new Tint[8];

    static {
        for (int scorch = 0; scorch < COLORS.length; scorch++) {
            double dark = Math.pow(scorch / (double) 7, .8) * .9,
                    hot = Math.pow(scorch / (double) 7, 4);
            COLORS[scorch] =
                    new Tint(
                            (float) (1 - dark),
                            (float) (1 - dark - hot * .05),
                            (float) (1 - dark - hot * .06));
        }
    }

    private PWRWreckColor() {}

    public static Tint at(int scorch) {
        return COLORS[scorch];
    }
}
