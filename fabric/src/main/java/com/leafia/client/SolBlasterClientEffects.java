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

import com.leafia.client.render.DfcCameraEffects;
import com.leafia.packet.SolBlasterEffectPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;

public final class SolBlasterClientEffects {
    private SolBlasterClientEffects() {}

    public static void accept(SolBlasterEffectPayload payload) {
        var client = Minecraft.getInstance();
        if (client.level == null) return;
        if (payload.kind == SolBlasterEffectPayload.CLOSED) {
            DfcCameraEffects.sourceShake(
                    Vec3.atCenterOf(payload.position), true, 12, .15F, .5F, 8, .5F, 50, 50);
            return;
        }
        double x = payload.position.getX() + .5,
                y = payload.position.getY() + 3,
                z = payload.position.getZ() + .5;
        var random = client.level.getRandom();
        float main = 1 - random.nextFloat() * .2F;
        for (int i = 0; i < 5; i++) {
            var particle =
                    (SingleQuadParticle)
                            client.particleEngine.createParticle(
                                    ParticleTypes.POOF, x, y, z, 0, 0, 0);
            float grey = 1 - random.nextFloat() * .5F;
            particle.setColor(.5F * grey, .5F * grey, .5F * grey);
            particle.scale(i + 1);
        }
        var particle =
                (SingleQuadParticle)
                        client.particleEngine.createParticle(
                                ParticleTypes.EXPLOSION, x, y, z, 4, 0, 0);
        particle.setColor(main, .9F * main, .5F * main);
    }
}
