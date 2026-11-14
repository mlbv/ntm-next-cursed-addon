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

import com.hbm.util.ContaminationUtil.ContaminationType;
import com.hbm.util.ContaminationUtil.HazardType;
import com.hbm.util.ContaminationUtil;
import com.leafia.hazard.CursedDigamma;
import com.leafia.inventory.fluid.CursedImmersionFluid;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class CursedOsmiridiumBlock extends CursedFiniteBlock implements CursedImmersionFluid {
    private static final Vec3 FOG = new Vec3(0x34 / 255F, 0x34 / 255F, 0x35 / 255F);
    private final CursedFiniteFluid fluid;
    private final RandomSource displacementRandom = RandomSource.create();

    public CursedOsmiridiumBlock(CursedFiniteFluid fluid, Properties properties) {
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
        if (isLiquid(state)) return true;
        float scaled = (float) (Math.sqrt(state.getBlock().getExplosionResistance()) * 1.2);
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
            boolean isPrecise) {
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator()))
            return;
        entity.makeStuckInBlock(state, new Vec3(0.25, 0.05F, 0.25));
        if (level.isClientSide()) return;
        entity.igniteForSeconds(3F);
        entity.hurt(level.damageSources().inFire(), 4F);
        if (entity instanceof LivingEntity living)
            ContaminationUtil.contaminate(
                    living, HazardType.DIGAMMA, ContaminationType.CREATIVE, 1F / 200);
    }

    @Override
    protected void updateTick(
            BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.updateTick(state, level, pos, random);
        CursedDigamma.radiate(
                level, pos.getX() + 0.5F, pos.getY() + 0.5F, pos.getZ() + 0.5F, 60, 85F);
        if (level.getBlockState(pos).is(this) && random.nextInt(10) == 0)
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), UPDATE_ALL);
    }
}
