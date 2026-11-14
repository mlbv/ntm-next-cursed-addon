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

import org.jspecify.annotations.Nullable;

public interface FolkvangrCloud {
    void dfc$applyState(
            float scale, float rate, int finishTicks, boolean finished, boolean antischrab);

    float dfc$tickrate();

    int dfc$finishTicks();

    int dfc$effectsTicks();

    void dfc$effectsTicks(int value);

    float dfc$scale();

    void dfc$scale(float scale);

    int dfc$radius();

    boolean dfc$finished();

    boolean dfc$antischrab();

    void dfc$antischrab(boolean value);

    @Nullable FolkvangrEntity dfc$bound();

    void dfc$bind(FolkvangrEntity entity);
}
