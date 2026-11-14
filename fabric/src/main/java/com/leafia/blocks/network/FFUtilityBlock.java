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

import com.hbm.api.fluidmk2.FluidPipeTintData;
import com.hbm.blocks.CapabilityDependentShape;
import com.hbm.blocks.TickingEntityBlock;
import com.hbm.interfaces.LookOverlay;
import com.hbm.interfaces.LookOverlayProvider;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.items.ModDataComponents;
import com.hbm.items.machine.FluidIdentifierData;
import com.hbm.items.machine.FluidIdentifierItem;
import com.leafia.blockentity.network.FFUtilityBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public abstract class FFUtilityBlock extends Block
        implements TickingEntityBlock, LookOverlayProvider, CapabilityDependentShape.Endpoint {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
    private static final VoxelShape X = Shapes.box(0, 5 / 16D, 5 / 16D, 1, 11 / 16D, 11 / 16D),
            Y = Shapes.box(5 / 16D, 0, 5 / 16D, 11 / 16D, 1, 11 / 16D),
            Z = Shapes.box(5 / 16D, 5 / 16D, 0, 11 / 16D, 11 / 16D, 1);

    protected FFUtilityBlock(Properties properties) {
        super(CapabilityDependentShape.deferShapeToFullChunk(properties));
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.DOWN));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var player = context.getPlayer();
        boolean reverse =
                (player != null && player.isShiftKeyDown())
                        ^ (context.getHand() == InteractionHand.OFF_HAND);
        return defaultBlockState()
                .setValue(
                        FACING,
                        reverse
                                ? context.getClickedFace()
                                : context.getClickedFace().getOpposite());
    }

    @Override
    protected VoxelShape getShape(
            BlockState state, BlockGetter view, BlockPos position, CollisionContext context) {
        return switch (state.getValue(FACING).getAxis()) {
            case X -> X;
            case Y -> Y;
            case Z -> Z;
        };
    }

    public static boolean nativeAxis(BlockState state, @Nullable Direction side) {
        return side == null || side.getAxis() == state.getValue(FACING).getAxis();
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
        if (!(stack.getItem() instanceof FluidIdentifierItem)) return InteractionResult.PASS;
        if (!level.isClientSide())
            ((FFUtilityBlockEntity) level.getBlockEntity(position))
                    .fluidType(
                            stack.getOrDefault(
                                            ModDataComponents.FLUID_IDENTIFIER.get(),
                                            FluidIdentifierData.EMPTY)
                                    .primary());
        return InteractionResult.SUCCESS;
    }

    @Override
    public void buildLookOverlay(Level level, BlockPos position, LookOverlay info) {
        var entity = (FFUtilityBlockEntity) level.getBlockEntity(position);
        var fluid = entity.fluidType();
        info.title(getName(), 0x00FF00, 0x004000);
        info.row(
                NTMFluidProperties.getDisplayName(fluid),
                FluidPipeTintData.colorFor(fluid) & 0xFFFFFF);
        entity.addLookInfo(info);
    }

    public static Component amount(int amount) {
        return Component.translatable("gui.leafia.ff.amount", amount);
    }

    @java.lang.Override
    protected net.minecraft.world.level.block.state.BlockState rotate(
            net.minecraft.world.level.block.state.BlockState state,
            net.minecraft.world.level.block.Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @java.lang.Override
    protected net.minecraft.world.level.block.state.BlockState mirror(
            net.minecraft.world.level.block.state.BlockState state,
            net.minecraft.world.level.block.Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }
}
