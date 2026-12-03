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

import com.hbm.world.biome.NtmBiomes;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public final class SoliniumBiomes {
    private SoliniumBiomes() {}

    public static void restoreColumn(ServerLevel level, BlockPos position) {
        var chunk =
                level.getChunk(position.getX() >> 4, position.getZ() >> 4, ChunkStatus.FULL, false);
        if (chunk == null) return;
        int targetX = QuartPos.fromBlock(position.getX()),
                targetZ = QuartPos.fromBlock(position.getZ());
        if (!NtmBiomes.isCrater(
                chunk.getNoiseBiome(targetX, QuartPos.fromBlock(position.getY()), targetZ))) return;
        var source = level.getChunkSource().getGenerator().getBiomeSource();
        var random = level.getChunkSource().randomState();
        var generated = source.createCachingResolver(random);
        chunk.fillBiomesFromNoise(
                (x, y, z) ->
                        x == targetX && z == targetZ
                                ? generated.getNoiseBiome(x, y, z)
                                : chunk.getNoiseBiome(x, y, z));
        chunk.markUnsaved();
        level.getChunkSource().chunkMap.resendBiomesForChunks(List.of(chunk));
    }
}
