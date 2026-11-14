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

import com.leafia.blockentity.LetterSignBlockEntity;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public final class LetterSignBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<LetterSignBlock> CODEC =
            RecordCodecBuilder.mapCodec(
                    instance ->
                            instance.group(
                                            Codec.STRING
                                                    .fieldOf("letter")
                                                    .forGetter(LetterSignBlock::letter),
                                            propertiesCodec())
                                    .apply(instance, LetterSignBlock::new));
    private static final VoxelShape NORTH = Block.box(0, 0, 14, 16, 16, 16),
            SOUTH = Block.box(0, 0, 0, 16, 16, 2),
            WEST = Block.box(14, 0, 0, 16, 16, 16),
            EAST = Block.box(0, 0, 0, 2, 16, 16);
    private final String letter;

    public LetterSignBlock(String letter, Properties properties) {
        super(properties);
        if (letter.length() != 1
                || "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ".indexOf(letter.charAt(0)) < 0)
            throw new IllegalArgumentException("Unsupported large-sign letter " + letter);
        this.letter = letter;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public String letter() {
        return letter;
    }

    @Override
    public MapCodec<LetterSignBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new LetterSignBlockEntity(position, state);
    }

    @Override
    protected VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos position, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case NORTH -> NORTH;
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            case EAST -> EAST;
            default -> throw new IllegalStateException("Large sign has vertical facing");
        };
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos position) {
        return level.getBlockState(position.relative(state.getValue(FACING).getOpposite()))
                .isSolid();
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        var position = context.getClickedPos();
        var level = context.getLevel();
        for (var side : Direction.Plane.HORIZONTAL)
            if (level.getBlockState(position.relative(side)).is(Blocks.CACTUS)) return null;
        var state =
                defaultBlockState()
                        .setValue(FACING, context.getHorizontalDirection().getOpposite());
        return state.canSurvive(level, position) ? state : null;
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
        return direction.getOpposite() == state.getValue(FACING)
                        && !state.canSurvive(level, position)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(
                        state, level, ticks, position, direction, neighbor, neighborState, random);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos position,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        var dye = stack.get(DataComponents.DYE);
        if (dye == null) return InteractionResult.PASS;
        if (!level.isClientSide())
            ((LetterSignBlockEntity) level.getBlockEntity(position)).color(dye);
        return InteractionResult.SUCCESS;
    }
}
