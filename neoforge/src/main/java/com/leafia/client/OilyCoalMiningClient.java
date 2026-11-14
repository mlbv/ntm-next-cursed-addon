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

import com.leafia.client.particle.FabricationSpark;
import com.leafia.packet.MiningParticlesPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;

public final class OilyCoalMiningClient {
    private OilyCoalMiningClient() {}

    public static void receive(MiningParticlesPayload payload) {
        var client = Minecraft.getInstance();
        var level = client.level;
        if (level == null || !level.dimension().identifier().equals(payload.dimension)) return;
        for (int i = 0; i < payload.sparks; i++)
            client.particleEngine.add(
                    new FabricationSpark(
                            level,
                            payload.origin,
                            payload.normal,
                            .15 + (.35 - .15) * level.getRandom().nextDouble()));
        for (var point : payload.smoke)
            level.addParticle(ParticleTypes.SMOKE, point.x, point.y, point.z, 0, 0, 0);
        if (payload.lava)
            level.addParticle(
                    ParticleTypes.LAVA,
                    payload.origin.x,
                    payload.origin.y,
                    payload.origin.z,
                    0,
                    0,
                    0);
    }
}
