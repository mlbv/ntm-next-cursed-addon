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

package com.leafia.client.render;

import com.leafia.client.particle.NullVisual;
import dev.engine_room.flywheel.api.visual.Effect;
import dev.engine_room.flywheel.api.visual.EffectVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class NullActor implements Effect {
    private final ClientLevel level;
    public final Vec3 position;
    public volatile boolean alive = true;
    public volatile NullFrame frame;
    private int age, settledTicks;
    private float bodyYaw,
            previousBodyYaw,
            headYaw,
            previousHeadYaw,
            pitch,
            previousPitch,
            referenceYaw;

    public NullActor(ClientLevel level, Vec3 position) {
        this.level = level;
        this.position = position;
    }

    @Override
    public ClientLevel level() {
        return level;
    }

    @Override
    public EffectVisual<?> visualize(VisualizationContext context, float partialTick) {
        return new NullVisual(context, this);
    }

    void tick(Vec3 player, double playerEyeY) {
        previousBodyYaw = bodyYaw;
        previousHeadYaw = headYaw;
        previousPitch = pitch;
        age++;
        float allowance = 75F;
        if (Math.abs(headYaw - referenceYaw) > 15F) {
            settledTicks = 0;
            referenceYaw = headYaw;
        } else if (++settledTicks > 10)
            allowance = Math.max(1F - (settledTicks - 10) / 10F, 0F) * 75F;
        bodyYaw = headYaw - Mth.clamp(Mth.wrapDegrees(headYaw - bodyYaw), -allowance, allowance);
        double dx = player.x - position.x,
                dz = player.z - position.z,
                dy = playerEyeY - (position.y + 1.8F * .85F);
        float targetYaw = (float) (Math.atan2(dz, dx) * 180D / Math.PI) - 90F;
        float targetPitch =
                (float) (-Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180D / Math.PI);
        headYaw += Mth.clamp(Mth.wrapDegrees(targetYaw - headYaw), -10F, 10F);
        pitch += Mth.clamp(Mth.wrapDegrees(targetPitch - pitch), -40F, 40F);
    }

    NullFrame prepare(Vec3 player, float partialTick, long generation) {
        double distance = player.distanceTo(position);
        float brightness = (float) Math.min(Math.pow((distance - 20D) / 20D, 2D), 1D);
        var random = level.getRandom();
        double spread = .05D * (1F - brightness);
        double x = random.nextGaussian() * spread,
                y = random.nextGaussian() * spread,
                z = random.nextGaussian() * spread;
        float alpha = 1F - random.nextFloat() * .95F * (brightness * .75F + .25F);
        float body = previousBodyYaw + Mth.wrapDegrees(bodyYaw - previousBodyYaw) * partialTick;
        float head = previousHeadYaw + Mth.wrapDegrees(headYaw - previousHeadYaw) * partialTick;
        return new NullFrame(
                this,
                generation,
                position,
                NullPose.parts(
                        body,
                        head,
                        Mth.lerp(partialTick, previousPitch, pitch),
                        age + partialTick,
                        x,
                        y,
                        z),
                brightness,
                alpha,
                LightCoordsUtil.getLightCoords(level, BlockPos.containing(position)));
    }
}
