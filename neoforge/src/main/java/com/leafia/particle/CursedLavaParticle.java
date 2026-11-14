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

import com.leafia.client.particle.CursedQuadParticle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;

abstract class CursedLavaParticle extends CursedQuadParticle {
    private final SimpleParticleType trail;

    protected CursedLavaParticle(
            ClientLevel level, double x, double y, double z, SimpleParticleType trail) {
        super(level, x, y, z);
        this.trail = trail;
        float initialScale = (random.nextFloat() * .5F + .5F) * 2;
        setPos(
                x + (random.nextFloat() - random.nextFloat()) * .05F,
                y + (random.nextFloat() - random.nextFloat()) * .05F,
                z + (random.nextFloat() - random.nextFloat()) * .05F);
        xd = (random.nextFloat() * .4F - .2F) / 2D;
        yd = (random.nextFloat() * .4F + .05F) / 2D;
        zd = (random.nextFloat() * .4F - .2F) / 2D;
        scale = (initialScale * random.nextFloat() * 2 + .2F) * .08F;
        lifetime = (int) (16D / (random.nextDouble() * .8D + .2D));
        hasPhysics = true;
    }

    @Override
    public final void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (age++ >= lifetime) remove();
        float fraction = age / (float) lifetime;
        if (random.nextFloat() > fraction) level.addParticle(trail, x, y, z, xd, yd, zd);
        yd -= .03D;
        move(xd, yd, zd);
        xd *= .9990000128746033D;
        yd *= .9990000128746033D;
        zd *= .9990000128746033D;
        if (onGround) {
            xd *= .699999988079071D;
            zd *= .699999988079071D;
        }
    }
}
