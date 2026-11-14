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

public final class SlopFuel {
    public static final int MAX_PARTIAL = 20 * 50 * 9 / 3;
    public static final long GENERATION = 50_000 / 20;
    public static final long MAX_POWER = GENERATION * 30 * 20;
    public static final int MAX_DAMAGE = 20 * 30;
    public static final int MAX_COOLING = 20 * 5;

    private SlopFuel() {}

    public static int layer(int sources, int height) {
        return sources >>> ((height - 1) * 9) & 511;
    }

    public static int fillHeight(int sources) {
        for (int height = 1; height <= 3; height++)
            if (layer(sources, height) != 511) return height;
        return 0;
    }

    public static int consumptionHeight(int sources) {
        for (int height = 3; height >= 1; height--) if (layer(sources, height) != 0) return height;
        return 0;
    }

    public static int demand(int sources, int height) {
        return 9 - Integer.bitCount(layer(sources, height));
    }

    public static int budget(int sources) {
        int height = consumptionHeight(sources);
        return height == 0 ? 0 : MAX_PARTIAL * Integer.bitCount(layer(sources, height)) / 9;
    }
}
