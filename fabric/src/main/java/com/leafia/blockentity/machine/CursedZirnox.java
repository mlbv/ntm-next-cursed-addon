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

public interface CursedZirnox {
    double MELTING_POINT = 800;
    double MAX_PRESSURE = 30;

    int cursed$rods();

    int cursed$rodsTarget();

    boolean cursed$rodsTarget(int value);

    double cursed$hullTemperature();

    double cursed$pressure();

    double cursed$lastPressure();

    int cursed$compression();

    boolean cursed$compression(int value);

    boolean cursed$valveOpen();

    boolean cursed$valveOpen(boolean value);

    double cursed$averageFuelHeat();

    int cursed$valveLevel();

    int cursed$dialX();

    int cursed$dialY();
}
