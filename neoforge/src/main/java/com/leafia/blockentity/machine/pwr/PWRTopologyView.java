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

package com.leafia.blockentity.machine.pwr;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.fluid.FiniteCoriumBlock;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.fluid.CursedBalecoriumBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

final class PWRTopologyView implements PWRTopology.View {
    private final ServerLevel level;

    PWRTopologyView(ServerLevel level) {
        this.level = level;
    }

    @Override
    public boolean valid(BlockPos position) {
        return level.isInWorldBounds(position);
    }

    private @Nullable BlockState state(BlockPos position) {
        var chunk = ChunkUtil.chunkIfLoaded(level, position);
        var index =
                ((com.leafia.blockentity.machine.pwr.PWRLevelAccess) (level))
                        .leafia$pwrGeometryIfPresent();
        return chunk != null
                        && chunk.getFullStatus().isOrAfter(FullChunkStatus.FULL)
                        && (index == null || index.readable(chunk.getPos()))
                ? chunk.getBlockState(position)
                : null;
    }

    @Override
    public int flags(BlockPos position) {
        BlockState state = state(position);
        if (state == null) return 0;
        int flags = PWRTopology.LOADED;
        var block = state.getBlock();
        if (block instanceof PWRPart part) flags |= PWRTopology.PART | part.pwrTopologyFlags(state);
        if (block instanceof FiniteCoriumBlock || block instanceof CursedBalecoriumBlock)
            flags |= PWRTopology.FINITE_CORIUM;
        if (state.is(ModBlocks.BLOCK_CORIUM.get()) || state.is(ModBlocks.BLOCK_CORIUM_COBBLE.get()))
            flags |= PWRTopology.SOLID_CORIUM;
        if (state.isSolid()) flags |= PWRTopology.SOLID;
        return flags;
    }

    @Override
    public float resistance(BlockPos position) {
        return state(position).getBlock().getExplosionResistance();
    }
}
