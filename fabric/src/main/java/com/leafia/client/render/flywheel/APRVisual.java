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

import com.hbm.client.render.flywheel.LightBounds;
import com.leafia.blockentity.machine.apr.APRCoreBlockEntity;
import com.leafia.blockentity.machine.apr.APRFunnelPoses;
import com.leafia.client.render.APRMeshes;
import com.leafia.client.render.SourceFloatTintInstance;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.visual.AbstractDynamicExtentBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class APRVisual extends AbstractDynamicExtentBlockEntityVisual<APRCoreBlockEntity>
        implements ShaderLightVisual, CulledDynamicVisual {
    private final TransformedInstance[] funnels = new TransformedInstance[APRFunnelPoses.COUNT];
    private SourceFloatTintInstance[] preview = new SourceFloatTintInstance[0];
    private final Matrix4f[] local = new Matrix4f[APRFunnelPoses.COUNT];
    private final Matrix4f heading = new Matrix4f(), world = new Matrix4f();
    private int[] radii;
    private boolean assembled;
    private float angle = Float.NaN;
    private @Nullable AABB lastLightBounds;

    public APRVisual(VisualizationContext context, APRCoreBlockEntity core, float partial) {
        super(context, core, partial);
        for (int index = 0; index < funnels.length; index++) {
            local[index] = new Matrix4f();
            funnels[index] =
                    instancerProvider()
                            .instancer(InstanceTypes.TRANSFORMED, APRMeshes.funnel().model())
                            .createInstance();
        }
        writeFrame(partial);
    }

    private void writeFrame(float partial) {
        float next =
                APRFunnelPoses.angle(blockEntity.previousControl(), blockEntity.control(), partial);
        if (Float.compare(angle, next) != 0) {
            angle = next;
            APRFunnelPoses.write(
                    heading, local, blockEntity.previousControl(), blockEntity.control(), partial);
            for (int index = 0; index < funnels.length; index++)
                funnels[index]
                        .setTransform(
                                world.translation(
                                                visualPos.getX(),
                                                visualPos.getY(),
                                                visualPos.getZ())
                                        .mul(local[index]))
                        .light(0)
                        .setChanged();
        }
        if (radii != blockEntity.chamberRadii()) {
            radii = blockEntity.chamberRadii();
            for (var instance : preview) instance.delete();
            var cells = APRMeshes.previewCells(blockEntity);
            int count = 0;
            for (var group : cells) count += group.length;
            preview = new SourceFloatTintInstance[count];
            int index = 0;
            for (int role = 0; role < cells.length; role++)
                if (cells[role].length != 0) {
                    var instancer =
                            instancerProvider()
                                    .instancer(
                                            SourceFloatTintInstance.TYPE, APRMeshes.preview(role));
                    for (long packed : cells[role]) {
                        var cell = BlockPos.of(packed);
                        var instance = instancer.createInstance();
                        preview[index++] = instance;
                        instance.setTransform(
                                        world.translation(
                                                visualPos.getX() + cell.getX(),
                                                visualPos.getY() + cell.getY(),
                                                visualPos.getZ() + cell.getZ()))
                                .color(1, 1, 1, .75F)
                                .light(0)
                                .setChanged();
                        instance.setVisible(!blockEntity.assembled());
                    }
                }
            assembled = blockEntity.assembled();
            refreshVisibleBounds();
        }
        if (assembled != blockEntity.assembled()) {
            assembled = blockEntity.assembled();
            for (var instance : preview) instance.setVisible(!assembled);
        }
    }

    @Override
    public void frame(Context context) {
        writeFrame(context.partialTick());
    }

    @Override
    public void beforeFrame() {
        if (radii != blockEntity.chamberRadii()) refreshVisibleBounds();
        var position = blockEntity.getBlockPos();
        lastLightBounds =
                LightBounds.sections(
                        lightSections,
                        new AABB(
                                position.getX() - 3,
                                position.getY() - 1,
                                position.getZ() - 3,
                                position.getX() + 4,
                                position.getY() + 4,
                                position.getZ() + 4),
                        lastLightBounds);
    }

    @Override
    protected AABB getRenderBoundingBox() {
        return APRMeshes.bounds(blockEntity);
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> collector) {
        for (var instance : funnels) collector.accept(instance);
    }

    @Override
    protected void _delete() {
        for (var instance : funnels) instance.delete();
        for (var instance : preview) instance.delete();
    }
}
