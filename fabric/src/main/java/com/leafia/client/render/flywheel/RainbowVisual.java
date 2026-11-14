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

import com.hbm.client.render.RenderTextures;
import com.hbm.client.render.flywheel.HbmDynamicEntityVisual;
import com.leafia.client.render.RainbowGeometry;
import com.leafia.client.render.SourceFloatTintInstance;
import com.leafia.entity.effect.RainbowEntity;
import dev.engine_room.flywheel.api.material.CardinalLightingMode;
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.material.WriteMask;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.material.CutoutShaders;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.model.SingleMeshModel;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class RainbowVisual extends HbmDynamicEntityVisual<RainbowEntity> {
    private static final Model[] MODELS = models();
    private final SourceFloatTintInstance[] shells = new SourceFloatTintInstance[9];
    private final Vector3f position = new Vector3f();
    private final Matrix4f pose = new Matrix4f();

    public RainbowVisual(VisualizationContext context, RainbowEntity entity, float partialTick) {
        super(context, entity, partialTick);
        for (int shell = 0; shell < 9; shell++)
            shells[shell] =
                    instancerProvider()
                            .instancer(SourceFloatTintInstance.TYPE, MODELS[shell])
                            .createInstance();
        writeFrame(partialTick);
    }

    private static Model[] models() {
        var material =
                SimpleMaterial.builder()
                        .texture(RenderTextures.WHITE)
                        .mipmap(false)
                        .cutout(CutoutShaders.OFF)
                        .transparency(Transparency.ORDER_INDEPENDENT_ADDITIVE)
                        .writeMask(WriteMask.COLOR)
                        .useLight(false)
                        .useOverlay(false)
                        .cardinalLightingMode(CardinalLightingMode.OFF)
                        .ambientOcclusion(false)
                        .backfaceCulling(false)
                        .build();
        var models = new Model[9];
        for (int shell = 0; shell < 9; shell++)
            models[shell] = new SingleMeshModel(RainbowGeometry.mesh(shell), material);
        return models;
    }

    @Override
    public boolean isVisible(FrustumIntersection frustum) {
        return sphereVisible(frustum, 0, 4.01F);
    }

    @Override
    protected void frame(Context context) {
        writeFrame(context.partialTick());
    }

    private void writeFrame(float partialTick) {
        if (entity.tickCount == 0) getVisualPosition(position);
        else getVisualPosition(partialTick, position);
        pose.translation(position)
                .rotateY(entity.getYRot() * Mth.DEG_TO_RAD)
                .rotateX(-entity.getXRot() * Mth.DEG_TO_RAD);
        int flags = entity.colorFlags();
        for (int shell = 0; shell < 9; shell++) {
            int color = RainbowGeometry.color(flags, shell);
            shells[shell]
                    .setTransform(pose)
                    .color(ARGB.redFloat(color), ARGB.greenFloat(color), ARGB.blueFloat(color), 1)
                    .setChanged();
        }
    }

    @Override
    protected void _delete() {
        for (var shell : shells) shell.delete();
    }
}
