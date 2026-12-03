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

import com.hbm.client.particle.VisualParticle;
import com.hbm.particle.LegacyMoveParticle;
import com.leafia.blockentity.machine.dfc.DfcFrame;
import com.leafia.client.render.DfcBeamPath;
import com.leafia.client.render.DfcComponentSnapshot;
import dev.engine_room.flywheel.api.visual.EffectVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class FabricationSpark extends LegacyMoveParticle implements VisualParticle {
    public static final ParticleRenderType GROUP =
            new ParticleRenderType("leafia:fabrication_spark", "LFS");
    private static final int POINTS = 8, SAMPLES_PER_TICK = 3;
    private final Vec3[] samples = new Vec3[POINTS - 1 + SAMPLES_PER_TICK];
    private @Nullable VisualizationManager manager;

    public FabricationSpark(ClientLevel level, Vec3 position, double speed) {
        this(level, position, new Vec3(0, 1, 0), speed);
    }

    public FabricationSpark(ClientLevel level, Vec3 position, Vec3 normal, double speed) {
        super(level, position.x, position.y, position.z);
        var rng = level.getRandom();
        var direction =
                DfcFrame.looking(position, position.add(normal))
                        .rotateX((rng.nextDouble() * 2 - 1) * 45)
                        .rotateY((rng.nextDouble() * 2 - 1) * 45)
                        .rotateZ((rng.nextDouble() * 2 - 1) * 45)
                        .front()
                        .scale(speed);
        xd = direction.x;
        yd = direction.y;
        zd = direction.z;
        lifetime = (int) (16 / (random.nextDouble() * .8 + .2));
        hasPhysics = true;
        samples[0] = position;
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (age++ >= lifetime) {
            remove();
            return;
        }
        yd -= .06;
        move(xd, yd, zd);
        xd *= .9990000128746033D;
        yd *= .9990000128746033D;
        zd *= .9990000128746033D;
        if (onGround) {
            xd *= .699999988079071D;
            zd *= .699999988079071D;
        }
        for (int sample = 1; sample <= SAMPLES_PER_TICK; sample++) {
            double t = sample / (double) SAMPLES_PER_TICK;
            samples[Math.floorMod((age - 1) * SAMPLES_PER_TICK + sample, samples.length)] =
                    new Vec3(xo + (x - xo) * t, yo + (y - yo) * t, zo + (z - zo) * t);
        }
    }

    public List<DfcComponentSnapshot.Beam> beams(float partial, Vec3 origin) {
        double time = (age - 1 + partial) * SAMPLES_PER_TICK;
        if (time < 0) return List.of();
        int newest = (int) time;
        double elapsed = time - newest;
        var out = new ArrayList<DfcComponentSnapshot.Beam>(POINTS - 1);
        Vec3 previous =
                new Vec3(xo + (x - xo) * partial, yo + (y - yo) * partial, zo + (z - zo) * partial);
        for (int point = 1; point < POINTS && newest - point + 1 >= 0; point++) {
            Vec3 current = samples[Math.floorMod(newest - point + 1, samples.length)];
            if (point == POINTS - 1)
                current = current.add(previous.subtract(current).scale(elapsed));
            Vec3 direction = current.subtract(previous);
            Vec3 base = previous.subtract(origin);
            if (direction.lengthSqr() > 0)
                out.add(
                        new DfcComponentSnapshot.Beam(
                                new Matrix4f()
                                        .translation(
                                                (float) base.x, (float) base.y, (float) base.z),
                                direction,
                                DfcBeamPath.Wave.STRAIGHT,
                                0,
                                1,
                                0,
                                1,
                                .014F * (1 - point / (float) POINTS),
                                0xFFEE80,
                                0xFFEE80));
            previous = current;
        }
        return out;
    }

    @Override
    public ParticleRenderType getGroup() {
        return GROUP;
    }

    @Override
    public ClientLevel level() {
        return level;
    }

    @Override
    public @Nullable VisualizationManager visualManager() {
        return manager;
    }

    @Override
    public void visualManager(@Nullable VisualizationManager value) {
        manager = value;
    }

    @Override
    public EffectVisual<?> visualize(VisualizationContext context, float partial) {
        return new FabricationSparkVisual(context, this, partial);
    }
}
