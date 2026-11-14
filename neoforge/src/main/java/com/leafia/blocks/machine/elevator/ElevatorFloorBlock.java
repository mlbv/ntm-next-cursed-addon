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

package com.leafia.blocks.machine.elevator;

import com.hbm.blocks.TickingEntityBlock;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.blocks.multiblock.MultiblockGeometryCellBlock;
import com.hbm.interfaces.ToolType;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.elevator.ElevatorFloorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class ElevatorFloorBlock extends MultiblockCoreBlock implements TickingEntityBlock {
    public static final BooleanProperty OPEN = MultiblockGeometryCellBlock.OPEN;
    private final boolean skylift;

    public ElevatorFloorBlock(boolean skylift, Properties properties) {
        super(properties);
        this.skylift = skylift;
        registerDefaultState(defaultBlockState().setValue(OPEN, false));
    }

    public boolean skylift() {
        return skylift;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OPEN);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new ElevatorFloorBlockEntity(position, state);
    }

    @Override
    public boolean cellsOpen() {
        return true;
    }

    @Override
    public boolean contextualGeometry() {
        return true;
    }

    @Override
    protected VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos position, CollisionContext context) {
        return coreShape(state.getValue(FACING), state.getValue(OPEN), false);
    }

    @Override
    protected VoxelShape getCollisionShape(
            BlockState state, BlockGetter level, BlockPos position, CollisionContext context) {
        return coreShape(state.getValue(FACING), state.getValue(OPEN), true);
    }

    @Override
    protected InteractionResult useItemOnAtCore(
            ItemStack held,
            BlockState state,
            Level level,
            BlockPos core,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        var tool = ToolType.getType(held);
        if (tool == ToolType.SCREWDRIVER) {
            if (!level.isClientSide())
                openCoreMenu(player, core, (ElevatorFloorBlockEntity) level.getBlockEntity(core));
            return InteractionResult.SUCCESS;
        }
        if (tool != null) return InteractionResult.PASS;
        if (held.getItem() instanceof BlockItem block) {
            var floor = (ElevatorFloorBlockEntity) level.getBlockEntity(core);
            if (floor.paint() != null) return InteractionResult.PASS;
            if (!level.isClientSide())
                floor.paint(
                        held.getOrDefault(
                                        DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY)
                                .apply(block.getBlock().defaultBlockState()));
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useAtCore(
            BlockState state, Level level, BlockPos core, Player player, BlockHitResult hit) {
        Vec3 relative =
                hit.getLocation()
                        .subtract(core.getX() + .5, core.getY(), core.getZ() + .5)
                        .yRot((float) Math.toRadians(state.getValue(FACING).toYRot()));
        if (relative.x < .125 || relative.x > .71875 || relative.y < .5 || relative.y > 1.09375)
            return InteractionResult.PASS;
        if (!level.isClientSide()) ((ElevatorFloorBlockEntity) level.getBlockEntity(core)).call();
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean wantsNeighborUpdates() {
        return true;
    }

    @Override
    public void cellNeighborChanged(ServerLevel level, BlockPos core, BlockPos cell) {
        if (level.hasNeighborSignal(cell)
                && ChunkUtil.blockEntityIfLoaded(level, core)
                        instanceof ElevatorFloorBlockEntity floor) floor.call();
    }
}
