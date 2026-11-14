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

import com.hbm.client.render.DoorFrame;
import com.hbm.client.render.DoorState;
import com.hbm.client.render.flywheel.LightBounds;
import com.hbm.client.render.flywheel.MeshPart;
import com.hbm.util.Facing;
import com.leafia.blockentity.ReactorDoorBlockEntity;
import com.leafia.client.render.ReactorDoor;
import com.leafia.client.render.ReactorDoorMeshes;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.material.CardinalLightingMode;
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.material.CutoutShaders;
import dev.engine_room.flywheel.lib.material.LightShaders;
import dev.engine_room.flywheel.lib.material.Materials;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import dev.engine_room.flywheel.lib.visual.AbstractBoundedBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.function.Consumer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class ReactorDoorVisual
        extends AbstractBoundedBlockEntityVisual<ReactorDoorBlockEntity>
        implements ShaderLightVisual, CulledDynamicVisual {
    private static final RendererReloadCache<Identifier, Model[]> MODELS =
            new RendererReloadCache<>(
                    texture -> {
                        var mesh = ReactorDoorMeshes.mesh();
                        var material =
                                SimpleMaterial.builderOf(Materials.CUTOUT)
                                        .texture(texture)
                                        .mipmap(false)
                                        .backfaceCulling(true)
                                        .light(LightShaders.SMOOTH)
                                        .ambientOcclusion(false)
                                        .cardinalLightingMode(CardinalLightingMode.CHUNK)
                                        .transparency(Transparency.OPAQUE)
                                        .cutout(CutoutShaders.ONE_TENTH)
                                        .build();
                        return new Model[] {
                            MeshPart.obj(
                                            mesh.groups[mesh.partId("Door")],
                                            mesh.smoothing(),
                                            material)
                                    .model(),
                            MeshPart.obj(
                                            mesh.groups[mesh.partId("Handle")],
                                            mesh.smoothing(),
                                            material)
                                    .model()
                        };
                    });
    private final DoorState door = new DoorState();
    private final TransformedInstance[] parts;
    private final Matrix4f base = new Matrix4f(), pose = new Matrix4f();
    private final AABB extent;
    private @Nullable AABB lastLightBounds;

    public ReactorDoorVisual(
            VisualizationContext context, ReactorDoorBlockEntity entity, float partialTick) {
        super(context, entity, partialTick);
        var models =
                MODELS.get(ReactorDoor.KIND.getRenderDefinition().getSkin(entity.getSkinIndex()));
        parts = new TransformedInstance[models.length];
        for (int i = 0; i < models.length; i++)
            parts[i] =
                    instancerProvider()
                            .instancer(InstanceTypes.TRANSFORMED, models[i])
                            .createInstance();
        base.translation(.5F, 0, .5F).rotateY(Facing.yaw(entity.getFacing(), 90) * Mth.DEG_TO_RAD);
        float[] reach = ReactorDoor.KIND.getRenderDefinition().getExtent();
        extent =
                new AABB(
                                pos.getX() + .5 - reach[2],
                                pos.getY() + reach[0],
                                pos.getZ() + .5 - reach[2],
                                pos.getX() + .5 + reach[2],
                                pos.getY() + reach[1],
                                pos.getZ() + .5 + reach[2])
                        .inflate(.5);
        pose(partialTick);
    }

    @Override
    public void beforeFrame() {
        lastLightBounds =
                LightBounds.sections(lightSections, getRenderBoundingBox(), lastLightBounds);
    }

    @Override
    public void frame(Context context) {
        pose(context.partialTick());
    }

    private void pose(float partialTick) {
        door.sample(blockEntity, partialTick);
        DoorFrame frame = door.emit();
        for (int i = 0; i < parts.length; i++)
            parts[i].setTransform(
                            pose.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ())
                                    .mul(base)
                                    .mul(frame.get(i).drawPose()))
                    .light(0)
                    .setChanged();
    }

    @Override
    protected AABB getRenderBoundingBox() {
        return extent;
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> collector) {
        for (var part : parts) collector.accept(part);
    }

    @Override
    protected void _delete() {
        for (var part : parts) part.delete();
    }
}
