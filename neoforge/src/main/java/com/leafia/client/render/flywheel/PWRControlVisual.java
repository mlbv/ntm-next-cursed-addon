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

import com.hbm.client.model.Meshes;
import com.hbm.client.render.flywheel.LightBounds;
import com.hbm.client.render.flywheel.MeshPart;
import com.leafia.blockentity.machine.pwr.PWRControlBlockEntity;
import com.leafia.blocks.machine.pwr.PWRColumnBlock;
import com.leafia.client.PWRControlPoses;
import com.leafia.client.render.PWRControlRenderer;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import dev.engine_room.flywheel.lib.visual.AbstractDynamicExtentBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.function.Consumer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class PWRControlVisual
        extends AbstractDynamicExtentBlockEntityVisual<PWRControlBlockEntity>
        implements ShaderLightVisual, CulledDynamicVisual {
    private record Parts(MeshPart side, MeshPart end, MeshPart top, MeshPart bottom) {}

    private static final RendererReloadCache<Boolean, Parts> PARTS =
            new RendererReloadCache<>(
                    modern -> {
                        Identifier meshId =
                                modern
                                        ? PWRControlRenderer.MODERN_MESH
                                        : PWRControlRenderer.CLASSIC_MESH;
                        var mesh = Meshes.load(meshId);
                        var side =
                                SimpleMaterial.builderOf(
                                                MeshPart.litCutout(
                                                        modern
                                                                ? PWRControlRenderer.MODERN_SIDE
                                                                : PWRControlRenderer.CLASSIC_SIDE))
                                        .backfaceCulling(false)
                                        .build();
                        var top =
                                SimpleMaterial.builderOf(
                                                MeshPart.litCutout(
                                                        modern
                                                                ? PWRControlRenderer.MODERN_TOP
                                                                : PWRControlRenderer.CLASSIC_TOP))
                                        .backfaceCulling(false)
                                        .build();
                        return new Parts(
                                MeshPart.obj(
                                        mesh.groups[mesh.partId("RodsSide")],
                                        mesh.smoothing(),
                                        side),
                                MeshPart.obj(
                                        mesh.groups[mesh.partId("RodsEnd")],
                                        mesh.smoothing(),
                                        modern ? top : side),
                                MeshPart.obj(
                                        mesh.groups[mesh.partId("RodsEndTop")],
                                        mesh.smoothing(),
                                        top),
                                MeshPart.obj(
                                        mesh.groups[mesh.partId("RodsEndBtm")],
                                        mesh.smoothing(),
                                        top));
                    });
    private final Parts parts;
    private TransformedInstance[] sides = new TransformedInstance[0],
            ends = new TransformedInstance[0];
    private @Nullable TransformedInstance top, bottom;
    private final Matrix4f pose = new Matrix4f();
    private boolean active, previousActive, extentActive;
    private final boolean modern;
    private int extentHeight = -1;
    private double extentPosition = Double.NaN;
    private int height = 1, previousHeight = -1, previousX, previousY, previousZ;
    private double position, previousPosition = Double.NaN;
    private @Nullable AABB extent, lastLightBounds;

    public PWRControlVisual(
            VisualizationContext context, PWRControlBlockEntity entity, float partial) {
        super(context, entity, partial);
        modern = ((PWRColumnBlock) entity.getBlockState().getBlock()).modern;
        parts = PARTS.get(modern);
        capture();
        update();
    }

    private TransformedInstance create(MeshPart part) {
        return instancerProvider()
                .instancer(InstanceTypes.TRANSFORMED, part.model())
                .createInstance();
    }

    private void capture() {
        var state = blockEntity.getBlockState();
        active = !state.getValue(PWRColumnBlock.STACKED);
        height = blockEntity.height();
        position = blockEntity.pwrControlPosition();
        if (active != extentActive || height != extentHeight || position != extentPosition) {
            extent =
                    PWRControlPoses.bounds(
                            blockEntity.getBlockPos(),
                            active ? height : 1,
                            active ? position : 0,
                            modern);
            extentActive = active;
            extentHeight = height;
            extentPosition = position;
            refreshVisibleBounds();
        }
    }

    private void resize(int count) {
        for (var instance : sides) instance.delete();
        for (var instance : ends) instance.delete();
        sides = new TransformedInstance[count];
        ends = new TransformedInstance[count];
        for (int cell = 0; cell < count; cell++) {
            sides[cell] = create(parts.side);
            ends[cell] = create(parts.end);
        }
        if (top == null) {
            top = create(parts.top);
            bottom = create(parts.bottom);
        }
    }

    private void update() {
        int x = visualPos.getX(), y = visualPos.getY(), z = visualPos.getZ();
        if (active == previousActive
                && height == previousHeight
                && position == previousPosition
                && x == previousX
                && y == previousY
                && z == previousZ) return;
        if (active && sides.length != height) resize(height);
        if (active) {
            double displacement = position * height;
            pose.translation(x + .5F, y, z + .5F).translate(0, (float) displacement, 0);
            for (int cell = 0; cell < height; cell++) {
                sides[cell].setVisible(true);
                sides[cell].setTransform(pose).light(0).setChanged();
                ends[cell].setVisible(PWRControlPoses.endVisible(displacement, cell));
                ends[cell].setTransform(pose).light(0).setChanged();
                if (cell == 0) {
                    top.setVisible(true);
                    top.setTransform(pose).light(0).setChanged();
                }
                if (cell == height - 1) {
                    bottom.setVisible(true);
                    bottom.setTransform(pose).light(0).setChanged();
                }
                pose.translate(0, -1, 0);
            }
        } else {
            for (var instance : sides) instance.setVisible(false);
            for (var instance : ends) instance.setVisible(false);
            if (top != null) {
                top.setVisible(false);
                bottom.setVisible(false);
            }
        }
        previousActive = active;
        previousHeight = height;
        previousPosition = position;
        previousX = x;
        previousY = y;
        previousZ = z;
    }

    @Override
    public void beforeFrame() {
        capture();
        lastLightBounds = LightBounds.sections(lightSections, extent.inflate(1), lastLightBounds);
    }

    @Override
    public void frame(Context context) {
        update();
    }

    @Override
    protected AABB getRenderBoundingBox() {
        return extent == null
                ? PWRControlPoses.bounds(blockEntity.getBlockPos(), 1, 0, modern)
                : extent;
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> collector) {
        for (var instance : sides) collector.accept(instance);
        for (var instance : ends) collector.accept(instance);
        if (top != null) {
            collector.accept(top);
            collector.accept(bottom);
        }
    }

    @Override
    protected void _delete() {
        for (var instance : sides) instance.delete();
        for (var instance : ends) instance.delete();
        if (top != null) {
            top.delete();
            bottom.delete();
        }
    }
}
