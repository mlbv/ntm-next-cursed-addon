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

package com.leafia.handler.seismic;

import com.hbm.handler.radiation.RadiationSystemNT;
import com.hbm.handler.threading.TargetPoint;
import com.hbm.packet.PacketWire;
import com.hbm.util.ChunkUtil;
import com.leafia.packet.SeismicCollapsePayload;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

public final class ImpactSeismic {
    private ImpactSeismic() {}

    public static void selectedChunk(ServerLevel level, LevelChunk chunk) {
        var pos = new BlockPos.MutableBlockPos();
        int minX = chunk.getPos().getMinBlockX(), minZ = chunk.getPos().getMinBlockZ();
        for (int x = 0; x < 16; x++)
            for (int z = 0; z < 16; z++)
                for (int y = level.getMinY(); y <= level.getMaxY(); y++) {
                    pos.set(minX + x, y, minZ + z);
                    tryCollapse(level, pos, chunk.getBlockState(pos));
                }
    }

    public static void tryCollapse(ServerLevel level, BlockPos pos, BlockState state) {
        if (RadiationSystemNT.isRadResistant(state)) return;
        if (level.getRandom().nextInt(100) != 0) return;
        var below = ChunkUtil.blockStateIfLoaded(level, pos.below());
        if (below == null) return;
        boolean full = state.isCollisionShapeFullBlock(level, pos), opaque = state.isSolidRender();
        if (!below.isAir() && opaque && full) return;
        var result = StructuralIntegrity.simulate(level, pos, null);
        if (result == null || result.maxRatio() < 1) return;
        if (!full || !opaque) {
            level.destroyBlock(pos, true);
            return;
        }
        var current = pos.immutable();
        while (true) {
            var next = current.below();
            if (!level.isInsideBuildHeight(next)) break;
            var support = ChunkUtil.blockStateIfLoaded(level, next);
            if (support == null) break;
            if (!support.isAir()) {
                if (support.isSolidRender() && support.isCollisionShapeFullBlock(level, next))
                    break;
                level.destroyBlock(next, true);
            }
            current = next;
        }
        if (current.equals(pos)) return;
        level.setBlockAndUpdate(current, state);
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.playSound(
                null, current, state.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1, 1);
        PacketWire.sendToAllAround(
                new SeismicCollapsePayload(
                        level.dimension().identifier(),
                        pos.getX(),
                        pos.getY(),
                        current.getY(),
                        pos.getZ()),
                new TargetPoint(level, pos.getX(), pos.getY(), pos.getZ(), 128));
    }
}
