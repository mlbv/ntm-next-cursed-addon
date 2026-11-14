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

package com.leafia.blocks.fluid;

import com.leafia.inventory.fluid.CoriumDisplayEffects;
import com.leafia.inventory.fluid.CoriumReactions;
import com.leafia.inventory.fluid.CursedImmersionFluid;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class CursedBalecoriumBlock extends CursedFiniteBlock implements CursedImmersionFluid {
    private static final Vec3 FOG = new Vec3(0x34 / 255F, 0x34 / 255F, 0x35 / 255F);
    private final CursedFiniteFluid fluid;
    private final RandomSource displacementRandom = RandomSource.create();
    private final RandomSource reactionRandom = RandomSource.create();

    public CursedBalecoriumBlock(CursedFiniteFluid fluid, Properties properties) {
        super(properties);
        this.fluid = fluid;
    }

    @Override
    public CursedFiniteFluid fluid() {
        return fluid;
    }

    @Override
    public Vec3 immersionFogColor() {
        return FOG;
    }

    @Override
    public float immersionFogDensity() {
        return 2F;
    }

    @Override
    protected boolean canDisplace(Level level, BlockPos pos) {
        if (displacementRandom.nextInt(3) == 0) return false;
        BlockState state = level.getBlockState(pos);
        if (isLiquid(state)) return true;
        float scaled = (float) Math.pow(state.getBlock().getExplosionResistance(), 0.35);
        return scaled < 1F || displacementRandom.nextInt(Math.max(1, (int) scaled)) == 0;
    }

    @Override
    protected boolean displaceIfPossible(Level level, BlockPos pos) {
        return !isLiquid(level.getBlockState(pos)) && canDisplace(level, pos);
    }

    @Override
    protected void entityInside(
            BlockState state,
            Level level,
            BlockPos pos,
            Entity entity,
            InsideBlockEffectApplier effects,
            boolean precise) {
        CoriumReactions.collide(state, level, entity);
    }

    @Override
    protected void onPlace(
            BlockState state, Level level, BlockPos pos, BlockState previous, boolean moved) {
        super.onPlace(state, level, pos, previous, moved);
        CoriumReactions.contact(level, pos, this);
    }

    @Override
    protected void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block neighbor,
            @Nullable Orientation orientation,
            boolean moved) {
        super.neighborChanged(state, level, pos, neighbor, orientation, moved);
        CoriumReactions.contact(level, pos, this);
    }

    @Override
    protected void updateTick(
            BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.updateTick(state, level, pos, random);
        CoriumReactions.afterFlow(level, pos, this, true, random, reactionRandom);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        CoriumDisplayEffects.animate(level, pos, random, true);
    }
}
