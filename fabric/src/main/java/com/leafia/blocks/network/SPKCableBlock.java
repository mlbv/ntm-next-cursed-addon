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

import com.hbm.blocks.CapabilityDependentShape;
import com.hbm.blocks.TickingEntityBlock;
import com.hbm.interfaces.injected.BlockEntityLifecycle;
import com.hbm.uninos.graph.LevelNodeGraph;
import com.hbm.uninos.graph.PhysicalGraph;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.leafia.blockentity.network.SPKCableBlockEntity;
import com.leafia.blockentity.network.SPKConnector;
import com.leafia.blockentity.network.SPKContracts;
import com.leafia.blockentity.network.SPKGraph;
import com.mojang.datafixers.util.Unit;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public final class SPKCableBlock extends Block
        implements TickingEntityBlock,
                BlockEntityLifecycle,
                CapabilityDependentShape,
                SPKConnector {
    public static final Map<Direction, BooleanProperty> SIDES = PipeBlock.PROPERTY_BY_DIRECTION;
    private static final VoxelShape[] SHAPES = shapes();

    public SPKCableBlock(Properties properties) {
        super(CapabilityDependentShape.deferShapeToFullChunk(properties));
        BlockState state = stateDefinition.any();
        for (BooleanProperty side : SIDES.values()) state = state.setValue(side, false);
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SIDES.values().toArray(BooleanProperty[]::new));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new SPKCableBlockEntity(position, state);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction direction : Direction.VALUES)
            state =
                    state.setValue(
                            SIDES.get(direction),
                            connects(context.getLevel(), context.getClickedPos(), direction));
        return state;
    }

    private static boolean connects(LevelReader view, BlockPos position, Direction direction) {
        if (!DfcRuntimeData.enabled() || !(view instanceof Level level)) return false;
        BlockPos target = position.relative(direction);
        BlockState state = ChunkUtil.blockStateIfLoaded(level, target);
        return state != null
                && SPKContracts.CONNECTOR.at(level, target, state, direction.getOpposite()) != null;
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            LevelReader level,
            ScheduledTickAccess ticks,
            BlockPos position,
            Direction direction,
            BlockPos neighbor,
            BlockState neighborState,
            RandomSource random) {
        boolean connected = connects(level, position, direction);
        return level.isClientSide()
                ? PhysicalGraph.predictArm(state, SIDES.get(direction), neighborState, connected)
                : state.setValue(SIDES.get(direction), connected);
    }

    @Override
    protected void onPlace(
            BlockState state, Level level, BlockPos position, BlockState previous, boolean moved) {
        super.onPlace(state, level, position, previous, moved);
        if (DfcRuntimeData.enabled() && level instanceof ServerLevel server && !previous.is(this)) {
            SPKGraph.get(server).addNode(position.asLong(), Unit.INSTANCE, 0x3F);
            PhysicalGraph.redraw(state, server, position);
        }
    }

    @Override
    public void hbm$blockEntityLoaded(ServerLevel level, BlockEntity entity) {
        if (!DfcRuntimeData.enabled()) return;
        SPKGraph.get(level).addNode(entity.getBlockPos().asLong(), Unit.INSTANCE, 0x3F);
        PhysicalGraph.redraw(entity.getBlockState(), level, entity.getBlockPos());
        PhysicalGraph.refreshAround(level, entity.getBlockPos());
    }

    @Override
    protected void neighborChanged(
            BlockState state,
            Level level,
            BlockPos position,
            Block changed,
            @Nullable Orientation orientation,
            boolean moved) {
        super.neighborChanged(state, level, position, changed, orientation, moved);
        if (level instanceof ServerLevel server) {
            PhysicalGraph.redraw(state, server, position);
            LevelNodeGraph.invalidateEndpointsAt(server, position);
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(
            BlockState state, ServerLevel level, BlockPos position, boolean moved) {
        super.affectNeighborsAfterRemoval(state, level, position, moved);
        SPKGraph.get(level).removeNode(position.asLong());
    }

    @Override
    protected VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos position, CollisionContext context) {
        return SHAPES[mask(state)];
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        BlockState result = state;
        for (Direction direction : Direction.VALUES)
            result =
                    result.setValue(
                            SIDES.get(rotation.rotate(direction)),
                            state.getValue(SIDES.get(direction)));
        return result;
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        BlockState result = state;
        for (Direction direction : Direction.VALUES)
            result =
                    result.setValue(
                            SIDES.get(mirror.mirror(direction)),
                            state.getValue(SIDES.get(direction)));
        return result;
    }

    public static int mask(BlockState state) {
        int mask = 0;
        for (Direction direction : Direction.VALUES)
            if (state.getValue(SIDES.get(direction))) mask |= 1 << direction.ordinal();
        return mask;
    }

    public static boolean straight(int mask) {
        return mask == ((1 << Direction.DOWN.ordinal()) | (1 << Direction.UP.ordinal()))
                || mask == ((1 << Direction.NORTH.ordinal()) | (1 << Direction.SOUTH.ordinal()))
                || mask == ((1 << Direction.WEST.ordinal()) | (1 << Direction.EAST.ordinal()));
    }

    private static VoxelShape[] shapes() {
        VoxelShape[] shapes = new VoxelShape[64];
        for (int mask = 0; mask < shapes.length; mask++) {
            double minX = (mask & 1 << Direction.WEST.ordinal()) != 0 ? 0 : 11 / 32D;
            double minY = (mask & 1 << Direction.DOWN.ordinal()) != 0 ? 0 : 11 / 32D;
            double minZ = (mask & 1 << Direction.NORTH.ordinal()) != 0 ? 0 : 11 / 32D;
            double maxX = (mask & 1 << Direction.EAST.ordinal()) != 0 ? 1 : 21 / 32D;
            double maxY = (mask & 1 << Direction.UP.ordinal()) != 0 ? 1 : 21 / 32D;
            double maxZ = (mask & 1 << Direction.SOUTH.ordinal()) != 0 ? 1 : 21 / 32D;
            shapes[mask] = Shapes.box(minX, minY, minZ, maxX, maxY, maxZ);
        }
        return shapes;
    }
}
