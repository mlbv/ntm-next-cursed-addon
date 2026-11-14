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

package com.leafia.blocks.network;

import com.hbm.interfaces.LookOverlay;
import com.hbm.interfaces.ToolType;
import com.hbm.inventory.BlockMenus;
import com.hbm.items.tool.ToolingItem;
import com.leafia.blockentity.network.DuctGaugeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class DuctGaugeBlock extends DuctEquipmentBlock {
    public DuctGaugeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DuctGaugeBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack held,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        if (!(held.getItem() instanceof ToolingItem tool)
                || tool.getToolType() != ToolType.SCREWDRIVER) return InteractionResult.PASS;
        if (level instanceof ServerLevel && !player.isSpectator()) {
            var gauge = (DuctGaugeBlockEntity) level.getBlockEntity(pos);
            gauge.syncTo((ServerPlayer) player);
            BlockMenus.open(player, gauge);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void buildLookOverlay(Level level, BlockPos pos, LookOverlay info) {
        super.buildLookOverlay(level, pos, info);
        var gauge = (DuctGaugeBlockEntity) level.getBlockEntity(pos);
        info.row(Component.translatable("gui.leafia.fluid_duct_gauge.rate", gauge.flowPerSecond()));
    }

    public void restoreNode(ServerLevel level, BlockPos pos, BlockState state) {
        createNodes(level, pos, state);
    }
}
