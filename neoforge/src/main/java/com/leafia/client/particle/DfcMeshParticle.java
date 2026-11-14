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
import com.leafia.client.render.DfcClientEffects;
import dev.engine_room.flywheel.api.visual.EffectVisual;
import dev.engine_room.flywheel.api.visualization.*;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class DfcMeshParticle extends LegacyMoveParticle implements VisualParticle {
    public static final ParticleRenderType GROUP = new ParticleRenderType("leafia:dfc_mesh", "DFM");

    public enum Kind {
        BLAST,
        EYE,
        NUKE,
        SHOCK,
        FLASH
    }

    public final Kind kind;
    final int color;
    private final float speed, flyHeight, flyAngle, flashScale;
    private final DfcFrame frame;
    private final int radius, flash;
    private boolean reached;
    private float percentage;
    public final List<Vec3> points;
    private @Nullable VisualizationManager manager;

    private DfcMeshParticle(
            ClientLevel level,
            Vec3 position,
            Kind kind,
            int color,
            int radius,
            int lifetime,
            int flash,
            float scale,
            List<Vec3> points) {
        super(level, position.x, position.y, position.z);
        this.kind = kind;
        this.color = color | 0xFF000000;
        this.radius = radius;
        this.lifetime = lifetime;
        this.flash = flash;
        this.points = List.copyOf(points);
        hasPhysics = false;
        flashScale = scale;
        if (kind == Kind.BLAST) {
            xd = (double) (random.nextFloat() - .5F) * 3;
            yd = (double) (random.nextFloat() - .5F) * 3;
            zd = (double) (random.nextFloat() - .5F) * 3;
            this.lifetime = (int) (8D / (random.nextDouble() * .8 + .2)) + 4;
        }
        if (kind == Kind.EYE) {
            double rx = random.nextGaussian() * 15,
                    ry = random.nextDouble() * 360,
                    rz = random.nextGaussian() * 15;
            frame = new DfcFrame(position).rotateY(ry).rotateX(rx).rotateZ(rz);
            flyHeight = (random.nextFloat() * .5F + .75F) * scale;
            flyAngle = random.nextFloat() * 180 + 90;
            speed = 1 / (random.nextFloat() * 20 + 20);
            this.lifetime = (int) Math.ceil(1 / speed);
        } else {
            frame = new DfcFrame(position);
            flyHeight = 0;
            flyAngle = 0;
            speed = 0;
        }
    }

    public static DfcMeshParticle blast(ClientLevel level, Vec3 position, int color) {
        return new DfcMeshParticle(level, position, Kind.BLAST, color, 0, 0, 0, 0, List.of());
    }

    public static DfcMeshParticle eye(ClientLevel level, Vec3 position, int color, float scale) {
        return new DfcMeshParticle(level, position, Kind.EYE, color, 0, 0, 0, scale, List.of());
    }

    public static DfcMeshParticle nuke(
            ClientLevel level, Vec3 position, int radius, int lifetime, int flash) {
        return new DfcMeshParticle(
                level, position, Kind.NUKE, -1, radius, lifetime, flash, 0, List.of());
    }

    public static DfcMeshParticle flash(ClientLevel level, Vec3 position) {
        return flash(level, position, 10, 5, 10);
    }

    public static DfcMeshParticle flash(
            ClientLevel level, Vec3 position, float scale, int ticksIn, int ticksOut) {
        return new DfcMeshParticle(
                level, position, Kind.FLASH, -1, 0, ticksIn + ticksOut, ticksIn, scale, List.of());
    }

    public static DfcMeshParticle shock(ClientLevel level, Vec3 position, List<Vec3> points) {
        return new DfcMeshParticle(level, position, Kind.SHOCK, -1, 0, 5, 0, 0, points);
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (kind == Kind.EYE) {
            age++;
            percentage += speed;
            if (percentage >= 1) remove();
            return;
        }
        if (age++ >= lifetime) {
            remove();
            return;
        }
        if (kind == Kind.BLAST) setPos(x + xd, y + yd, z + zd);
    }

    public Matrix4f pose(float partial, Vec3 origin) {
        Vec3 position =
                new Vec3(xo + (x - xo) * partial, yo + (y - yo) * partial, zo + (z - zo) * partial);
        float size = .2F;
        if (kind == Kind.EYE) {
            float percent = percentage + partial * speed;
            position =
                    frame.rotateY(percent * flyAngle)
                            .translate(0, 0, -flyHeight * Math.sin(percent * Math.PI))
                            .position();
        }
        if (kind == Kind.NUKE) {
            float t = (age + partial) / lifetime;
            size = (1 - (1 - t) * (1 - t)) * radius * 2;
            var player = Minecraft.getInstance().player;
            if (!reached
                    && player != null
                    && size / 2 >= position.distanceTo(player.getEyePosition())) {
                reached = true;
                DfcClientEffects.flash(100 + flash);
            }
        }
        if (kind == Kind.FLASH) {
            float time = age + partial,
                    ratio = time < flash ? time / flash : 1 - (time - flash) / (lifetime - flash);
            size = (float) (.05 * flashScale * Math.pow(Math.max(ratio, 0), .75) * .2 * 20);
        }
        return new Matrix4f()
                .translation(
                        (float) (position.x - origin.x),
                        (float) (position.y - origin.y),
                        (float) (position.z - origin.z))
                .scale(size);
    }

    public float opacity() {
        return kind == Kind.NUKE
                ? Math.clamp(1 - Math.max((age - (lifetime - 20)) / 20F, 0), 0, 1)
                : 1;
    }

    public int tint() {
        return kind == Kind.NUKE ? ARGB.colorFromFloat(opacity(), 1, 1, 1) : color;
    }

    public boolean shockVisible() {
        return random.nextInt(4) >= 1;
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
        return new DfcMeshParticleVisual(context, this, partial);
    }
}
