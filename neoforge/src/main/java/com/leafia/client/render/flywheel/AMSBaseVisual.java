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

import com.hbm.util.GameTime;
import com.leafia.blockentity.machine.ams.AMSBaseBlockEntity;
import com.leafia.blockentity.machine.ams.AMSPhysics;
import com.leafia.client.render.AMSBaseRenderer;
import com.leafia.client.render.AMSMeshes;
import com.leafia.client.render.AMSPoses;
import com.leafia.client.render.SourceFloatTintInstance;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.visual.AbstractBoundedBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.function.Consumer;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public final class AMSBaseVisual extends AbstractBoundedBlockEntityVisual<AMSBaseBlockEntity>
        implements CulledDynamicVisual {
    private final SourceFloatTintInstance[] spheres = new SourceFloatTintInstance[7];
    private final Matrix4f heading = new Matrix4f(), world = new Matrix4f();
    private final Matrix4f[] local = new Matrix4f[7];
    private boolean shown;
    private int rotation = Integer.MIN_VALUE, lastColor = -1;
    private float lastScale = Float.NaN;

    public AMSBaseVisual(VisualizationContext context, AMSBaseBlockEntity base, float partial) {
        super(context, base, partial);
        for (int index = 0; index < 7; index++) {
            local[index] = new Matrix4f();
            spheres[index] =
                    instancerProvider()
                            .instancer(SourceFloatTintInstance.TYPE, AMSMeshes.sphere(index))
                            .createInstance();
            spheres[index].setVisible(false);
        }
        writeFrame();
    }

    private void writeFrame() {
        boolean active = blockEntity.color > -1;
        if (!active) {
            if (shown) {
                for (var instance : spheres) instance.setVisible(false);
                shown = false;
            }
            return;
        }
        long millis = GameTime.now();
        int nextRotation = AMSPoses.rotation(millis), color = blockEntity.color;
        float scale =
                (float)
                        AMSPhysics.coreScale(
                                blockEntity.tanks[2].getFill(), blockEntity.tanks[3].getFill());
        if (shown && rotation == nextRotation && lastColor == color && lastScale == scale) return;
        rotation = nextRotation;
        lastColor = color;
        lastScale = scale;
        AMSPoses.sphereFrames(heading, local, millis, scale);
        for (int index = 0; index < 7; index++) {
            float red = index == 0 ? 32 / 255F : (color >> 16 & 255) / 255F,
                    green = index == 0 ? 32 / 255F : (color >> 8 & 255) / 255F,
                    blue = index == 0 ? 64 / 255F : (color & 255) / 255F;
            spheres[index]
                    .setTransform(
                            world.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ())
                                    .mul(local[index]))
                    .color(red, green, blue, 1)
                    .light(0)
                    .setChanged();
        }
        if (!shown) {
            for (var instance : spheres) instance.setVisible(true);
            shown = true;
        }
    }

    @Override
    public void frame(Context context) {
        writeFrame();
    }

    @Override
    protected AABB getRenderBoundingBox() {
        return AMSBaseRenderer.bounds(blockEntity);
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> collector) {}

    @Override
    protected void _delete() {
        for (var instance : spheres) instance.delete();
    }
}
