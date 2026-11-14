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

import com.hbm.explosion.vanillant.ComposableExplosion;
import com.hbm.explosion.vanillant.ExplosionBlockSelector;
import com.leafia.inventory.fluid.CoriumReactions;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

public final class SteamBlastAllocator implements ExplosionBlockSelector {
    private final int resolution;

    public SteamBlastAllocator(int resolution) {
        this.resolution = resolution;
    }

    @Override
    public HashSet<BlockPos> select(
            ComposableExplosion explosion,
            ServerLevel level,
            double x,
            double y,
            double z,
            float size) {
        var affected = new HashSet<BlockPos>();
        var cursor = new BlockPos.MutableBlockPos();
        for (int i = 0; i < resolution; i++)
            for (int j = 0; j < resolution; j++)
                for (int k = 0; k < resolution; k++) {
                    if (i != 0
                            && i != resolution - 1
                            && j != 0
                            && j != resolution - 1
                            && k != 0
                            && k != resolution - 1) continue;
                    double dx = (float) i / ((float) resolution - 1F) * 2F - 1F;
                    double dy = (float) j / ((float) resolution - 1F) * 2F - 1F;
                    double dz = (float) k / ((float) resolution - 1F) * 2F - 1F;
                    double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    dx /= length;
                    dy /= length;
                    dz /= length;
                    float power = size * (0.7F + level.getRandom().nextFloat() * 0.6F);
                    double px = x, py = y, pz = z;
                    for (float step = 0.3F; power > 0F; power -= step * 2.75F) {
                        cursor.set(Mth.floor(px), Mth.floor(py), Mth.floor(pz));
                        BlockState state = CoriumReactions.loaded(level, cursor);
                        if (state == null) break;
                        if (!state.isAir()
                                && !(state.liquid() && state.getFluidState().is(FluidTags.WATER))
                                && !CoriumReactions.molten(state))
                            power -=
                                    (explosion.resistance(level, cursor, state) / 10 + 0.03F)
                                            * step;
                        if (power > 0 && explosion.shouldExplodeBlock(level, cursor, state, power))
                            affected.add(cursor.immutable());
                        px += dx * (double) step;
                        py += dy * (double) step;
                        pz += dz * (double) step;
                    }
                }
        return affected;
    }
}
