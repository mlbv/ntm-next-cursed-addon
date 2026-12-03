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

import com.hbm.blockentity.machine.dfc.DfcChamberBlockEntity;
import net.minecraft.core.BlockPos;
import org.jspecify.annotations.Nullable;

public interface DfcTarget {
    BlockPos dfc$target();

    void dfc$target(BlockPos target);

    @Nullable DfcChamberBlockEntity dfc$lastCore();

    void dfc$lastCore(@Nullable DfcChamberBlockEntity core);

    CoreSample dfc$coreSample();

    void dfc$coreSample(CoreSample sample);

    record CoreSample(
            double range,
            int absorbers,
            double expelledPerTick,
            boolean detonation,
            int detonationTicks) {
        public static final CoreSample NONE = new CoreSample(0, 0, 0, false, 0);

        public static CoreSample of(BlockPos origin, @Nullable DfcChamberBlockEntity core) {
            if (core == null) return NONE;
            var producer = (DfcCore) ((java.lang.Object) (core));
            return new CoreSample(
                    Math.sqrt(origin.distSqr(core.getBlockPos())),
                    producer.dfc$absorberCount(),
                    producer.dfc$expelledPerTick(),
                    producer.dfc$detonation(),
                    producer.dfc$detonationTicks());
        }
    }
}
