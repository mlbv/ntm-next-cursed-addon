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

import com.hbm.blocks.ModBlocks;
import com.hbm.util.ChunkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;

public final class OilyCoalBlock extends Block {
    public static final BooleanProperty BURNING = BooleanProperty.create("burning");

    public OilyCoalBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(BURNING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BURNING);
    }

    @Override
    protected void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block changed,
            @Nullable Orientation orientation,
            boolean moved) {
        if (state.getValue(BURNING) || !(level instanceof ServerLevel server)) return;
        for (Direction face : Direction.VALUES) {
            var neighbor = ChunkUtil.blockStateIfLoaded(level, pos.relative(face));
            if (neighbor != null
                    && (neighbor.is(this) && neighbor.getValue(BURNING)
                            || neighbor.is(ModBlocks.BALEFIRE.get())
                            || neighbor.is(Blocks.FIRE)
                            || neighbor.getFluidState().is(Fluids.LAVA)
                            || neighbor.getFluidState().is(Fluids.FLOWING_LAVA)))
                server.scheduleTick(pos, this, server.getRandom().nextInt(20) + 2);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(BURNING))
            level.setBlock(pos, state.setValue(BURNING, true), UPDATE_ALL);
    }

    @Override
    protected void affectNeighborsAfterRemoval(
            BlockState state, ServerLevel level, BlockPos pos, boolean moved) {
        if (state.getValue(BURNING) && level.getBlockState(pos).isAir())
            level.setBlock(pos, Blocks.FIRE.defaultBlockState(), UPDATE_ALL);
        super.affectNeighborsAfterRemoval(state, level, pos, moved);
    }

    @Override
    protected ItemStack getCloneItemStack(
            LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return OilyCoalContent.stack(state.getValue(BURNING));
    }

    @Override
    public void wasExploded(ServerLevel level, BlockPos pos, Explosion explosion) {
        level.setBlock(pos, Blocks.FIRE.defaultBlockState(), UPDATE_ALL);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (state.getValue(BURNING)) entity.igniteForSeconds(3);
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(BURNING)) return;
        for (Direction face : Direction.VALUES) {
            if (face == Direction.DOWN || !level.getBlockState(pos.relative(face)).isAir())
                continue;
            double x = pos.getX() + .5F + face.getStepX() + random.nextDouble() - .5D;
            double y = pos.getY() + .5F + face.getStepY() + random.nextDouble() - .5D;
            double z = pos.getZ() + .5F + face.getStepZ() + random.nextDouble() - .5D;
            if (face.getStepX() != 0)
                x =
                        pos.getX()
                                + .5F
                                + face.getStepX() * .5
                                + random.nextDouble() * .125 * face.getStepX();
            if (face.getStepY() != 0)
                y =
                        pos.getY()
                                + .5F
                                + face.getStepY() * .5
                                + random.nextDouble() * .125 * face.getStepY();
            if (face.getStepZ() != 0)
                z =
                        pos.getZ()
                                + .5F
                                + face.getStepZ() * .5
                                + random.nextDouble() * .125 * face.getStepZ();
            level.addParticle(ParticleTypes.FLAME, x, y, z, 0, 0, 0);
            level.addParticle(ParticleTypes.SMOKE, x, y, z, 0, 0, 0);
            level.addParticle(ParticleTypes.SMOKE, x, y, z, 0, .1, 0);
        }
    }
}
