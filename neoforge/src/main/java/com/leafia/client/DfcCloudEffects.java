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

import com.leafia.client.particle.DfcAntiParticle;
import com.leafia.client.particle.DfcQuadParticle;
import com.leafia.entity.effect.FolkvangrCloud;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class DfcCloudEffects {
    private DfcCloudEffects() {}

    public static void tick(FolkvangrCloud cloud) {
        var entity = (Entity) cloud;
        var level = (ClientLevel) entity.level();
        int ticks = cloud.dfc$effectsTicks();
        if (ticks == 0) for (double radius : new double[] {5, 4, 7, 6}) spawn(cloud, radius);
        if (level.getRandom().nextInt(16) == 0 && cloud.dfc$scale() > 0)
            spawn(cloud, cloud.dfc$scale() * .75);
        if (cloud.dfc$antischrab() && ticks < 5) {
            int angle = level.getRandom().nextInt(360);
            for (int i = 0; i < 360; i += 5)
                Minecraft.getInstance()
                        .particleEngine
                        .add(DfcAntiParticle.spiral(level, entity.position(), i + angle));
        }
        if (cloud.dfc$antischrab() && entity.tickCount == 5) {
            int angle = level.getRandom().nextInt(360);
            for (int i = angle; i < 360 + angle; i += 10)
                for (float speed = 1; speed <= 6; speed += .5F)
                    Minecraft.getInstance()
                            .particleEngine
                            .add(
                                    DfcAntiParticle.radial(
                                            level,
                                            entity.position(),
                                            (float) Math.cos(i / 180D * Math.PI) * speed * 1.414F,
                                            (float) Math.sin(i / 180D * Math.PI) * speed * 1.414F));
        }
        cloud.dfc$effectsTicks(ticks + 1);
    }

    private static void spawn(FolkvangrCloud cloud, double radius) {
        var entity = (Entity) cloud;
        var random = entity.level().getRandom();
        float yaw = random.nextFloat() * 360;
        Vec3 direction = Vec3.directionFromRotation(random.nextFloat() * 120 - 60, yaw),
                right = Vec3.directionFromRotation(0, yaw + 90);
        double length = radius * .8, theta = 1 / (2 * radius * Math.PI);
        for (double offset = 0; offset < length / theta; offset += 1 / theta) {
            Vec3 position =
                    direction
                            .scale(Math.cos(theta * offset))
                            .add(right.scale(Math.sin(theta * offset)));
            for (int i = -1; i <= (offset == 0 ? 1 : -1); i++)
                Minecraft.getInstance()
                        .particleEngine
                        .add(DfcQuadParticle.cloud((ClientLevel) entity.level(), cloud, position));
        }
    }
}
