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

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class ElevatorNative {
    private ElevatorNative() {}

    public static AABB bounds(ElevatorFrame frame, Font font) {
        var result = frame.bounds();
        var point = new Vector3f();
        for (var label : frame.labels()) {
            var glyphs =
                    font.prepareText(label.text().getVisualOrderText(), 0, 3, -1, false, false, 0)
                            .bounds();
            if (glyphs == null) continue;
            var pose =
                    ElevatorPoses.labelWidth(new Matrix4f(label.pose()), font.width(label.text()));
            var bounds = new AABB.Builder();
            for (int corner = 0; corner < 4; corner++) {
                pose.transformPosition(
                        point.set(
                                (corner & 1) == 0 ? glyphs.left() : glyphs.right(),
                                (corner & 2) == 0 ? glyphs.top() : glyphs.bottom(),
                                0));
                bounds.include(point);
            }
            result = result.minmax(bounds.build());
        }
        return result;
    }

    public static void submit(
            ElevatorFrame frame,
            PoseStack pose,
            SubmitNodeCollector collector,
            Font font,
            int light) {
        int order = 0;
        for (var draw : frame.draws()) {
            pose.pushPose();
            pose.mulPose(draw.pose());
            int drawLight = draw.key().unlit() ? LightCoordsUtil.FULL_BRIGHT : light;
            var group = ElevatorMeshes.group(draw.key());
            collector
                    .order(order++)
                    .submitCustomGeometry(
                            pose,
                            ElevatorMeshes.nativeType(draw.key()),
                            (matrix, buffer) ->
                                    group.emit(matrix, buffer, drawLight, draw.color(), true));
            pose.popPose();
        }
        for (var label : frame.labels()) {
            pose.pushPose();
            pose.mulPose(
                    ElevatorPoses.labelWidth(new Matrix4f(label.pose()), font.width(label.text())));
            collector
                    .order(order++)
                    .submitText(
                            pose,
                            0,
                            3,
                            label.text().getVisualOrderText(),
                            false,
                            Font.DisplayMode.NORMAL,
                            light,
                            -1,
                            0,
                            0);
            pose.popPose();
        }
    }
}
