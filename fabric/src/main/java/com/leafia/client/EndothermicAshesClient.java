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

import com.hbm.client.VanishedEntities;
import com.hbm.particle.AshesParticleGroup;
import com.leafia.packet.EndothermicAshes;
import com.leafia.particle.EndothermicAshesParticle;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.core.particles.ParticleTypes;

public final class EndothermicAshesClient {
    private EndothermicAshesClient() {}

    public static void forEachGroup(
            BiConsumer<ParticleRenderType, Function<ParticleEngine, ParticleGroup<?>>> registrar) {
        registrar.accept(
                EndothermicAshesParticle.GROUP,
                engine -> new AshesParticleGroup(engine, EndothermicAshesParticle.TEXTURE));
    }

    public static void accept(EndothermicAshes payload) {
        var client = Minecraft.getInstance();
        var level = client.level;
        if (level == null) return;
        var entity = level.getEntity(payload.entityId);
        if (entity == null) return;
        VanishedEntities.vanish(payload.entityId);
        var random = level.getRandom();
        float spread = entity.getBbWidth() + payload.scale * 2;
        for (int i = 0; i < payload.count; i++) {
            double x = entity.getX() + spread * (random.nextDouble() - .5),
                    y = entity.getY() + entity.getBbHeight() * random.nextDouble(),
                    z = entity.getZ() + spread * (random.nextDouble() - .5);
            client.particleEngine.add(new EndothermicAshesParticle(level, x, y, z, payload.scale));
            level.addParticle(ParticleTypes.FLAME, x, y, z, 0, 0, 0);
        }
    }
}
