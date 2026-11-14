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

package com.leafia.entity.effect;

import com.hbm.util.ChunkUtil;
import com.hbm.util.ConcurrentBitSet;
import com.hbm.util.LocalBlockIndex;
import com.hbm.util.SectionSnapshot;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class FolkvangrCarver {
    private FolkvangrCarver() {}

    public static void carve(
            ServerLevel level, BlockPos center, int radius, int chunkX, int chunkZ) {
        var chunk = level.getChunk(chunkX, chunkZ);
        int count = chunk.getSections().length;
        if (count > 64) throw new IllegalStateException("Folkvangr dimension exceeds 64 sections");
        long observed = count == 64 ? -1L : (1L << count) - 1;
        var snapshot = SectionSnapshot.capture(chunk, observed);
        var removed = new Long2ObjectOpenHashMap<BlockState>();
        var edges = new LongArrayList();
        long changed = 0;
        for (int section = 0; section < count; section++) {
            if (snapshot.sections[section].hasOnlyAir()) continue;
            var mask = new ConcurrentBitSet(4096);
            int baseY = level.getMinY() + section * 16;
            for (int x = 0; x < 16; x++)
                for (int z = 0; z < 16; z++) {
                    long dx = (long) (chunkX * 16 + x) - center.getX(),
                            dz = (long) (chunkZ * 16 + z) - center.getZ();
                    double squared = (double) radius * radius - dx * dx - dz * dz;
                    if (squared <= 1) continue;
                    int half = (int) Math.sqrt(squared - 1),
                            first =
                                    Math.max(
                                            level.getMinY() + 1,
                                            Math.max(baseY, center.getY() - half)),
                            last = Math.min(baseY + 15, center.getY() + half);
                    for (int y = first; y <= last; y++)
                        mask.set(LocalBlockIndex.pack(x, y & 15, z));
                }
            if (ChunkUtil.carveSnapshot(
                    level, chunkX, chunkZ, section, snapshot, mask, edges, removed))
                changed |= 1L << section;
        }
        if (removed.isEmpty()) return;
        if (!snapshot.publish())
            throw new IllegalStateException("Synchronous Folkvangr carve lost section ownership");
        var air = Blocks.AIR.defaultBlockState();
        var light = new LongArrayList();
        for (var entry : removed.long2ObjectEntrySet()) {
            var at = BlockPos.of(entry.getLongKey());
            var old = entry.getValue();
            if (old.hasBlockEntity())
                ChunkUtil.replaceEmptied(level, at, air, Block.UPDATE_CLIENTS);
            else if (ChunkUtil.postCarveBlockUpdate(level, chunk, at, old, air))
                light.add(entry.getLongKey());
        }
        var lighting = ChunkUtil.updateLight(level, chunk, light, changed);
        ChunkUtil.broadcastWholesaleResend(level, chunk.getPos().pack(), lighting);
    }
}
