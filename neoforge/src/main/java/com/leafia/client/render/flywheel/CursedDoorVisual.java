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
import com.leafia.blockentity.CursedDoorBlockEntity;
import com.leafia.client.render.CrimsonDoorMeshes;
import com.leafia.client.render.CrimsonDoors;
import com.leafia.client.render.CursedDoorRenderTypes;
import com.leafia.client.render.SourceFloatTintInstance;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.material.CardinalLightingMode;
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.material.WriteMask;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.ClipTransformedInstance;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.material.CutoutShaders;
import dev.engine_room.flywheel.lib.material.LightShaders;
import dev.engine_room.flywheel.lib.material.Materials;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import dev.engine_room.flywheel.lib.visual.AbstractBoundedBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.function.Consumer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class CursedDoorVisual extends AbstractBoundedBlockEntityVisual<CursedDoorBlockEntity>
        implements ShaderLightVisual, CulledDynamicVisual {
    private record Models(Model left, Model right, Model lamp) {}

    private static final RendererReloadCache<Boolean, Models> MODELS =
            new RendererReloadCache<>(
                    large -> {
                        var mesh = CrimsonDoorMeshes.mesh(large);
                        var leaf =
                                SimpleMaterial.builderOf(Materials.CUTOUT_CLIP_SLAB)
                                        .texture(CrimsonDoors.TEXTURE)
                                        .mipmap(false)
                                        .backfaceCulling(true)
                                        .light(LightShaders.SMOOTH)
                                        .ambientOcclusion(false)
                                        .cardinalLightingMode(CardinalLightingMode.CHUNK)
                                        .transparency(Transparency.OPAQUE)
                                        .writeMask(WriteMask.COLOR_DEPTH)
                                        .build();
                        var lamp =
                                SimpleMaterial.builder()
                                        .texture(CrimsonDoorMeshes.SOLID)
                                        .mipmap(false)
                                        .backfaceCulling(true)
                                        .light(LightShaders.SMOOTH)
                                        .useLight(false)
                                        .useOverlay(false)
                                        .ambientOcclusion(false)
                                        .cardinalLightingMode(CardinalLightingMode.OFF)
                                        .cutout(CutoutShaders.ONE_TENTH)
                                        .build();
                        return new Models(
                                MeshPart.obj(
                                                mesh.groups[mesh.partId("DoorLeft")],
                                                mesh.smoothing(),
                                                leaf)
                                        .model(),
                                MeshPart.obj(
                                                mesh.groups[mesh.partId("DoorRight")],
                                                mesh.smoothing(),
                                                leaf)
                                        .model(),
                                MeshPart.obj(
                                                mesh.groups[mesh.partId("Light")],
                                                mesh.smoothing(),
                                                lamp)
                                        .model());
                    });
    private final DoorState door = new DoorState();
    private final ClipTransformedInstance[] leaves;
    private final SourceFloatTintInstance lamp;
    private final Matrix4f base = new Matrix4f(), pose = new Matrix4f();
    private final AABB extent;
    private byte lampState = Byte.MIN_VALUE;
    private @Nullable AABB lastLightBounds;

    public CursedDoorVisual(
            VisualizationContext context, CursedDoorBlockEntity entity, float partialTick) {
        super(context, entity, partialTick);
        var models = MODELS.get(CrimsonDoors.of(entity.getDoorType()).large);
        leaves = new ClipTransformedInstance[] {create(models.left()), create(models.right())};
        lamp =
                instancerProvider()
                        .instancer(SourceFloatTintInstance.TYPE, models.lamp())
                        .createInstance();
        base.translation(.5F, 0, .5F).rotateY(Facing.yaw(entity.getFacing(), 90) * Mth.DEG_TO_RAD);
        float[] reach = entity.getDoorType().getRenderDefinition().getExtent();
        extent =
                new AABB(
                                pos.getX() + .5 - reach[2],
                                pos.getY() + reach[0],
                                pos.getZ() + .5 - reach[2],
                                pos.getX() + .5 + reach[2],
                                pos.getY() + reach[1],
                                pos.getZ() + .5 + reach[2])
                        .inflate(.5);
        lamp.setTransform(
                        pose.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ())
                                .mul(base))
                .light(0)
                .setChanged();
        pose(partialTick);
    }

    private ClipTransformedInstance create(Model model) {
        return instancerProvider()
                .instancer(InstanceTypes.CLIP_TRANSFORMED, model)
                .createInstance();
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
        for (int i = 0; i < leaves.length; i++) {
            DoorFrame.Part part = frame.get(i);
            leaves[i]
                    .setTransform(
                            pose.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ())
                                    .mul(base)
                                    .mul(part.pose))
                    .light(0);
            leaves[i]
                    .setSlide(part.slide.x, part.slide.y, part.slide.z)
                    .setPlane(part.plane.x, part.plane.y, part.plane.z, part.plane.w)
                    .setChanged();
        }
        if (lampState != blockEntity.phase) {
            lampState = blockEntity.phase;
            float[] color = CursedDoorRenderTypes.color(lampState);
            lamp.color(color[0], color[1], color[2], 1).setChanged();
        }
    }

    @Override
    protected AABB getRenderBoundingBox() {
        return extent;
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> collector) {
        for (var leaf : leaves) collector.accept(leaf);
    }

    @Override
    protected void _delete() {
        for (var leaf : leaves) leaf.delete();
        lamp.delete();
    }
}
