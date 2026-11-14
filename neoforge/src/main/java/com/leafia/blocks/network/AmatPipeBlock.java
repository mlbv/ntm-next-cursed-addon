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

import com.hbm.blocks.TickingEntityBlock;
import com.hbm.blocks.network.FluidDuctBlock;
import com.hbm.blocks.network.FluidPipeBlock;
import com.hbm.interfaces.LookOverlay;
import com.hbm.uninos.graph.PhysicalGraph;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.network.AmatDuctBlockEntity;
import com.leafia.blockentity.network.AmatDuctOperations;
import com.leafia.blockentity.network.AmatGraph;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public final class AmatPipeBlock extends FluidPipeBlock implements TickingEntityBlock {
    private static final VoxelShape[] COLLISION = collisions(), OUTLINE = outlines();

    public AmatPipeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new AmatDuctBlockEntity(position, state);
    }

    @Override
    protected void createNodes(ServerLevel level, BlockPos position, BlockState state) {
        AmatDuctOperations.create(level, position);
    }

    @Override
    protected void destroyNodes(ServerLevel level, BlockPos position) {
        AmatDuctOperations.destroy(level, position);
    }

    @Override
    public boolean hasFluidContact(
            Level level, BlockPos position, BlockState state, Direction side, Fluid fluid) {
        return AmatDuctOperations.contact(level, position, side, fluid);
    }

    @Override
    protected boolean connectsVisually(
            LevelReader level, BlockPos position, Direction side, Fluid fluid) {
        if (!(level instanceof Level world)) return false;
        var neighbor = ChunkUtil.blockStateIfLoaded(world, position.relative(side));
        if (neighbor != null
                && neighbor.getBlock() instanceof FluidDuctBlock
                && !AmatGraph.isCharged(neighbor.getBlock())) return false;
        return PhysicalGraph.fluidContact(
                level, position.relative(side), side.getOpposite(), fluid);
    }

    public static int mask(BlockState state) {
        int mask = 0;
        for (var side : Direction.VALUES)
            if (state.getValue(propertyFor(side))) mask |= 1 << side.ordinal();
        return mask;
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

    private static boolean oneAxis(int mask, Direction first, Direction second) {
        return mask != 0 && (mask & ~((1 << first.ordinal()) | (1 << second.ordinal()))) == 0;
    }

    private static VoxelShape[] collisions() {
        var arm = new VoxelShape[6];
        arm[Direction.DOWN.ordinal()] = Block.box(5, 0, 5, 11, 5, 11);
        arm[Direction.UP.ordinal()] = Block.box(5, 11, 5, 11, 16, 11);
        arm[Direction.NORTH.ordinal()] = Block.box(5, 5, 0, 11, 11, 5);
        arm[Direction.SOUTH.ordinal()] = Block.box(5, 5, 11, 11, 11, 16);
        arm[Direction.WEST.ordinal()] = Block.box(0, 5, 5, 5, 11, 11);
        arm[Direction.EAST.ordinal()] = Block.box(11, 5, 5, 16, 11, 11);
        var core = Block.box(5, 5, 5, 11, 11, 11);
        var result = new VoxelShape[64];
        for (int mask = 0; mask < 64; mask++) {
            if (oneAxis(mask, Direction.WEST, Direction.EAST))
                result[mask] = Block.box(0, 5, 5, 16, 11, 11);
            else if (oneAxis(mask, Direction.DOWN, Direction.UP))
                result[mask] = Block.box(5, 0, 5, 11, 16, 11);
            else if (oneAxis(mask, Direction.NORTH, Direction.SOUTH))
                result[mask] = Block.box(5, 5, 0, 11, 11, 16);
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

    @Override
    public java.util.@Nullable List<Component> getDebugInfo(Level level, BlockPos position) {
        return AmatDuctOperations.debug(level, position);
    }

    @Override
    public void buildLookOverlay(Level level, BlockPos position, LookOverlay info) {
        super.buildLookOverlay(level, position, info);
        AmatDuctOperations.overlay(level, position, info);
    }
}
