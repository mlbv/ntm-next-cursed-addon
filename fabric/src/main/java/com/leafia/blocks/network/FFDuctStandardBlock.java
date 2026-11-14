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
import com.hbm.inventory.fluid.FluidStackNTM;
import com.hbm.items.ModDataComponents;
import com.hbm.uninos.graph.PhysicalGraph;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.network.FFDuctBlockEntity;
import com.leafia.blockentity.network.FFPhysicalConnections;
import com.leafia.blocks.CursedBlocks;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public final class FFDuctStandardBlock extends FFDuctBlock implements CapabilityDependentShape {
    public static final IntegerProperty STYLE = IntegerProperty.create("style", 0, 2);
    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final BooleanProperty DOWN = BlockStateProperties.DOWN;
    public static final Map<Direction, BooleanProperty> SIDES = PipeBlock.PROPERTY_BY_DIRECTION;
    private static final VoxelShape[] COLLISION = collisions();
    private static final VoxelShape[] OUTLINE = outlines();

    public FFDuctStandardBlock(Properties properties) {
        super(CapabilityDependentShape.deferShapeToFullChunk(properties));
        var state = stateDefinition.any().setValue(STYLE, 0);
        for (var side : SIDES.values()) state = state.setValue(side, false);
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STYLE);
        builder.add(SIDES.values().toArray(BooleanProperty[]::new));
    }

    public static ItemStack stack(int style) {
        var stack = new ItemStack(CursedBlocks.FF_DUCT.get());
        stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(STYLE, style));
        return stack;
    }

    private static Fluid fluid(LevelReader view, BlockPos position) {
        return view instanceof Level level
                        && ChunkUtil.blockEntityIfLoaded(level, position)
                                instanceof FFDuctBlockEntity duct
                ? duct.fluidType()
                : Fluids.EMPTY;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var state = defaultBlockState();
        for (var side : Direction.VALUES)
            state =
                    state.setValue(
                            SIDES.get(side),
                            FFPhysicalConnections.contact(
                                    context.getLevel(),
                                    context.getClickedPos(),
                                    side,
                                    Fluids.EMPTY));
        return state;
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            LevelReader level,
            ScheduledTickAccess ticks,
            BlockPos position,
            Direction side,
            BlockPos neighbor,
            BlockState neighborState,
            RandomSource random) {
        boolean joined =
                FFPhysicalConnections.contact(level, position, side, fluid(level, position));
        return level.isClientSide()
                ? PhysicalGraph.predictArm(state, SIDES.get(side), neighborState, joined)
                : state.setValue(SIDES.get(side), joined);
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
        if (level instanceof ServerLevel server) PhysicalGraph.redraw(state, server, position);
    }

    @Override
    public void setPlacedBy(
            Level level,
            BlockPos position,
            BlockState state,
            @Nullable LivingEntity placer,
            ItemStack stack) {
        super.setPlacedBy(level, position, state, placer, stack);
        if (!level.isClientSide()) {
            var marker = stack.get(ModDataComponents.FLUID_CONTENT.get());
            if (marker != null)
                ((FFDuctBlockEntity) level.getBlockEntity(position)).fluidType(marker.type());
        }
    }

    @Override
    protected ItemStack getCloneItemStack(
            LevelReader level, BlockPos position, BlockState state, boolean includeData) {
        var result = stack(state.getValue(STYLE));
        var fluid = fluid(level, position);
        if (fluid != Fluids.EMPTY)
            result.set(ModDataComponents.FLUID_CONTENT.get(), new FluidStackNTM(fluid, 0));
        return result;
    }

    @Override
    protected VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos position, CollisionContext context) {
        return OUTLINE[mask(state)];
    }

    @Override
    protected VoxelShape getCollisionShape(
            BlockState state, BlockGetter level, BlockPos position, CollisionContext context) {
        return COLLISION[mask(state)];
    }

    public static int mask(BlockState state) {
        int mask = 0;
        for (var side : Direction.VALUES)
            if (state.getValue(SIDES.get(side))) mask |= 1 << side.ordinal();
        return mask;
    }

    private static boolean oneAxis(int mask, Direction first, Direction second) {
        return mask != 0 && (mask & ~((1 << first.ordinal()) | (1 << second.ordinal()))) == 0;
    }

    private static VoxelShape[] collisions() {
        var arm = new VoxelShape[6];
        arm[Direction.DOWN.ordinal()] =
                Shapes.box(5 / 16D, 0, 5 / 16D, 11 / 16D, 5 / 16D, 11 / 16D);
        arm[Direction.UP.ordinal()] = Shapes.box(5 / 16D, 11 / 16D, 5 / 16D, 11 / 16D, 1, 11 / 16D);
        arm[Direction.NORTH.ordinal()] =
                Shapes.box(5 / 16D, 5 / 16D, 0, 11 / 16D, 11 / 16D, 5 / 16D);
        arm[Direction.SOUTH.ordinal()] =
                Shapes.box(5 / 16D, 5 / 16D, 11 / 16D, 11 / 16D, 11 / 16D, 1);
        arm[Direction.WEST.ordinal()] =
                Shapes.box(0, 5 / 16D, 5 / 16D, 5 / 16D, 11 / 16D, 11 / 16D);
        arm[Direction.EAST.ordinal()] =
                Shapes.box(11 / 16D, 5 / 16D, 5 / 16D, 1, 11 / 16D, 11 / 16D);
        var core = Shapes.box(5 / 16D, 5 / 16D, 5 / 16D, 11 / 16D, 11 / 16D, 11 / 16D);
        var result = new VoxelShape[64];
        for (int mask = 0; mask < 64; mask++) {
            if (oneAxis(mask, Direction.WEST, Direction.EAST))
                result[mask] = Shapes.box(0, 5 / 16D, 5 / 16D, 1, 11 / 16D, 11 / 16D);
            else if (oneAxis(mask, Direction.DOWN, Direction.UP))
                result[mask] = Shapes.box(5 / 16D, 0, 5 / 16D, 11 / 16D, 1, 11 / 16D);
            else if (oneAxis(mask, Direction.NORTH, Direction.SOUTH))
                result[mask] = Shapes.box(5 / 16D, 5 / 16D, 0, 11 / 16D, 11 / 16D, 1);
            else {
                var shape = mask == 0 ? Shapes.empty() : core;
                for (int side = 0; side < 6; side++)
                    if (mask == 0 || (mask & (1 << side)) != 0) shape = Shapes.or(shape, arm[side]);
                result[mask] = shape;
            }
        }
        return result;
    }

    private static VoxelShape[] outlines() {
        var result = new VoxelShape[64];
        for (int mask = 0; mask < 64; mask++)
            result[mask] = mask == 0 ? Shapes.block() : Shapes.create(COLLISION[mask].bounds());
        return result;
    }

    @java.lang.Override
    protected net.minecraft.world.level.block.state.BlockState rotate(
            net.minecraft.world.level.block.state.BlockState state,
            net.minecraft.world.level.block.Rotation rotation) {
        if (rotation == net.minecraft.world.level.block.Rotation.CLOCKWISE_90)
            return state.setValue(NORTH, state.getValue(WEST))
                    .setValue(EAST, state.getValue(NORTH))
                    .setValue(SOUTH, state.getValue(EAST))
                    .setValue(WEST, state.getValue(SOUTH));
        if (rotation == net.minecraft.world.level.block.Rotation.CLOCKWISE_180)
            return state.setValue(NORTH, state.getValue(SOUTH))
                    .setValue(EAST, state.getValue(WEST))
                    .setValue(SOUTH, state.getValue(NORTH))
                    .setValue(WEST, state.getValue(EAST));
        if (rotation == net.minecraft.world.level.block.Rotation.COUNTERCLOCKWISE_90)
            return state.setValue(NORTH, state.getValue(EAST))
                    .setValue(EAST, state.getValue(SOUTH))
                    .setValue(SOUTH, state.getValue(WEST))
                    .setValue(WEST, state.getValue(NORTH));
        return state;
    }

    @java.lang.Override
    protected net.minecraft.world.level.block.state.BlockState mirror(
            net.minecraft.world.level.block.state.BlockState state,
            net.minecraft.world.level.block.Mirror mirror) {
        if (mirror == net.minecraft.world.level.block.Mirror.LEFT_RIGHT)
            return state.setValue(NORTH, state.getValue(SOUTH))
                    .setValue(SOUTH, state.getValue(NORTH));
        if (mirror == net.minecraft.world.level.block.Mirror.FRONT_BACK)
            return state.setValue(EAST, state.getValue(WEST)).setValue(WEST, state.getValue(EAST));
        return state;
    }
}
