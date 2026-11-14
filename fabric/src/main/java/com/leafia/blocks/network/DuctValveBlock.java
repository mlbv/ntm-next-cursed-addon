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

import com.hbm.api.fluidmk2.FluidPipeGraph;
import com.hbm.items.machine.FluidIdentifierItem;
import com.hbm.sound.ModSounds;
import com.leafia.blockentity.network.DuctValveBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

public final class DuctValveBlock extends DuctEquipmentBlock {
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    private final boolean redstone;

    public DuctValveBlock(Properties properties, boolean redstone) {
        super(properties);
        this.redstone = redstone;
        registerDefaultState(defaultBlockState().setValue(OPEN, false));
    }

    public boolean redstone() {
        return redstone;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OPEN);
    }

    @Override
    protected int nodeMask(BlockState state) {
        return state.getValue(OPEN) ? OPEN_ALL : 0;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DuctValveBlockEntity(pos, state);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var state = super.getStateForPlacement(context);
        return redstone
                ? state.setValue(
                        OPEN, context.getLevel().hasNeighborSignal(context.getClickedPos()))
                : state;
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
        if (redstone || held.getItem() instanceof FluidIdentifierItem)
            return InteractionResult.PASS;
        return toggle(state, level, pos);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return redstone ? InteractionResult.PASS : toggle(state, level, pos);
    }

    private InteractionResult toggle(BlockState state, Level level, BlockPos pos) {
        if (!level.isClientSide()) {
            open(level, pos, state, !state.getValue(OPEN));
            level.playSound(null, pos, ModSounds.GUN_SCREW.get(), SoundSource.BLOCKS, 1, 1);
        }
        return InteractionResult.SUCCESS;
    }

    private void open(Level level, BlockPos pos, BlockState state, boolean open) {
        if (open == state.getValue(OPEN)) return;
        level.setBlock(pos, state.setValue(OPEN, open), Block.UPDATE_CLIENTS);
        var graph = FluidPipeGraph.graphAt((ServerLevel) level, pos.asLong());
        if (graph != null) graph.updateConnections(pos.asLong(), open ? OPEN_ALL : 0);
    }

    @Override
    protected void onPlace(
            BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
        super.onPlace(state, level, pos, oldState, moved);
        if (redstone && level instanceof ServerLevel && !oldState.is(this))
            open(level, pos, state, level.hasNeighborSignal(pos));
    }

    @Override
    protected void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block neighbor,
            @Nullable Orientation orientation,
            boolean moved) {
        super.neighborChanged(state, level, pos, neighbor, orientation, moved);
        if (redstone && level instanceof ServerLevel)
            open(level, pos, state, level.hasNeighborSignal(pos));
    }

    public void restoreNode(ServerLevel level, BlockPos pos, BlockState state) {
        createNodes(level, pos, state);
    }
}
