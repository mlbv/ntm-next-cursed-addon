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

package com.leafia.blockentity.machine.turbine;

import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

public final class TurbineShafts {
    private TurbineShafts() {}

    static long[] file(ServerLevel level, TurbineCoreBlockEntity core, int length) {
        var chunks = new LongOpenHashSet();
        BlockPos origin = core.getBlockPos();
        for (int i = 0; i <= length; i++)
            chunks.add(ChunkPos.pack(origin.relative(core.direction(), i)));
        long[] filed = chunks.toLongArray();
        var index = ((com.leafia.extprop.CursedLevelState) (level)).leafia$turbineShafts();
        for (long chunk : filed)
            index.computeIfAbsent(chunk, _ -> new LongOpenHashSet())
                    .add(origin.asLong());
        return filed;
    }

    static void leave(ServerLevel level, BlockPos core, long[] filed) {
        var index = ((com.leafia.extprop.CursedLevelState) (level)).leafia$turbineShafts();
        for (long chunk : filed) {
            var owners = index.get(chunk);
            owners.remove(core.asLong());
            if (owners.isEmpty()) index.remove(chunk);
        }
    }

    public static void readable(ServerLevel level, long chunk) {
        var owners =
                ((com.leafia.extprop.CursedLevelState) (level)).leafia$turbineShafts().get(chunk);
        if (owners == null) return;
        for (long owner : owners.toLongArray()) {
            var held =
                    MultiblockCoreBlock.readableChunk(
                            level, BlockPos.getX(owner), BlockPos.getZ(owner));
            if (held != null)
                ((TurbineCoreBlockEntity) held.getBlockEntity(BlockPos.of(owner)))
                        .chunkReadable(chunk);
        }
    }
}
