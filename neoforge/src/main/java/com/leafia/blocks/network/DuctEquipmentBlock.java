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
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class DuctEquipmentBlock extends FluidDuctBlock implements TickingEntityBlock {
    public enum Face implements StringRepresentable {
        DOWN(-1),
        SIDE(0),
        UP(1);
        public final int source;

        Face(int source) {
            this.source = source;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Face> FACE = EnumProperty.create("face", Face.class);
    public static final BooleanProperty VERTICAL = BooleanProperty.create("vertical");

    protected DuctEquipmentBlock(Properties properties) {
        super(properties);
        registerDefaultState(
                stateDefinition
                        .any()
                        .setValue(FACING, Direction.NORTH)
                        .setValue(FACE, Face.SIDE)
                        .setValue(VERTICAL, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FACE, VERTICAL);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Player player = context.getPlayer();
        if (player == null) return defaultBlockState();
        BlockPos pos = context.getClickedPos();
        Vec3 from = player.getEyePosition(0),
                look = player.getLookAngle(),
                to = from.add(look.scale(10));
        boolean vertical =
                from.y < pos.getY() + 1 && new AABB(pos.above()).clip(from, to).isPresent()
                        || from.y > pos.getY() && new AABB(pos.below()).clip(from, to).isPresent();
        Face face = look.y > .707 ? Face.DOWN : look.y < -.707 ? Face.UP : Face.SIDE;
        return defaultBlockState()
                .setValue(FACING, player.getDirection())
                .setValue(FACE, face)
                .setValue(VERTICAL, vertical);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    public static Direction.Axis pipeAxis(BlockState state) {
        boolean alongX = state.getValue(FACING).getAxis() == Direction.Axis.Z;
        if (!state.getValue(VERTICAL)) return alongX ? Direction.Axis.X : Direction.Axis.Z;
        if (state.getValue(FACE) == Face.SIDE) return Direction.Axis.Y;
        return alongX ? Direction.Axis.Z : Direction.Axis.X;
    }

    @Override
    protected VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (pipeAxis(state)) {
            case X -> box(0, 5, 5, 16, 11, 11);
            case Y -> box(5, 0, 5, 11, 16, 11);
            case Z -> box(5, 5, 0, 11, 11, 16);
        };
    }
}
