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

package com.leafia.world.gen.sellacity;

import com.leafia.world.biome.CursedBiomes;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;

public final class SellacitySurface {
    private SellacitySurface() {}

    public static int height(int original, double ratio) {
        return 62 + (int) ((original - 62) * (1 - ratio * .75));
    }

    public static void flatten(ChunkAccess chunk, BiomeManager biomes) {
        var sample = new BlockPos.MutableBlockPos();
        int minX = chunk.getPos().getMinBlockX(), minZ = chunk.getPos().getMinBlockZ();
        boolean changed = false;
        for (int z = minZ; z < minZ + 16; z++)
            for (int x = minX; x < minX + 16; x++) {
                if (!biomes.getBiome(sample.set(x, 62, z)).is(CursedBiomes.RUINS)) continue;
                if (chunk.getMinY() > 56 || chunk.getMaxY() < 75)
                    throw new IllegalStateException(
                            "Sellacity ruins require the authored56..75 terrain span");
                double ratio = 1;
                for (int dx = -5; dx <= 5 && ratio > 0; dx++)
                    for (int dz = -5; dz <= 5 && ratio > 0; dz++)
                        if (!biomes.getBiome(sample.set(x + dx, 62, z + dz)).is(CursedBiomes.RUINS))
                            ratio = Math.max(0, ratio - 1D / 25);
                int original = 75;
                for (int y = 75; y >= 56; y--)
                    if (!chunk.getBlockState(sample.set(x, y, z)).isAir()) {
                        original = y;
                        break;
                    }
                int target = height(original, ratio);
                for (int y = chunk.getMaxY(); y >= 56; y--)
                    chunk.setBlockState(
                            sample.set(x, y, z),
                            y > target
                                    ? Blocks.AIR.defaultBlockState()
                                    : Blocks.STONE.defaultBlockState());
                changed = true;
            }
        if (changed)
            Heightmap.primeHeightmaps(
                    chunk,
                    EnumSet.of(Heightmap.Types.WORLD_SURFACE_WG, Heightmap.Types.OCEAN_FLOOR_WG));
    }
}
