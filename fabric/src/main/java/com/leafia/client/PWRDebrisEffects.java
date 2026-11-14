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

package com.leafia.client;

import com.hbm.particle.RBMKFlameParticle;
import com.leafia.entity.effect.PWRDebrisEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class PWRDebrisEffects {
    private PWRDebrisEffects() {}

    public static void register() {
        PWRDebrisEntity.CLIENT_EFFECTS =
                (debris, flammability, burning, justExtinguished, random) -> {
                    var level = (ClientLevel) debris.level();
                    double x = debris.getX(), y = debris.getY(), z = debris.getZ();
                    if (justExtinguished)
                        for (int i = random.nextInt(3); i < 5; i++) {
                            level.addParticle(ParticleTypes.CLOUD, x, y, z, 0, 0, 0);
                            level.addParticle(ParticleTypes.BUBBLE, x, y, z, 0, 0, 0);
                        }
                    if (burning && random.nextInt(50) == 0) {
                        if (flammability >= 1000000) {
                            if (random.nextInt(5) == 0)
                                Minecraft.getInstance()
                                        .particleEngine
                                        .add(
                                                new RBMKFlameParticle(
                                                        level, x, y + 1.75, z + .5, 300));
                        } else {
                            for (int i = random.nextInt(2); i < 3; i++)
                                level.addParticle(ParticleTypes.FLAME, x, y, z, 0, 0, 0);
                            for (int i = random.nextInt(2); i < 2; i++)
                                level.addParticle(ParticleTypes.LAVA, x, y, z, 0, 0, 0);
                        }
                        var position = debris.blockPosition();
                        level.playLocalSound(
                                position.getX() + .5F,
                                position.getY() + .5,
                                position.getZ() + .5,
                                SoundEvents.FIRE_AMBIENT,
                                SoundSource.BLOCKS,
                                1F + random.nextFloat(),
                                random.nextFloat() * .7F + .3F,
                                false);
                    }
                };
    }
}
