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

package com.leafia.blocks.generic;

import com.leafia.blocks.CursedBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class CursedAsphalts {

    private CursedAsphalts() {}

    public static void register() {}

    public static InteractionResult paint(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            InteractionHand hand,
            BlockHitResult hit) {
        if (!(stack.getItem() instanceof DyeItem)
                || stack.get(DataComponents.DYE) != DyeColor.WHITE) return InteractionResult.PASS;
        int mask =
                state.getBlock() instanceof PaintedAsphaltBlock
                        ? state.getValue(PaintedAsphaltBlock.PATTERN).mask()
                        : 0;
        double x = hit.getLocation().x - pos.getX() - 0.5;
        double z = hit.getLocation().z - pos.getZ() - 0.5;
        boolean xAxis = Math.abs(x) > Math.abs(z);
        if (hand == InteractionHand.OFF_HAND) mask |= xAxis ? 32 : 16;
        else if (xAxis) mask |= x > 0 ? 1 : 2;
        else mask |= z < 0 ? 8 : 4;
        if (!level.isClientSide()) {
            level.setBlock(
                    pos,
                    CursedBlocks.ASPHALT_LINED
                            .get()
                            .defaultBlockState()
                            .setValue(PaintedAsphaltBlock.PATTERN, AsphaltPattern.fromMask(mask)),
                    Block.UPDATE_ALL);
        }
        return InteractionResult.SUCCESS;
    }
}
