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

package com.leafia.client.render.flywheel;

import com.hbm.client.render.flywheel.BeamVisual;
import com.hbm.client.render.flywheel.HbmDynamicEntityVisual;
import com.hbm.render.util.BeamPronter.EnumWaveType;
import com.leafia.client.render.AMRifleClient;
import com.leafia.entity.projectile.AMRifleBeam;
import com.leafia.items.CursedItems;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;

public final class AMRifleBeamVisual extends HbmDynamicEntityVisual<AMRifleBeam> {
    private final BeamVisual beam;
    private final BlockPos anchor;

    public AMRifleBeamVisual(VisualizationContext context, AMRifleBeam entity, float partial) {
        super(context, entity, partial);
        anchor = entity.blockPosition();
        beam = new BeamVisual(context, entity.level(), anchor, false, 4, 1, true);
        write(partial);
    }

    @Override
    public boolean isVisible(FrustumIntersection frustum) {
        return true;
    }

    @Override
    protected void frame(Context context) {
        write(context.partialTick());
    }

    private void write(float partial) {
        if (entity.getBulletConfig() != CursedItems.AM_RIFLE_BULLET) {
            beam.hide();
            return;
        }
        double age =
                Mth.clamp(
                        1D
                                - ((double) entity.tickCount - 2 + partial)
                                        / CursedItems.AM_RIFLE_BULLET.expires,
                        0,
                        1);
        int source = AMRifleClient.color(entity.renderHue()),
                red = (int) (((source >> 16) & 255) * age),
                green = (int) (((source >> 8) & 255) * age),
                blue = (int) ((source & 255) * age),
                color = (red << 16) | (green << 8) | blue;
        var pose =
                new Matrix4f()
                        .translation(
                                (float) (entity.getX() - anchor.getX()),
                                (float) (entity.getY() - anchor.getY()),
                                (float) (entity.getZ() - anchor.getZ()))
                        .rotateY((float) Math.toRadians(180 - entity.getExactYaw()))
                        .rotateX((float) Math.toRadians(-entity.getExactPitch() - 90))
                        .scale((float) (age / 2 + .5), 1, (float) (age / 2 + .5));
        double length = entity.getBeamLength();
        beam.update(
                pose,
                0,
                length,
                0,
                EnumWaveType.RANDOM,
                entity.tickCount / 3,
                (int) (length / 2 + 1),
                0,
                .025F,
                color,
                color);
    }

    @Override
    protected void _delete() {
        beam.delete();
    }
}
