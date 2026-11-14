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

import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public final class SellacityCloudParticle extends SingleQuadParticle {
    private final SpriteSet sprites;

    public SellacityCloudParticle(
            ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z, 0, 0, 0, sprites.first());
        this.sprites = sprites;
        xd *= .10000000149011612D;
        yd *= .10000000149011612D;
        zd *= .10000000149011612D;
        float color = 1F - (float) (random.nextDouble() * .30000001192092896D);
        rCol = gCol = bCol = color;
        quadSize *= .25F;
        lifetime = (int) (8D / (random.nextDouble() * .8D + .3D));
        lifetime = (int) (lifetime * 2.5F);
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
        if (age++ >= lifetime) remove();
        setSprite(sprites.get(Math.max(0, 7 - age * 8 / lifetime), 7));
        move(xd, yd, zd);
        xd *= .9599999785423279D;
        yd *= .9599999785423279D;
        zd *= .9599999785423279D;
        var player = level.getNearestPlayer(x, y, z, 2, false);
        if (player != null && y > player.getBoundingBox().minY) {
            y += (player.getBoundingBox().minY - y) * .2D;
            yd += (player.getDeltaMovement().y - yd) * .2D;
            setPos(x, y, z);
        }
        if (onGround) {
            xd *= .699999988079071D;
            zd *= .699999988079071D;
        }
    }

    @Override
    public void move(double dx, double dy, double dz) {
        double oldX = dx, oldY = dy, oldZ = dz;
        if (hasPhysics
                && (dx != 0 || dy != 0 || dz != 0)
                && dx * dx + dy * dy + dz * dz < MAXIMUM_COLLISION_VELOCITY_SQUARED) {
            var movement =
                    Entity.collideBoundingBox(
                            CollisionContext.positionContext(y),
                            new Vec3(dx, dy, dz),
                            getBoundingBox(),
                            level,
                            List.of());
            dx = movement.x;
            dy = movement.y;
            dz = movement.z;
        }
        if (dx != 0 || dy != 0 || dz != 0) {
            setBoundingBox(getBoundingBox().move(dx, dy, dz));
            setLocationFromBoundingbox();
        }
        onGround = oldY != dy && oldY < 0;
        if (oldX != dx) xd = 0;
        if (oldY != dy) yd = 0;
        if (oldZ != dz) zd = 0;
    }

    public static final class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(
                SimpleParticleType type,
                ClientLevel level,
                double x,
                double y,
                double z,
                double dx,
                double dy,
                double dz,
                RandomSource random) {
            return new SellacityCloudParticle(level, x, y, z, sprites);
        }
    }
}
