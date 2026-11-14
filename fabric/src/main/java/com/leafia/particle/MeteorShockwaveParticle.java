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

package com.leafia.particle;

import com.leafia.client.particle.MeteorSmokeParticle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.NoRenderParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;

public final class MeteorShockwaveParticle extends NoRenderParticle {
    public MeteorShockwaveParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
    }

    @Override
    public void tick() {
        double radius = Math.min(age * 3D, 200D);
        float fade = (float) Math.pow(1 - radius / 200D, .5D);
        int amount = 8 + (int) (Math.pow(radius, .4D) * 20);
        double step = Math.PI * 2 / amount;
        var random = level.getRandom();
        var engine = Minecraft.getInstance().particleEngine;
        for (int i = 0; i < amount; i++) {
            double px = x + Math.cos(step * i) * radius, pz = z + Math.sin(step * i) * radius;
            int bx = Mth.floor(px), bz = Mth.floor(pz);
            if (!level.getChunkSource().hasChunk(bx >> 4, bz >> 4)) continue;
            int py = level.getHeight(Heightmap.Types.MOTION_BLOCKING, bx, bz);
            engine.add(
                    new MeteorSmokeParticle(
                            level,
                            px + random.nextGaussian() * .2D,
                            py + random.nextGaussian() * .2D,
                            pz + random.nextGaussian() * .2D,
                            5F * (.3F + fade * .7F),
                            12,
                            fade * .8F));
        }
        if (radius >= 200) remove();
        age++;
    }
}
