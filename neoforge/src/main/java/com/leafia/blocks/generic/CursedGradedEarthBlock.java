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
import com.hbm.data.RadiationData;
import com.hbm.data.WorldData;
import com.hbm.potion.HbmPotion;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlocks;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class CursedGradedEarthBlock extends CursedWasteBlock {
    private final boolean mycelium;

    public CursedGradedEarthBlock(Properties properties, boolean mycelium) {
        super(properties);
        this.mycelium = mycelium;
    }

    @Override
    protected void randomTick(
            BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (mycelium && WorldData.ENABLE_MYCELIUM.get()) {
            var valid = new ArrayList<BlockPos>();
            for (int x = -1; x <= 1; x++)
                for (int y = -1; y <= 1; y++)
                    for (int z = -1; z <= 1; z++) {
                        var target = pos.offset(x, y, z);
                        var at = ChunkUtil.blockStateIfLoaded(level, target);
                        var above = ChunkUtil.blockStateIfLoaded(level, target.above());
                        if (at == null || above == null || above.isSolidRender()) continue;
                        if (at.is(Blocks.DIRT)
                                || at.is(Blocks.COARSE_DIRT)
                                || at.is(Blocks.PODZOL)
                                || at.is(Blocks.GRASS_BLOCK)
                                || at.is(Blocks.MYCELIUM)
                                || at.is(ModBlocks.WASTE_EARTH.get())
                                || at.is(CursedBlocks.WASTE_EARTH.get())) valid.add(target);
                    }
            if (!valid.isEmpty())
                level.setBlock(
                        valid.get(random.nextInt(valid.size())), defaultBlockState(), UPDATE_ALL);
        }
        if (RadiationData.CLEANUP_DEAD_DIRT.get())
            level.setBlock(pos, Blocks.DIRT.defaultBlockState(), UPDATE_ALL);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (mycelium && !level.isClientSide() && entity instanceof LivingEntity living)
            living.addEffect(new MobEffectInstance(HbmPotion.radiation(), 600, 29));
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (mycelium)
            level.addParticle(
                    ParticleTypes.MYCELIUM,
                    pos.getX() + random.nextFloat(),
                    pos.getY() + 1.1F,
                    pos.getZ() + random.nextFloat(),
                    0,
                    0,
                    0);
    }
}
