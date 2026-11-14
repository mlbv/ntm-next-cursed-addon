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

import java.util.function.UnaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CatwalkRailingBlock extends Block {
    public static final BooleanProperty POS_X = BooleanProperty.create("pos_x"),
            POS_Z = BooleanProperty.create("pos_z"),
            NEG_X = BooleanProperty.create("neg_x"),
            NEG_Z = BooleanProperty.create("neg_z");
    public static final int MASK_POS_X = 1,
            MASK_POS_Z = 1 << 1,
            MASK_NEG_X = 1 << 2,
            MASK_NEG_Z = 1 << 3;
    private static final double LAYER = .5 / 16;
    private static final VoxelShape[] ARMS = new VoxelShape[16];

    static {
        for (int mask = 0; mask < 16; mask++) {
            VoxelShape shape = Shapes.empty();
            if ((mask & MASK_POS_X) != 0)
                shape = Shapes.or(shape, Shapes.box(1 - LAYER, 0, 0, 1, 1, 1));
            if ((mask & MASK_POS_Z) != 0)
                shape = Shapes.or(shape, Shapes.box(0, 0, 1 - LAYER, 1, 1, 1));
            if ((mask & MASK_NEG_X) != 0)
                shape = Shapes.or(shape, Shapes.box(0, 0, 0, LAYER, 1, 1));
            if ((mask & MASK_NEG_Z) != 0)
                shape = Shapes.or(shape, Shapes.box(0, 0, 0, 1, 1, LAYER));
            ARMS[mask] = shape.optimize();
        }
    }

    public CatwalkRailingBlock(Properties properties) {
        super(properties);
        registerDefaultState(
                stateDefinition
                        .any()
                        .setValue(POS_X, false)
                        .setValue(POS_Z, false)
                        .setValue(NEG_X, false)
                        .setValue(NEG_Z, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POS_X, POS_Z, NEG_X, NEG_Z);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState()
                .setValue(POS_X, true)
                .setValue(POS_Z, true)
                .setValue(NEG_X, true)
                .setValue(NEG_Z, true);
    }

    public static int mask(BlockState state) {
        return (state.getValue(POS_X) ? MASK_POS_X : 0)
                | (state.getValue(POS_Z) ? MASK_POS_Z : 0)
                | (state.getValue(NEG_X) ? MASK_NEG_X : 0)
                | (state.getValue(NEG_Z) ? MASK_NEG_Z : 0);
    }

    @Override
    protected VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return ARMS[mask(state)];
    }

    @Override
    protected VoxelShape getCollisionShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int mask = mask(state);
        return mask == 0 ? Shapes.block() : ARMS[mask];
    }

    public boolean tryAddRailing(Level level, BlockPos pos, float hitX, float hitZ) {
        var state = level.getBlockState(pos);
        if (!state.is(this)) return false;
        hitX -= .5F;
        hitZ -= .5F;
        BooleanProperty arm =
                Math.abs(hitX) >= Math.abs(hitZ)
                        ? hitX >= 0 ? POS_X : NEG_X
                        : hitZ >= 0 ? POS_Z : NEG_Z;
        if (state.getValue(arm)) return false;
        level.setBlockAndUpdate(pos, state.setValue(arm, true));
        return true;
    }

    public static boolean hasArm(BlockGetter level, BlockPos pos, BooleanProperty arm) {
        var state = level.getBlockState(pos);
        return state.getBlock() instanceof CatwalkRailingBlock && state.getValue(arm);
    }

    private static BooleanProperty arm(Direction face) {
        return switch (face) {
            case EAST -> POS_X;
            case SOUTH -> POS_Z;
            case WEST -> NEG_X;
            case NORTH -> NEG_Z;
            default -> throw new IllegalArgumentException("Vertical railing arm " + face);
        };
    }

    private static BlockState remap(BlockState state, UnaryOperator<Direction> face) {
        var out = state;
        for (var from : Direction.Plane.HORIZONTAL)
            out = out.setValue(arm(face.apply(from)), state.getValue(arm(from)));
        return out;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return remap(state, rotation::rotate);
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return remap(state, mirror::mirror);
    }
}
