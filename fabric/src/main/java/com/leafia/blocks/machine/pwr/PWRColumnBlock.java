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

import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.pwr.PWRNeutronMap;
import com.leafia.blockentity.machine.pwr.PWRTopology;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;

public abstract class PWRColumnBlock extends PWRComponentBlock {
    public enum Kind {
        FUEL,
        CONTROL
    }

    public static final BooleanProperty STACKED = BooleanProperty.create("stacked");
    public final Kind kind;
    public final boolean modern;

    protected PWRColumnBlock(Properties properties, Kind kind, boolean modern) {
        super(properties);
        this.kind = kind;
        this.modern = modern;
        registerDefaultState(stateDefinition.any().setValue(STACKED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STACKED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var above =
                ChunkUtil.blockStateIfLoaded(context.getLevel(), context.getClickedPos().above());
        return defaultBlockState().setValue(STACKED, above != null && sameFamily(above));
    }

    public boolean sameFamily(BlockState state) {
        return state.getBlock() instanceof PWRColumnBlock other && other.kind == kind;
    }

    public @Nullable BlockPos top(Level level, BlockPos position) {
        BlockPos current = position;
        while (level.isInWorldBounds(current.above())) {
            var above = ChunkUtil.blockStateIfLoaded(level, current.above());
            if (above == null) return null;
            if (!sameFamily(above)) return current;
            current = current.above();
        }
        return current;
    }

    public int height(Level level, BlockPos top) {
        int height = 1;
        BlockPos position = top.below();
        while (level.isInWorldBounds(position)) {
            var below = ChunkUtil.blockStateIfLoaded(level, position);
            if (below == null) return 0;
            if (!sameFamily(below)) break;
            height++;
            position = position.below();
        }
        return height;
    }

    private void stack(Level level, BlockPos position) {
        if (!(level instanceof ServerLevel)) return;
        var current = ChunkUtil.blockStateIfLoaded(level, position);
        if (current == null || !current.is(this)) return;
        var above =
                level.isInWorldBounds(position.above())
                        ? ChunkUtil.blockStateIfLoaded(level, position.above())
                        : Blocks.AIR.defaultBlockState();
        if (above == null) return;
        if (sameFamily(above) && !above.is(this)) {
            level.destroyBlock(position, true);
            return;
        }
        boolean stacked = sameFamily(above);
        if (current.getValue(STACKED) != stacked)
            level.setBlock(position, current.setValue(STACKED, stacked), Block.UPDATE_ALL);
    }

    @Override
    protected void onPlace(
            BlockState state, Level level, BlockPos position, BlockState previous, boolean moved) {
        stack(level, position);
        super.onPlace(state, level, position, previous, moved);
    }

    @Override
    protected void neighborChanged(
            BlockState state,
            Level level,
            BlockPos position,
            Block block,
            @Nullable Orientation orientation,
            boolean moved) {
        stack(level, position);
        super.neighborChanged(state, level, position, block, orientation, moved);
    }

    @Override
    public void hbm$blockEntityLoaded(ServerLevel level, BlockEntity entity) {
        stack(level, entity.getBlockPos());
        if (entity.isRemoved()) return;
        entity.setBlockState(ChunkUtil.blockStateIfLoaded(level, entity.getBlockPos()));
        super.hbm$blockEntityLoaded(level, entity);
    }

    @Override
    public int pwrTopologyFlags(BlockState state) {
        int flag = kind == Kind.FUEL ? PWRTopology.FUEL : PWRTopology.CONTROL;
        return PWRTopology.DISPLAY
                | flag
                | (state.getValue(STACKED) ? 0 : PWRTopology.ACTIVE | PWRTopology.CANDIDATE);
    }

    @Override
    public int pwrNeutronFlags(BlockState state) {
        return (kind == Kind.FUEL ? PWRNeutronMap.FUEL : PWRNeutronMap.CONTROL)
                | (state.getValue(STACKED) ? 0 : PWRNeutronMap.TOP);
    }
}
