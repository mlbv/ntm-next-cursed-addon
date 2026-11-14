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

package com.leafia.handler.fallout;

import com.hbm.blocks.ModBlocks;
import com.hbm.util.ChunkUtil;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

public final class FalloutDeposition {
    private FalloutDeposition() {}

    public static void deposit(
            ServerLevel level,
            double x,
            double z,
            double radius,
            LongOpenHashSet visited,
            RandomSource random) {
        int centerX = Mth.floor(x / 16), centerZ = Mth.floor(z / 16);
        int chunkRadius = (int) (radius / 16 + 1);
        var loaded = new ArrayList<LevelChunk>();
        ChunkUtil.forEachLoadedChunk(level, loaded::add);
        var position = new BlockPos.MutableBlockPos();
        for (var chunk : loaded) {
            int chunkX = chunk.getPos().x(), chunkZ = chunk.getPos().z();
            if (Math.abs((long) chunkX - centerX) > chunkRadius
                    || Math.abs((long) chunkZ - centerZ) > chunkRadius) continue;
            if (random.nextInt(51) >= 2) continue;
            if (!visited.add(ChunkPos.pack(chunkX, chunkZ))) continue;
            if (!admitted(level, chunk, chunkX, chunkZ)) continue;
            int blockX = (chunkX << 4) + random.nextInt(16),
                    blockZ = (chunkZ << 4) + random.nextInt(16);
            if (Math.hypot(x - blockX - .5, z - blockZ - .5) > radius) continue;
            int y =
                    Math.min(
                            level.getMaxY(),
                            chunk.getHeight(Heightmap.Types.WORLD_SURFACE, blockX & 15, blockZ & 15)
                                    + 1);
            position.set(blockX, y, blockZ);
            while (y >= level.getMinY() && chunk.getBlockState(position).canBeReplaced())
                position.setY(--y);
            if (++y > level.getMaxY()) continue;
            position.setY(y);
            var layer = ModBlocks.FALLOUT.get().defaultBlockState();
            if (layer.canSurvive(level, position))
                level.setBlock(position, layer, Block.UPDATE_ALL);
        }
    }

    private static boolean admitted(ServerLevel level, LevelChunk chunk, int x, int z) {
        if (ChunkUtil.liveChunkNow(level, ChunkPos.pack(x, z)) != chunk) return false;
        for (int dx = -1; dx <= 1; dx++)
            for (int dz = -1; dz <= 1; dz++) {
                if ((dx != 0 || dz != 0)
                        && ChunkUtil.liveChunkNow(level, ChunkPos.pack(x + dx, z + dz)) == null)
                    return false;
            }
        return true;
    }
}
