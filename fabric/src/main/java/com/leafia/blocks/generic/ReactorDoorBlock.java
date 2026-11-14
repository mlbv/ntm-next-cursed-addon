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

import com.hbm.blocks.generic.GenericDoorBlock;
import com.hbm.interfaces.ToolType;
import com.leafia.blockentity.ReactorDoorBlockEntity;
import com.leafia.client.render.ReactorDoor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class ReactorDoorBlock extends GenericDoorBlock {
    public ReactorDoorBlock(Properties properties) {
        super(properties, ReactorDoor.KIND, true);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new ReactorDoorBlockEntity(position, state);
    }

    @Override
    public boolean onToolUse(
            Level level,
            Player player,
            BlockPos pos,
            @Nullable Direction side,
            Vec3 hit,
            ToolType tool) {
        if (tool != ToolType.SCREWDRIVER
                || !player.isShiftKeyDown()
                || !(level.getBlockEntity(pos) instanceof ReactorDoorBlockEntity door))
            return false;
        var paint = paint(player.getOffhandItem());
        if (paint == null) return super.onToolUse(level, player, pos, side, hit, tool);
        if (!level.isClientSide()) door.paint(frontRow(pos, side, hit, door.getFacing()), paint);
        return true;
    }

    static @Nullable BlockState paint(ItemStack held) {
        if (!(held.getItem() instanceof BlockItem item)) return null;
        var state =
                held.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY)
                        .apply(item.getBlock().defaultBlockState());
        return state.getRenderShape() == RenderShape.MODEL ? state : null;
    }

    static boolean frontRow(BlockPos core, @Nullable Direction side, Vec3 hit, Direction facing) {
        var clicked =
                side == null
                        ? core
                        : BlockPos.containing(
                                hit.x - side.getStepX() * 1E-4,
                                hit.y - side.getStepY() * 1E-4,
                                hit.z - side.getStepZ() * 1E-4);
        return (clicked.getX() - core.getX()) * facing.getStepX()
                        + (clicked.getZ() - core.getZ()) * facing.getStepZ()
                >= 0;
    }
}
