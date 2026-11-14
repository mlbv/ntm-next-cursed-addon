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

import com.hbm.client.ClientEffects;
import com.hbm.sound.ModSounds;
import com.leafia.packet.MeteorImpactPayload;
import com.leafia.particle.MeteorShockwaveParticle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

public final class MeteorImpactClient {
    private MeteorImpactClient() {}

    public static void receive(MeteorImpactPayload payload) {
        var minecraft = Minecraft.getInstance();
        var level = minecraft.level;
        if (level == null || !level.dimension().identifier().equals(payload.dimension)) return;
        if (payload.ring) {
            minecraft.particleEngine.add(
                    new MeteorShockwaveParticle(level, payload.x, payload.y, payload.z));
            return;
        }
        burst(level, payload.x, payload.y, payload.z, 5, 16, .5F);
        burst(level, payload.x, payload.y, payload.z, 12, 8, 1F);
        burst(level, payload.x, payload.y, payload.z, 16, 4, 1.2F);
    }

    private static void burst(
            ClientLevel level,
            double x,
            double y,
            double z,
            int debrisCount,
            int debrisSize,
            float debrisVelocity) {
        var rand = level.getRandom();
        var minecraft = Minecraft.getInstance();
        float distance = (float) minecraft.player.getEyePosition().distanceTo(new Vec3(x, y, z));
        if (distance <= 0)
            minecraft
                    .getSoundManager()
                    .playDelayed(
                            new SimpleSoundInstance(
                                    ModSounds.WEAPON_EXPLOSION_LARGE_NEAR.get(),
                                    SoundSource.BLOCKS,
                                    1000F,
                                    .9F + rand.nextFloat() * .2F,
                                    rand,
                                    x,
                                    y,
                                    z),
                            (int) (distance / (17.15D * .5D)));
        for (int i = 0; i < 10; i++)
            ClientEffects.spawnRocketFlame(
                    level,
                    x,
                    y,
                    z,
                    2F,
                    rand.nextGaussian() * .5D * .5F,
                    rand.nextDouble() * 3D * .5F,
                    rand.nextGaussian() * .5D * .5F,
                    70 + rand.nextInt(20));
        ClientEffects.spawnDebris(
                level, x, y, z, debrisCount, debrisSize, 50, debrisVelocity, 3F, -2F);
    }
}
