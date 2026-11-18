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

import com.hbm.client.render.flywheel.LightBounds;
import com.leafia.client.model.NullModel;
import com.leafia.client.render.NullActor;
import com.leafia.client.render.NullFrame;
import com.leafia.client.render.NullPose;
import com.leafia.client.render.NullRenderTypes;
import dev.engine_room.flywheel.api.material.CardinalLightingMode;
import dev.engine_room.flywheel.api.material.Material;
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visual.EffectVisual;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.material.CutoutShaders;
import dev.engine_room.flywheel.lib.material.LightShaders;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.model.part.ModelTrees;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public final class NullVisual
        implements EffectVisual<NullActor>, SimpleDynamicVisual, ShaderLightVisual {
    private static final Material EYES =
            SimpleMaterial.builder()
                    .texture(NullRenderTypes.EYE_TEXTURE)
                    .mipmap(false)
                    .backfaceCulling(false)
                    .useLight(false)
                    .useOverlay(false)
                    .ambientOcclusion(false)
                    .cardinalLightingMode(CardinalLightingMode.OFF)
                    .cutout(CutoutShaders.ONE_TENTH)
                    .build();
    private static final Material BODY =
            SimpleMaterial.builder()
                    .texture(NullRenderTypes.BODY_TEXTURE)
                    .mipmap(false)
                    .backfaceCulling(false)
                    .useLight(true)
                    .useOverlay(false)
                    .ambientOcclusion(false)
                    .cardinalLightingMode(CardinalLightingMode.ENTITY)
                    .light(LightShaders.SMOOTH)
                    .transparency(Transparency.TRANSLUCENT)
                    .cutout(CutoutShaders.ONE_TENTH)
                    .build();
    private final NullActor actor;
    private final Vec3i origin;
    private final TransformedInstance[] eyes = new TransformedInstance[7],
            body = new TransformedInstance[7];
    private final Matrix4f pose = new Matrix4f();
    private final Model[] litModels = new Model[7];
    private SectionCollector sections;
    private AABB previousBounds;

    public static void initModels() {}

    public NullVisual(VisualizationContext context, NullActor actor) {
        this.actor = actor;
        origin = context.renderOrigin();
        var eyeModels = ModelTrees.of(NullModel.LAYER, EYES);
        var bodyModels = ModelTrees.of(NullModel.LAYER, BODY);
        for (int i = 0; i < 7; i++) {
            eyes[i] =
                    context.instancerProvider()
                            .instancer(
                                    InstanceTypes.TRANSFORMED,
                                    eyeModels.childOrThrow(NullPose.PARTS[i]).model())
                            .createInstance();
            litModels[i] = bodyModels.childOrThrow(NullPose.PARTS[i]).model();
            body[i] =
                    context.instancerProvider()
                            .instancer(InstanceTypes.TRANSFORMED, litModels[i])
                            .createInstance();
        }
        writeFrame();
    }

    private void writeFrame() {
        NullFrame frame = actor.frame;
        boolean visible = frame != null && frame.visible();
        for (int i = 0; i < 7; i++) {
            eyes[i].setVisible(visible);
            body[i].setVisible(visible);
            if (!visible) continue;
            pose.translation(
                            (float) (frame.position().x - origin.getX()),
                            (float) (frame.position().y - origin.getY()),
                            (float) (frame.position().z - origin.getZ()))
                    .mul(frame.parts()[i]);
            eyes[i].setTransform(pose)
                    .color(1F, frame.brightness(), frame.brightness(), 1F)
                    .light(0)
                    .setChanged();
            body[i].setTransform(pose).color(1F, 1F, 1F, frame.alpha()).light(0).setChanged();
        }
        if (visible) {
            BlockPos anchor = BlockPos.containing(frame.position());
            AABB bounds = null;
            for (int i = 0; i < 7; i++) {
                pose.translation(
                                (float) (frame.position().x - anchor.getX()),
                                (float) (frame.position().y - anchor.getY()),
                                (float) (frame.position().z - anchor.getZ()))
                        .mul(frame.parts()[i]);
                AABB part = LightBounds.lightBounds(litModels[i], pose, anchor);
                bounds = bounds == null ? part : bounds.minmax(part);
            }
            previousBounds = LightBounds.sections(sections, bounds, previousBounds);
        }
    }

    @Override
    public void beginFrame(DynamicVisual.Context context) {
        writeFrame();
    }

    @Override
    public void update(float partialTick) {}

    @Override
    public void setSectionCollector(SectionCollector collector) {
        sections = collector;
        writeFrame();
    }

    @Override
    public void delete() {
        for (int i = 0; i < 7; i++) {
            eyes[i].delete();
            body[i].delete();
        }
    }
}
