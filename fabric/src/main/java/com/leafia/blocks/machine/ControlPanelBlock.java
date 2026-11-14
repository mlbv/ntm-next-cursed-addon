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

package com.leafia.blocks.machine;

import com.hbm.blocks.SectionGeometryProvider;
import com.hbm.blocks.TickingEntityBlock;
import com.hbm.interfaces.injected.BlockEntityLifecycle;
import com.hbm.items.ModItems;
import com.leafia.blockentity.machine.ControlPanelBlockEntity;
import com.leafia.control.PanelGeometry;
import com.leafia.inventory.container.ControlPanelMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public final class ControlPanelBlock extends Block
        implements TickingEntityBlock, BlockEntityLifecycle, SectionGeometryProvider {
    public ControlPanelBlock(Properties properties) {
        super(properties);
        registerDefaultState(
                stateDefinition
                        .any()
                        .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH)
                        .setValue(BlockStateProperties.ATTACH_FACE, AttachFace.WALL));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ControlPanelBlockEntity(pos, state);
    }

    @Override
    public boolean contextualGeometry() {
        return true;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.HORIZONTAL_FACING, BlockStateProperties.ATTACH_FACE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        AttachFace mount =
                context.getClickedFace() == Direction.UP
                        ? AttachFace.FLOOR
                        : context.getClickedFace() == Direction.DOWN
                                ? AttachFace.CEILING
                                : AttachFace.WALL;
        return defaultBlockState()
                .setValue(BlockStateProperties.ATTACH_FACE, mount)
                .setValue(
                        BlockStateProperties.HORIZONTAL_FACING,
                        context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(
                BlockStateProperties.HORIZONTAL_FACING,
                rotation.rotate(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(
                mirror.getRotation(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
    }

    @Override
    protected VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (level.getBlockEntity(pos) instanceof ControlPanelBlockEntity entity) {
            var panel = entity.panel();
            VoxelShape shape = Shapes.create(PanelGeometry.bounds(panel, state));
            var transform = PanelGeometry.instruments(panel, state);
            for (var control : panel.controls) {
                var bounds = control.getBoundingBox();
                if (bounds != null)
                    shape =
                            Shapes.or(
                                    shape,
                                    Shapes.create(
                                            PanelGeometry.instrumentBounds(bounds, transform)));
            }
            return shape;
        }
        return Shapes.empty();
    }

    @Override
    protected VoxelShape getCollisionShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return level.getBlockEntity(pos) instanceof ControlPanelBlockEntity panel
                ? Shapes.create(PanelGeometry.bounds(panel.panel(), state))
                : Shapes.empty();
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        if (stack.is(ModItems.SHIMMER_SLEDGE.get())) return InteractionResult.PASS;
        if (!stack.is(ModItems.SCREWDRIVER.get()) && !stack.is(ModItems.SCREWDRIVER_DESH.get()))
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!level.isClientSide()
                && level.getBlockEntity(pos) instanceof ControlPanelBlockEntity panel) {
            ItemStack other =
                    player.getItemInHand(
                            hand == InteractionHand.MAIN_HAND
                                    ? InteractionHand.OFF_HAND
                                    : InteractionHand.MAIN_HAND);
            if (other.getItem() instanceof BlockItem item
                    && item.getBlock().defaultBlockState().getRenderShape() == RenderShape.MODEL) {
                panel.setSkin(item.getBlock());
            } else ControlPanelMenu.open(player, panel);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()
                && level.getBlockEntity(pos) instanceof ControlPanelBlockEntity panel)
            panel.press(player);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int ownSignal(BlockState state, BlockGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ControlPanelBlockEntity panel
                ? panel.ownOutput()
                : 0;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
        return level.getBlockEntity(pos) instanceof ControlPanelBlockEntity panel
                ? panel.weakOutput(face)
                : 0;
    }

    @Override
    protected int getDirectSignal(
            BlockState state, BlockGetter level, BlockPos pos, Direction face) {
        return level.getBlockEntity(pos) instanceof ControlPanelBlockEntity panel
                ? panel.strongOutput(face)
                : 0;
    }

    @Override
    protected void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block changed,
            @Nullable Orientation orientation,
            boolean movedByPiston) {
        if (!level.isClientSide()
                && level.getBlockEntity(pos) instanceof ControlPanelBlockEntity panel)
            panel.captureRedstoneInputs();
    }

    @Override
    protected void onPlace(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState previous,
            boolean movedByPiston) {
        if (!level.isClientSide()
                && level.getBlockEntity(pos) instanceof ControlPanelBlockEntity panel)
            panel.publish();
    }

    @Override
    public void hbm$blockEntityLoaded(ServerLevel level, BlockEntity entity) {
        ((ControlPanelBlockEntity) entity).publish();
    }

    @Override
    public void hbm$blockEntityRemoved(ServerLevel level, BlockEntity entity) {
        ((ControlPanelBlockEntity) entity).retire();
    }

    @Override
    protected void affectNeighborsAfterRemoval(
            BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        level.updateNeighborsAt(pos, this);
        for (Direction face : Direction.VALUES) level.updateNeighborsAt(pos.relative(face), this);
    }
}
