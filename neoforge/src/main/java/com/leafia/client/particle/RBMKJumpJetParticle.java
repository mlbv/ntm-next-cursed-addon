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
import com.hbm.util.GameTime;
import dev.engine_room.flywheel.api.visual.EffectVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class RBMKJumpJetParticle extends Particle implements VisualParticle {
    public static final ParticleRenderType GROUP =
            new ParticleRenderType("leafia:rbmk_jump_jet", "LRJ");
    public final float scale;
    private final long born;
    private @Nullable VisualizationManager manager;

    public RBMKJumpJetParticle(ClientLevel level, double x, double y, double z, int lifetime) {
        super(level, x, y, z);
        this.lifetime = lifetime;
        scale = 1 + random.nextFloat();
        born = GameTime.millis();
        hasPhysics = false;
    }

    public int sourceAge() {
        return Math.min(lifetime, (int) Math.max(0, (GameTime.millis() - born) / 50));
    }

    public int frame() {
        return sourceAge() * 20 / lifetime;
    }

    public float alpha() {
        int age = sourceAge();
        float alpha = 1;
        if (age < 20) alpha = age / 20F;
        if (age > lifetime - 20) alpha = (lifetime - age) / 20F;
        return alpha * .5F;
    }

    public Matrix4f pose(Camera camera, Vec3 origin) {
        var entity = camera.entity();
        float yaw = (entity == null ? camera.yRot() : entity.getYRot()) * Mth.DEG_TO_RAD;
        float pitch = (entity == null ? camera.xRot() : entity.getXRot()) * Mth.DEG_TO_RAD;
        return new Matrix4f()
                .translation(
                        (float) (x - origin.x) + Mth.cos(yaw),
                        (float) (y - origin.y) + Mth.cos(pitch),
                        (float) (z - origin.z) + Mth.sin(yaw))
                .rotateY(-camera.yRot() * Mth.DEG_TO_RAD)
                .translate(-1, 0, 0)
                .scale(scale, scale, 1);
    }

    @Override
    public void tick() {
        if (sourceAge() >= lifetime) remove();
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
        return new RBMKJumpJetVisual(context, this);
    }
}
