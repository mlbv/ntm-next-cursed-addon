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

import com.leafia.client.model.NullModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Unit;
import net.minecraft.world.phys.Vec3;

public final class NullNativeRenderer {
    public record Scene(NullFrame[] frames, Model.Simple[] models) {}

    public static final Scene EMPTY = new Scene(new NullFrame[0], new Model.Simple[0]);
    private static EntityModelSet modelSet;
    private static Model.Simple[] models;

    private NullNativeRenderer() {}

    public static Scene prepare(NullFrame[] frames) {
        if (frames.length == 0) return EMPTY;
        var current = Minecraft.getInstance().getEntityModels();
        if (current != modelSet) {
            modelSet = current;
            var root = current.bakeLayer(NullModel.LAYER);
            models = new Model.Simple[NullPose.PARTS.length];
            for (int i = 0; i < models.length; i++)
                models[i] =
                        new Model.Simple(
                                root.getChild(NullPose.PARTS[i]), ignored -> NullRenderTypes.BODY);
        }
        return new Scene(frames, models);
    }

    public static void submit(
            Scene scene, Vec3 camera, PoseStack pose, SubmitNodeCollector output) {
        Model.Simple[] models = scene.models();
        for (var frame : scene.frames()) {
            if (!frame.visible()) continue;
            pose.pushPose();
            pose.translate(
                    frame.position().x - camera.x,
                    frame.position().y - camera.y,
                    frame.position().z - camera.z);
            for (int pass = 0; pass < 2; pass++)
                for (int part = 0; part < models.length; part++) {
                    pose.pushPose();
                    pose.mulPose(frame.parts()[part]);
                    output.submitModel(
                            models[part],
                            Unit.INSTANCE,
                            pose,
                            pass == 0 ? NullRenderTypes.EYES : NullRenderTypes.BODY,
                            pass == 0 ? LightCoordsUtil.FULL_BRIGHT : frame.light(),
                            OverlayTexture.NO_OVERLAY,
                            pass == 0 ? frame.eyeColor() : frame.bodyColor(),
                            null,
                            0,
                            null);
                    pose.popPose();
                }
            pose.popPose();
        }
    }
}
