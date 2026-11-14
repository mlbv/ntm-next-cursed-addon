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

import com.hbm.client.particle.RBMKMushParticle;
import com.hbm.particle.HbmParticles;
import com.leafia.client.render.DfcCameraEffects;
import com.leafia.packet.PinkDoorEffectsPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public final class PinkDoorEffects {
    private PinkDoorEffects() {}

    public static void receive(PinkDoorEffectsPayload payload) {
        var pos = payload.position;
        if (payload.mush) {
            var particle =
                    Minecraft.getInstance()
                            .particleEngine
                            .createParticle(
                                    HbmParticles.RBMK_MUSH.get(),
                                    pos.getX() + .5,
                                    pos.getY() - 1,
                                    pos.getZ() + .5,
                                    0,
                                    12,
                                    0);
            particle.setLifetime(80);
            ((RBMKMushParticle) particle).setColor(1, 0, 1);
        } else
            DfcCameraEffects.sourceShake(
                    Vec3.atCenterOf(pos), true, 300, 8, 2, 12, 2.5F, 64, 16, 4);
    }
}
