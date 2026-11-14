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
import com.leafia.blocks.machine.pwr.PWRWreckBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class PWRWreckParticles {
    private PWRWreckParticles() {}

    public static void register() {
        PWRWreckBlock.CLIENT_PARTICLES =
                (level, position, heat, random) -> {
                    Minecraft client = Minecraft.getInstance();
                    client.particleEngine.add(
                            new RBMKFlameParticle(
                                    (ClientLevel) level,
                                    position.getX() + .5,
                                    position.getY() + 1.75 + .75 * (heat - 4) / 3,
                                    position.getZ() + .5,
                                    300));
                    level.playLocalSound(
                            position.getX() + .5F,
                            position.getY() + .5,
                            position.getZ() + .5,
                            SoundEvents.FIRE_AMBIENT,
                            SoundSource.BLOCKS,
                            1F + random.nextFloat(),
                            random.nextFloat() * .7F + .3F,
                            false);
                };
    }
}
