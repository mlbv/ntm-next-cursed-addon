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

package com.leafia.client.particle;

import com.leafia.particle.TurbineSteamOptions;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public final class TurbineSteamParticle extends SingleQuadParticle {
    private final int distance;
    private final SpriteSet sprites;
    private double travelled;
    private int actualAge;

    private TurbineSteamParticle(
            ClientLevel level,
            double x,
            double y,
            double z,
            double dx,
            double dy,
            double dz,
            int distance,
            SpriteSet sprites) {
        super(level, x, y, z, 0, 0, 0, sprites.first());
        this.distance = distance;
        this.sprites = sprites;
        xd = dx;
        yd = dy;
        zd = dz;
        hasPhysics = false;
        lifetime = 200;
        float color = 1 - random.nextFloat() * .3F;
        rCol = gCol = bCol = color;
        quadSize *= 1.875F;
    }

    @Override
    public Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    @Override
    public float getQuadSize(float partial) {
        return quadSize * Mth.clamp((age + partial) / lifetime * 32F, 0F, 1F);
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        travelled += Math.abs(xd) + Math.abs(yd) + Math.abs(zd);
        double progress = travelled / distance;
        actualAge++;
        if (progress >= 1 || actualAge > lifetime) remove();
        int frame = 7 - (int) Math.min(progress * 8, 7);
        setSprite(sprites.get(frame, 7));
        age = (int) (travelled * lifetime / 32);
        move(xd, yd, zd);
    }

    public static final class Provider implements ParticleProvider<TurbineSteamOptions> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(
                TurbineSteamOptions options,
                ClientLevel level,
                double x,
                double y,
                double z,
                double dx,
                double dy,
                double dz,
                RandomSource random) {
            return new TurbineSteamParticle(
                    level, x, y, z, dx, dy, dz, options.distance(), sprites);
        }
    }
}
