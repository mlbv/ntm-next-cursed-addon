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

package com.leafia.explosion;

import com.hbm.explosion.spiral.ExplosionColumnProcessor;
import com.hbm.explosion.spiral.SoliniumColumnProcessor;
import com.hbm.explosion.spiral.SpiralExplosion;
import com.leafia.data.CursedExplosionData;
import com.leafia.handler.fallout.FalloutFields;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public final class CursedSoliniumColumn implements ExplosionColumnProcessor {
    public static final CursedSoliniumColumn INSTANCE = new CursedSoliniumColumn();

    private CursedSoliniumColumn() {}

    @Override
    public Admission admit(SpiralExplosion sweep, ServerLevel level, int x, int z) {
        return CursedExplosionData.allowsDestruction(level) ? Admission.PROCEED : Admission.END;
    }

    @Override
    public void column(SpiralExplosion sweep, ServerLevel level, int x, int z) {
        FalloutFields.expireCovering(level, sweep.getOriginX(), sweep.getOriginZ());
        SoliniumColumnProcessor.INSTANCE.column(sweep, level, x, z);
        int radius = sweep.getRadius();
        if (radius * radius - x * x - z * z > 0) {
            SoliniumBiomes.restoreColumn(
                    level,
                    new BlockPos(
                            sweep.getOriginX() + x, sweep.getOriginY(), sweep.getOriginZ() + z));
        }
    }
}
