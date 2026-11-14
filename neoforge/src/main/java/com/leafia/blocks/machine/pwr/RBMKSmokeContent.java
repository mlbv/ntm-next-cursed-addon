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

package com.leafia.blocks.machine.pwr;

import com.hbm.blockentity.machine.rbmk.RbmkParams;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.fluid.FiniteCoriumBlock;
import com.hbm.items.CreativeContents;
import com.leafia.blockentity.machine.pwr.PWRDebrisRay;
import com.leafia.blockentity.machine.pwr.RBMKSmokeBlockEntity;
import com.leafia.blocks.CursedBlocks;
import com.leafia.blocks.fluid.CursedBalecoriumBlock;
import com.leafia.items.CursedCreativeContents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public final class RBMKSmokeContent {

    private RBMKSmokeContent() {}

    public static void register() {
        CursedCreativeContents.append(
                CreativeContents.Tab.MACHINES,
                () -> new ItemStack(CursedBlocks.PRIBRIS_SMOKE.get()));
    }

    public static void afterMeltdown(
            ServerLevel level,
            BlockPos core,
            int minX,
            int maxX,
            int minZ,
            int maxZ,
            double centerX,
            double centerZ) {
        float scale = ((maxX - minX) + (maxZ - minZ)) / 2F / 2F;
        for (int y = core.getY() + RbmkParams.heightAboveCore() + 1; y >= level.getMinY(); y--) {
            BlockPos position = BlockPos.containing(centerX, y, centerZ);
            var state = PWRDebrisRay.state(level, position);
            if (state == null) return;
            if (state.is(ModBlocks.RBMK_DEBRIS.get())
                    || state.is(ModBlocks.RBMK_DEBRIS_BURNING.get())
                    || state.is(ModBlocks.RBMK_DEBRIS_RADIATING.get())
                    || state.is(ModBlocks.RBMK_DEBRIS_DIGAMMA.get())
                    || state.getBlock() instanceof RBMKSmokeBlock
                    || state.getBlock() instanceof FiniteCoriumBlock
                    || state.getBlock() instanceof CursedBalecoriumBlock) {
                level.setBlock(
                        position,
                        CursedBlocks.PRIBRIS_SMOKE.get().defaultBlockState(),
                        Block.UPDATE_ALL);
                ((RBMKSmokeBlockEntity) level.getBlockEntity(position)).scale(scale);
                return;
            }
        }
    }
}
