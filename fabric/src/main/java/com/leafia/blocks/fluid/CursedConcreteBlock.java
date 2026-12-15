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

import com.hbm.blocks.ModBlocks;
import com.leafia.inventory.fluid.CursedImmersionFluid;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class CursedConcreteBlock extends CursedFiniteBlock implements CursedImmersionFluid {
    private static final Vec3 FOG = new Vec3(0x79 / 255F, 0x79 / 255F, 0x79 / 255F);
    private final CursedFiniteFluid fluid;

    public CursedConcreteBlock(CursedFiniteFluid fluid, Properties properties) {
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
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) return true;
        Block block = state.getBlock();
        if (block == this
                || state.is(BlockTags.BLOCKS_MOTION)
                || block instanceof DoorBlock
                || block instanceof IronBarsBlock
                || state.is(BlockTags.TRAPDOORS)
                || state.is(BlockTags.FENCES)
                || state.is(BlockTags.FENCE_GATES)
                || state.is(BlockTags.PRESSURE_PLATES)
                || state.is(BlockTags.WALLS)
                || state.is(BlockTags.BANNERS)
                || state.is(BlockTags.ALL_SIGNS)
                || state.is(Blocks.LADDER)
                || state.is(Blocks.NETHER_PORTAL)
                || state.is(Blocks.END_PORTAL)
                || state.is(Blocks.STRUCTURE_VOID)
                || state.is(Blocks.BARRIER)
                || state.is(Blocks.CAKE)
                || state.is(Blocks.SUGAR_CANE)) return false;
        int otherDensity = getDensityAt(level, pos);
        return otherDensity == Integer.MAX_VALUE || density() > otherDensity;
    }

    @Override
    protected boolean displaceIfPossible(Level level, BlockPos pos) {
        if (!canDisplace(level, pos)) return false;
        BlockState state = level.getBlockState(pos);
        if (!state.isAir() && !isLiquid(state) && !state.is(Blocks.SNOW))
            Block.dropResources(
                    state,
                    (ServerLevel) level,
                    pos,
                    state.hasBlockEntity() ? level.getBlockEntity(pos) : null);
        return true;
    }

    @Override
    protected void entityInside(
            BlockState state,
            Level level,
            BlockPos pos,
            Entity entity,
            InsideBlockEffectApplier effects,
            boolean isPrecise) {
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator()))
            return;
        entity.makeStuckInBlock(state, new Vec3(0.25, 0.05F, 0.25));
        if (!level.isClientSide()
                && BlockPos.containing(entity.getX(), entity.getEyeY(), entity.getZ()).equals(pos))
            entity.hurt(level.damageSources().inWall(), 1F);
    }

    @Override
    protected void updateTick(
            BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.updateTick(state, level, pos, random);
        if (level.getBlockState(pos).is(this) && random.nextInt(10) == 0)
            level.setBlock(pos, ModBlocks.CONCRETE_SMOOTH.get().defaultBlockState(), UPDATE_ALL);
    }
}
