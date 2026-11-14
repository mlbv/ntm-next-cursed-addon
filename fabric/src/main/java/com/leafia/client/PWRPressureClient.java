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

import com.leafia.packet.PWRPressurePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;

public final class PWRPressureClient {
    private PWRPressureClient() {}

    public static void particles(PWRPressurePayload payload) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        var center = payload.center;
        if (payload.burst)
            level.addParticle(
                    payload.strength >= 2
                            ? ParticleTypes.EXPLOSION_EMITTER
                            : ParticleTypes.EXPLOSION,
                    true,
                    false,
                    center.x,
                    center.y,
                    center.z,
                    1,
                    0,
                    0);
        for (var sample : payload.samples) {
            var point = sample.position();
            var velocity = sample.velocity();
            if ((sample.mask() & 1) != 0)
                level.addParticle(
                        ParticleTypes.POOF,
                        true,
                        false,
                        (point.x + center.x) / 2,
                        (point.y + center.y) / 2,
                        (point.z + center.z) / 2,
                        velocity.x,
                        velocity.y,
                        velocity.z);
            if ((sample.mask() & 2) != 0)
                level.addParticle(
                        ParticleTypes.SMOKE,
                        false,
                        false,
                        point.x,
                        point.y,
                        point.z,
                        velocity.x,
                        velocity.y,
                        velocity.z);
        }
    }
}
