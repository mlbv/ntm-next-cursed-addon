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

package com.leafia.blockentity.machine.apr;

import com.hbm.util.GameTime;

public final class APRClientGraphs {
    private APRClientGraphs() {}

    public static void tick(APRCoreBlockEntity core) {
        if (core.getLevel().tickRateManager().isFrozen()) return;
        long tick = GameTime.ticks();
        if (tick <= core.graphTick) return;
        core.graphTick = tick;
        core.applyQueuedControl();
        if (core.graphs.length != core.chamberCount() * 16)
            core.graphs = new double[core.chamberCount() * 16];
        if (++core.graphTimer < 10) return;
        core.graphTimer = 0;
        for (int chamber = 0; chamber < core.chamberCount(); chamber++) {
            int offset = chamber * 16;
            System.arraycopy(core.graphs, offset + 1, core.graphs, offset, 15);
            double temperature = core.blanketTemperature(chamber), sub = temperature - 20;
            double jitter =
                    sub
                                    * (core.getLevel().getRandom().nextDouble()
                                                    * (sub / (8192 - 20))
                                                    * .75
                                            + .35)
                            + 20;
            core.graphs[offset + 15] =
                    temperature
                            + (jitter - temperature) * (core.particles() / core.particleCapacity());
        }
    }
}
