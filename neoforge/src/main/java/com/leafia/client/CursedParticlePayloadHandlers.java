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

import com.leafia.packet.AlkaliFirePayload;
import com.leafia.particle.FireKParticle;
import com.leafia.particle.FireLavaKParticle;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;

public final class CursedParticlePayloadHandlers {
    private CursedParticlePayloadHandlers() {}

    public static void alkaliFire(AlkaliFirePayload payload) {
        var minecraft = Minecraft.getInstance();
        var level = minecraft.level;
        if (level == null) return;
        var random = level.getRandom();
        double x = payload.x + random.nextDouble() * .5D - .25D;
        double y = payload.y + random.nextDouble() * .5D - .25D;
        double z = payload.z + random.nextDouble() * .5D - .25D;
        if (payload.period == 3) minecraft.particleEngine.add(new FireKParticle(level, x, y, z));
        else level.addParticle(ParticleTypes.FLAME, x, y, z, 0, 0, 0);
        if (payload.period >= 3 && random.nextInt(2) == 0) {
            if (payload.period == 3)
                minecraft.particleEngine.add(new FireLavaKParticle(level, x, y, z));
            else level.addParticle(ParticleTypes.LAVA, x, y, z, 0, 0, 0);
        }
    }
}
