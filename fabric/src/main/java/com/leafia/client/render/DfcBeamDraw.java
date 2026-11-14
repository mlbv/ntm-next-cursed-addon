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

import com.hbm.client.render.BeamRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.joml.Quaternionfc;

public final class DfcBeamDraw {
    private DfcBeamDraw() {}

    public static void submit(
            List<DfcComponentSnapshot.Beam> beams,
            PoseStack poses,
            OrderedSubmitNodeCollector collector) {
        submit(beams, poses, collector, BeamRenderTypes.ADDITIVE);
    }

    static void submit(
            List<DfcComponentSnapshot.Beam> beams,
            PoseStack poses,
            OrderedSubmitNodeCollector collector,
            RenderType beamType) {
        for (var beam : beams) {
            poses.pushPose();
            poses.mulPose(beam.pose());
            double x = beam.direction().x, y = beam.direction().y, z = beam.direction().z;
            float yaw = (float) (Math.atan2(x, z) * 180 / Math.PI),
                    pitch =
                            (float)
                                    (Math.atan2(y, (float) Math.sqrt(x * x + z * z))
                                            * 180
                                            / Math.PI);
            poses.mulPose((Quaternionfc) Axis.YP.rotationDegrees(180));
            poses.mulPose((Quaternionfc) Axis.YP.rotationDegrees(yaw));
            poses.mulPose((Quaternionfc) Axis.XP.rotationDegrees(pitch - 90));
            var path = new DfcBeamPath();
            path.update(
                    beam.direction().length(),
                    beam.segments(),
                    beam.seed(),
                    beam.radius(),
                    beam.wave());
            collector.submitCustomGeometry(
                    poses,
                    beamType,
                    (pose, buffer) ->
                            path.write(
                                    pose,
                                    buffer,
                                    beam.layers(),
                                    beam.thickness(),
                                    beam.outer(),
                                    beam.inner()));
            poses.popPose();
        }
    }
}
