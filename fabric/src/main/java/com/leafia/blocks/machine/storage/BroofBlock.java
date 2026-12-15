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

package com.leafia.blocks.machine.storage;

import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.capability.CapabilityBlock;
import com.hbm.capability.MachineCaps;
import com.hbm.platform.Platform;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.storage.BroofBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public final class BroofBlock extends MultiblockCoreBlock implements EntityBlock, CapabilityBlock {
    public static final BooleanProperty CELL = BooleanProperty.create("cell");

    public BroofBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(CELL, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CELL);
    }

    @Override
    public boolean usesSharedCells() {
        return false;
    }

    @Override
    public boolean isCellState(BlockState state) {
        return state.getValue(CELL);
    }

    @Override
    protected BlockState cellStateFor(int x, int y, int z, Direction facing, int shape) {
        return defaultBlockState().setValue(CELL, true).setValue(FACING, facing);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return isCellState(state) ? null : new BroofBlockEntity(position, state);
    }

    @Override
    public MachineCaps caps() {
        return MachineCaps.of(CursedBlockEntities.BROOF).items();
    }

    @Override
    protected VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos position, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    protected VoxelShape getCollisionShape(
            BlockState state, BlockGetter level, BlockPos position, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos position, Player player, BlockHitResult hit) {
        var core = isCellState(state) ? MultiblockSurface.coreOfAny(level, position) : position;
        if (core == null) return InteractionResult.PASS;
        var coreState = ChunkUtil.blockStateIfLoaded(level, core);
        return coreState == null
                ? InteractionResult.PASS
                : useAtCore(coreState, level, core, player, hit);
    }

    @Override
    protected void removedAt(
            BlockState state, ServerLevel level, BlockPos position, boolean piston) {
        if (isCellState(state)) foldedCellRemoved(level, position, state, piston);
        else super.removedAt(state, level, position, piston);
    }

    @Override
    public BlockState playerWillDestroy(
            Level level, BlockPos position, BlockState state, Player player) {
        if (isCellState(state)
                && level instanceof ServerLevel server
                && !player.preventsBlockDrops()
                && Platform.canHarvestBlock(level, position, state, player)) {
            var core = MultiblockSurface.coreOfAny(level, position);
            if (core != null
                    && ChunkUtil.blockEntityIfLoaded(level, core) instanceof BroofBlockEntity broof)
                Block.dropResources(
                        broof.getBlockState(),
                        server,
                        position,
                        broof,
                        player,
                        player.getMainHandItem());
        }
        return super.playerWillDestroy(level, position, state, player);
    }

    @Override
    protected void onExplosionHit(
            BlockState state,
            ServerLevel level,
            BlockPos position,
            Explosion explosion,
            BiConsumer<ItemStack, BlockPos> onHit) {
        if (isCellState(state)) {
            var core = MultiblockSurface.coreOfAny(level, position);
            if (core != null
                    && ChunkUtil.blockEntityIfLoaded(level, core) instanceof BroofBlockEntity broof)
                super.onExplosionHit(broof.getBlockState(), level, core, explosion, onHit);
        } else super.onExplosionHit(state, level, position, explosion, onHit);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder parameters) {
        return isCellState(state) ? List.of() : super.getDrops(state, parameters);
    }

    @Override
    public @Nullable BlockPos rigidStructureCore(Level level, BlockPos member) {
        return MultiblockSurface.coreOfAny(level, member);
    }
}
