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

package com.leafia.inventory.fluid;

import com.leafia.particle.CursedParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public final class CoriumDisplayEffects {
    private CoriumDisplayEffects() {}

    public static void animate(Level level, BlockPos pos, RandomSource random, boolean bale) {
        if (random.nextInt(5) == 0) {
            if (random.nextInt(20) == 0) sound(level, pos, random, SoundEvents.LAVA_POP);
            int amount = random.nextInt(2) + 1;
            for (int i = 0; i < amount; i++)
                level.addParticle(
                        bale ? CursedParticles.BALEFIRE_LAVA.get() : ParticleTypes.LAVA,
                        pos.getX() + random.nextFloat(),
                        pos.getY() + random.nextFloat(),
                        pos.getZ() + random.nextFloat(),
                        0,
                        0,
                        0);
            smoke(level, pos, random, false);
            smoke(level, pos, random, true);
        }
        if (random.nextInt(100) == 0) sound(level, pos, random, SoundEvents.LAVA_AMBIENT);
    }

    private static void sound(Level level, BlockPos pos, RandomSource random, SoundEvent sound) {
        level.playLocalSound(
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                sound,
                SoundSource.BLOCKS,
                0.2F + random.nextFloat() * 0.2F,
                0.7F + random.nextFloat() * 0.25F,
                false);
    }

    private static void smoke(Level level, BlockPos pos, RandomSource random, boolean large) {
        int amount = random.nextInt(3);
        for (int i = 0; i < amount; i++)
            level.addParticle(
                    large ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SMOKE,
                    pos.getX() + random.nextFloat(),
                    pos.getY() + random.nextFloat(),
                    pos.getZ() + random.nextFloat(),
                    random.nextDouble() / 2 - 0.25,
                    random.nextDouble() / 2 - 0.25,
                    random.nextDouble() / 2 - 0.25);
    }
}
