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

import com.hbm.explosion.ExplosionNukeRayParallelized;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class EndothermicRay extends ExplosionNukeRayParallelized {
    private int lowestRemovalY = Integer.MAX_VALUE;

    public EndothermicRay(Level level, double x, double y, double z, int strength, int radius) {
        super(level, Mth.floor(x), Mth.floor(y), Mth.floor(z), strength, radius, 1);
    }

    @Override
    protected void chunkFixup(
            long chunk,
            Long2ObjectOpenHashMap<BlockState> modified,
            LongArrayList neighbors,
            long sections,
            Long2LongOpenHashMap neighborSections,
            @Nullable LongSet lightSeeds) {
        super.chunkFixup(chunk, modified, neighbors, sections, neighborSections, lightSeeds);
        for (var positions = modified.keySet().iterator(); positions.hasNext(); ) {
            lowestRemovalY = Math.min(lowestRemovalY, BlockPos.getY(positions.nextLong()));
        }
    }

    public int lowestRemovalY() {
        return lowestRemovalY;
    }
}
