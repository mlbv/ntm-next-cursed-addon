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

package com.leafia.blocks.machine.storage;

import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.leafia.blockentity.machine.storage.RackBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class RackBlock extends MultiblockCoreBlock implements EntityBlock {
    public RackBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RackBlockEntity(pos, state);
    }

    public static int slot(Direction facing, BlockPos core, Vec3 hit) {
        double dx = hit.x - core.getX() - .5;
        double dz = hit.z - core.getZ() - .5;
        double x =
                switch (facing) {
                    case NORTH -> -dx;
                    case SOUTH -> dx;
                    case WEST -> dz;
                    case EAST -> -dz;
                    default -> throw new IllegalArgumentException("Vertical rack facing");
                };
        return (x <= 0 ? 0 : 1) + (hit.y - core.getY() >= 1.5 ? 2 : 0);
    }

    @Override
    protected InteractionResult useAtCore(
            BlockState state, Level level, BlockPos core, Player player, BlockHitResult hit) {
        return use(ItemStack.EMPTY, state, level, core, player, hit);
    }

    @Override
    protected InteractionResult useItemOnAtCore(
            ItemStack held,
            BlockState state,
            Level level,
            BlockPos core,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        return use(held, state, level, core, player, hit);
    }

    private InteractionResult use(
            ItemStack held,
            BlockState state,
            Level level,
            BlockPos core,
            Player player,
            BlockHitResult hit) {
        if (level.isClientSide() || player.isSpectator()) return InteractionResult.SUCCESS;
        RackBlockEntity rack = (RackBlockEntity) level.getBlockEntity(core);
        int slot = slot(state.getValue(FACING), core, hit.getLocation());
        if (!rack.crate(slot).isEmpty()) {
            if (player.isShiftKeyDown() && held.isEmpty()) {
                ItemStack removed = rack.removeCrate(slot);
                player.getInventory().placeItemBackInInventory(removed, Prediction.SERVER_ONLY);
            } else rack.openCrate(player, slot);
        } else if (rack.storeCrate(held, slot)) held.shrink(1);
        return InteractionResult.SUCCESS;
    }
}
