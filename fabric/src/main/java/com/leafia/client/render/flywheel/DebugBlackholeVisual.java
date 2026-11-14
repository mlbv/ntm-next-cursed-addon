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

import com.leafia.blockentity.DebugBlackholeBlockEntity;
import com.leafia.client.render.DebugBlackholeMeshes;
import com.leafia.client.render.SourceFloatTintInstance;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.visual.AbstractBoundedBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.function.Consumer;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public final class DebugBlackholeVisual
        extends AbstractBoundedBlockEntityVisual<DebugBlackholeBlockEntity>
        implements CulledDynamicVisual {
    private final SourceFloatTintInstance[] lenses = new SourceFloatTintInstance[3];
    private final SourceFloatTintInstance inner, outer, beams;

    public DebugBlackholeVisual(
            VisualizationContext context, DebugBlackholeBlockEntity entity, float partial) {
        super(context, entity, partial);
        var parts = DebugBlackholeMeshes.parts();
        for (int i = 0; i < 3; i++)
            lenses[i] =
                    instancerProvider()
                            .instancer(SourceFloatTintInstance.TYPE, parts.lensModel())
                            .createInstance()
                            .color(1, .35F, .127F, 1)
                            .light(LightCoordsUtil.FULL_BRIGHT);
        inner =
                instancerProvider()
                        .instancer(SourceFloatTintInstance.TYPE, parts.innerModel())
                        .createInstance()
                        .color(.75F, .75F, .75F, 1)
                        .light(LightCoordsUtil.FULL_BRIGHT);
        outer =
                instancerProvider()
                        .instancer(SourceFloatTintInstance.TYPE, parts.outerModel())
                        .createInstance()
                        .color(.75F, .75F, .75F, 1)
                        .light(LightCoordsUtil.FULL_BRIGHT);
        beams =
                instancerProvider()
                        .instancer(SourceFloatTintInstance.TYPE, parts.beamModel())
                        .createInstance()
                        .light(LightCoordsUtil.FULL_BRIGHT);
        update();
    }

    private Matrix4f pose() {
        return new Matrix4f().translation(visualPos.getX(), visualPos.getY(), visualPos.getZ());
    }

    private void update() {
        for (int i = 0; i < 3; i++)
            lenses[i].setTransform(pose().mul(DebugBlackholeMeshes.lensPose(i))).setChanged();
        inner.setTransform(pose().mul(DebugBlackholeMeshes.diskPose(false))).setChanged();
        outer.setTransform(pose().mul(DebugBlackholeMeshes.diskPose(true))).setChanged();
        beams.setTransform(pose().translate(.5F, .5F, .5F)).setChanged();
    }

    @Override
    public void frame(Context context) {
        update();
    }

    @Override
    protected AABB getRenderBoundingBox() {
        return new AABB(pos).inflate(12);
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {}

    @Override
    protected void _delete() {
        for (var lens : lenses) lens.delete();
        inner.delete();
        outer.delete();
        beams.delete();
    }
}
