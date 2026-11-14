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

import com.hbm.capability.MachineCaps;
import com.hbm.interfaces.LookOverlay;
import com.hbm.interfaces.ToolType;
import com.hbm.items.tool.ToolingItem;
import com.hbm.registration.Reg;
import com.hbm.sound.ModSounds;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.pwr.PWRFuelBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.client.LeafiaFuelTooltip;
import com.leafia.items.machine.LeafiaFuelItem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

public final class PWRFuelBlock extends PWRColumnBlock {
    public PWRFuelBlock(Properties properties, boolean modern) {
        super(properties, Kind.FUEL, modern);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new PWRFuelBlockEntity(CursedBlockEntities.LWR_ELEMENT.get(), position, state);
    }

    @Override
    public MachineCaps caps() {
        return MachineCaps.of(CursedBlockEntities.LWR_ELEMENT).items().fluidOut().selfProvided();
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        return state.getValue(STACKED) ? null : Reg.ticker(type, level.isClientSide());
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack held,
            BlockState state,
            Level level,
            BlockPos position,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        var top = top(level, position);
        if (top == null
                || !(ChunkUtil.blockEntityIfLoaded(level, top)
                        instanceof PWRFuelBlockEntity entity)) return InteractionResult.PASS;
        ItemStack stored = entity.getItem(0);
        if (held.isEmpty()) return InteractionResult.PASS;
        if (stored.isEmpty()) {
            if (held.getItem() instanceof ToolingItem || !entity.canPlaceItem(0, held))
                return InteractionResult.PASS;
            if (!level.isClientSide()) {
                entity.setItem(0, held.copyAndClear());
                level.playSound(null, top, ModSounds.UPGRADE_PLUG.get(), SoundSource.BLOCKS, 1, 1);
            }
            return InteractionResult.SUCCESS;
        }
        if (!(held.getItem() instanceof ToolingItem tool)
                || tool.getToolType() != ToolType.SCREWDRIVER) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            ItemStack detached = entity.removeItemNoUpdate(0);
            player.getInventory().placeItemBackInInventory(detached, Prediction.SERVER_ONLY);
            held.hurtAndBreak(1, player, hand);
            level.playSound(null, top, ModSounds.LOCK_HANG.get(), SoundSource.BLOCKS, .85F, 1);
            level.playSound(null, top, ModSounds.PIPE_PLACED.get(), SoundSource.BLOCKS, .65F, .8F);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void buildLookOverlay(Level level, BlockPos position, LookOverlay info) {
        var top = top(level, position);
        if (top == null
                || !(ChunkUtil.blockEntityIfLoaded(level, top)
                        instanceof PWRFuelBlockEntity entity)) return;
        info.title(getName(), 0xFF55FF, 0x3F153F);
        var stack = entity.getItem(0);
        if (stack.isEmpty()) info.row(Component.translatable("tile.lwr_element.overlay.empty"));
        else {
            info.row(stack.getHoverName());
            if (stack.getItem() instanceof LeafiaFuelItem rod)
                LeafiaFuelTooltip.append(rod, stack, info::row);
        }
        info.row(entity.statusText());
        if (entity.rescueAvailable())
            info.row(Component.translatable("leafia.pwr.recovery.drain"), 0xFFAA00);
    }
}
