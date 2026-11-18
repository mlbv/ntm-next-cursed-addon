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

package com.leafia.hazard.type;

import com.hbm.blocks.ModBlocks;
import com.hbm.handler.radiation.RadiationSystemNT;
import com.hbm.hazard.type.HazardTypeContaminating;
import com.leafia.hazard.CursedContaminationTerrain;
import com.leafia.hazard.CursedHazardData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;

public final class CursedContaminatingHazard extends HazardTypeContaminating {
    @Override
    protected boolean enabled() {
        return CursedHazardData.ENABLE_CONTAMINATION_ON_GROUND.get();
    }

    @Override
    public void onDropped(ItemEntity item, float base) {
        if (!enabled() || !(item.level() instanceof ServerLevel level) || !item.onGround()) return;
        var pos = BlockPos.containing(item.getX(), item.getY() + .5, item.getZ());
        var floor = pos.below();
        var block = level.getBlockState(floor).getBlock();
        if (CursedContaminationTerrain.isClean(block)) {
            if (block == ModBlocks.TILE_LAB.get() && level.getRandom().nextInt(2000) == 0)
                level.setBlock(
                        floor,
                        ModBlocks.TILE_LAB_CRACKED.get().defaultBlockState(),
                        Block.UPDATE_ALL);
            else if (block == ModBlocks.TILE_LAB_CRACKED.get()
                    && level.getRandom().nextInt(10000) == 0)
                level.setBlock(
                        floor,
                        ModBlocks.TILE_LAB_BROKEN.get().defaultBlockState(),
                        Block.UPDATE_ALL);
            return;
        }
        int radius = computeRadius(base);
        if (radius > 1) {
            RadiationSystemNT.incrementRad(level, pos, base);
            CursedContaminationTerrain.waste(level, pos, radius);
        }
        item.discard();
    }
}
