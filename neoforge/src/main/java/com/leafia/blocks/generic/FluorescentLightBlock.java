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

import com.hbm.blocks.TickingEntityBlock;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.capability.CapabilityBlock;
import com.hbm.capability.MachineCaps;
import com.hbm.platform.Platform;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.FluorescentLightBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.CursedBlocks;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public final class FluorescentLightBlock extends MultiblockCoreBlock
        implements TickingEntityBlock, CapabilityBlock {
    public static final BooleanProperty CELL = BooleanProperty.create("cell");
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape SHAPE = Shapes.box(0, .75, 0, 1, 1, 1);

    public FluorescentLightBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(CELL, false).setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CELL, LIT);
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
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isCellState(state) ? null : new FluorescentLightBlockEntity(pos, state);
    }

    @Override
    public MachineCaps caps() {
        return MachineCaps.of(CursedBlockEntities.LIGHT_UNLIT)
                .powerIn()
                .fe()
                .faces(FluorescentLightBlockEntity.class, (be, side) -> side == Direction.UP);
    }

    @Override
    protected VoxelShape coreShape(Direction facing, boolean open, boolean collision) {
        return SHAPE;
    }

    @Override
    protected ItemStack getCloneItemStack(
            LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(CursedBlocks.LIGHT_UNLIT.get());
    }

    @Override
    protected void removedAt(BlockState state, ServerLevel level, BlockPos pos, boolean piston) {
        if (isCellState(state)) foldedCellRemoved(level, pos, state, piston);
        else {
            super.removedAt(state, level, pos, piston);
            Direction sideways = state.getValue(FACING).getClockWise();
            for (int offset = -1; offset <= 1; offset++)
                LightEmitterBlock.updateColumn(level, pos.relative(sideways, offset), false);
        }
    }

    @Override
    public BlockState playerWillDestroy(
            Level level, BlockPos pos, BlockState state, Player player) {
        if (isCellState(state)
                && level instanceof ServerLevel server
                && !player.preventsBlockDrops()
                && Platform.canHarvestBlock(level, pos, state, player)) {
            BlockPos core = MultiblockSurface.coreOfAny(level, pos);
            if (core != null
                    && ChunkUtil.blockEntityIfLoaded(level, core)
                            instanceof FluorescentLightBlockEntity lamp)
                Block.dropResources(
                        lamp.getBlockState(), server, pos, lamp, player, player.getMainHandItem());
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void onExplosionHit(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            Explosion explosion,
            BiConsumer<ItemStack, BlockPos> onHit) {
        if (isCellState(state)) {
            BlockPos core = MultiblockSurface.coreOfAny(level, pos);
            if (core != null
                    && ChunkUtil.blockEntityIfLoaded(level, core)
                            instanceof FluorescentLightBlockEntity lamp)
                super.onExplosionHit(lamp.getBlockState(), level, core, explosion, onHit);
        } else super.onExplosionHit(state, level, pos, explosion, onHit);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder parameters) {
        return isCellState(state) ? List.of() : super.getDrops(state, parameters);
    }

    @Override
    protected void onPlace(
            BlockState state, Level level, BlockPos pos, BlockState oldState, boolean piston) {
        super.onPlace(state, level, pos, oldState, piston);
        if (!isCellState(state)
                && level instanceof ServerLevel
                && ChunkUtil.blockEntityIfLoaded(level, pos)
                        instanceof FluorescentLightBlockEntity lamp) lamp.attachColumns();
    }

    @Override
    public void hbm$blockEntityLoaded(ServerLevel level, BlockEntity entity) {
        super.hbm$blockEntityLoaded(level, entity);
        ((FluorescentLightBlockEntity) entity).attachColumns();
    }

    @Override
    public void hbm$blockEntityRemoved(ServerLevel level, BlockEntity entity) {
        ((FluorescentLightBlockEntity) entity).detachColumns();
        super.hbm$blockEntityRemoved(level, entity);
    }

    @Override
    public @Nullable BlockPos rigidStructureCore(Level level, BlockPos member) {
        return MultiblockSurface.coreOfAny(level, member);
    }
}
