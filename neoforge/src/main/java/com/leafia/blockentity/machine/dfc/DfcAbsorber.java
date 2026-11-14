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

package com.leafia.blockentity.machine.dfc;

import com.hbm.inventory.fluid.tank.FluidTankNTM;

public interface DfcAbsorber extends DfcTarget {
    double dfc$level();

    double dfc$renderMultiplier(long tick);

    void dfc$level(double level);

    void dfc$explode();

    void dfc$receiveFromCore(long absorbed, long produced);

    FluidTankNTM dfc$exhaust();

    long dfc$received();

    long dfc$cableTransfer();

    int dfc$stress();

    int dfc$fanAngle();

    double dfc$joulesPerSecond();

    void dfc$clientSample();
}
