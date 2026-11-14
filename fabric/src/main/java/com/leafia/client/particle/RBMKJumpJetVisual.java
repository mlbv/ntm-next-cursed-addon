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

import com.hbm.client.render.flywheel.PackedQuadMesh;
import com.leafia.client.render.RBMKJumpRenderTypes;
import com.leafia.client.render.SourceFloatTintInstance;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visual.EffectVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.SingleMeshModel;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.minecraft.client.Minecraft;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;

final class RBMKJumpJetVisual implements EffectVisual<RBMKJumpJetParticle>, SimpleDynamicVisual {
    private static final RendererReloadCache<Integer, Model> MODELS =
            new RendererReloadCache<>(
                    frame -> new SingleMeshModel(mesh(frame), RBMKJumpRenderTypes.JET_MATERIAL));
    private final RBMKJumpJetParticle particle;
    private final VisualizationContext context;
    private final SourceFloatTintInstance instance;
    private int frame;

    RBMKJumpJetVisual(VisualizationContext context, RBMKJumpJetParticle particle) {
        this.context = context;
        this.particle = particle;
        frame = particle.frame();
        instance =
                context.instancerProvider()
                        .instancer(SourceFloatTintInstance.TYPE, MODELS.get(frame))
                        .createInstance();
        write();
    }

    static PackedQuadMesh mesh(int frame) {
        float u = frame * (1 / 20F), v = u + 1 / 20F;
        return PackedQuadMesh.of(
                new float[] {
                    -1, 0, 0, v, 1, 0, 1, 0, -1, 4, 0, v, 0, 0, 1, 0, 1, 4, 0, u, 0, 0, 1, 0, 1, 0,
                    0, u, 1, 0, 1, 0
                },
                null,
                null);
    }

    private void write() {
        instance.setVisible(particle.isAlive());
        if (!particle.isAlive()) return;
        int next = particle.frame();
        if (next != frame) {
            context.instancerProvider()
                    .instancer(SourceFloatTintInstance.TYPE, MODELS.get(next))
                    .stealInstance(instance);
            frame = next;
        }
        var origin = context.renderOrigin();
        instance.setTransform(
                        particle.pose(
                                Minecraft.getInstance().gameRenderer.mainCamera(),
                                new Vec3(origin.getX(), origin.getY(), origin.getZ())))
                .color(1, 1, 1, particle.alpha())
                .light(LightCoordsUtil.FULL_BRIGHT)
                .setChanged();
    }

    @Override
    public void beginFrame(DynamicVisual.Context context) {
        write();
    }

    @Override
    public void update(float partial) {
        write();
    }

    @Override
    public void delete() {
        instance.delete();
    }
}
