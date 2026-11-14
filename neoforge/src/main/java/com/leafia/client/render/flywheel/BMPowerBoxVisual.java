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
import com.leafia.blockentity.machine.BMPowerBoxBlockEntity;
import com.leafia.blocks.machine.BMPowerBoxBlock;
import com.leafia.client.render.BMPowerBoxPoses;
import com.leafia.client.render.BMPowerBoxRenderer;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import dev.engine_room.flywheel.lib.visual.AbstractBoundedBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.function.Consumer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class BMPowerBoxVisual extends AbstractBoundedBlockEntityVisual<BMPowerBoxBlockEntity>
        implements ShaderLightVisual, CulledDynamicVisual {
    private static final RendererReloadCache<Identifier, MeshPart> PARTS =
            new RendererReloadCache<>(
                    id -> {
                        var mesh = Meshes.load(id);
                        return MeshPart.obj(
                                mesh.groups[mesh.partId("lever")],
                                mesh.smoothing(),
                                MeshPart.litCutout(BMPowerBoxRenderer.TEXTURE));
                    });
    private final TransformedInstance lever;
    private final Matrix4f local = new Matrix4f();
    private final Matrix4f world = new Matrix4f();
    private float lastAngle = Float.NaN;
    private @Nullable AABB lastLightBounds;

    public BMPowerBoxVisual(
            VisualizationContext context, BMPowerBoxBlockEntity box, float partialTick) {
        super(context, box, partialTick);
        lever =
                instancerProvider()
                        .instancer(
                                InstanceTypes.TRANSFORMED,
                                PARTS.get(BMPowerBoxRenderer.MESH).model())
                        .createInstance();
        update();
    }

    private void update() {
        float angle = BMPowerBoxPoses.angle(blockEntity);
        if (Float.compare(angle, lastAngle) == 0) return;
        lastAngle = angle;
        BMPowerBoxPoses.lever(
                local, blockEntity.getBlockState().getValue(BMPowerBoxBlock.FACING), angle);
        world.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ()).mul(local);
        lever.setVisible(true);
        lever.setTransform(world).light(0).setChanged();
    }

    @Override
    public void frame(Context context) {
        update();
    }

    @Override
    public void beforeFrame() {
        lastLightBounds =
                LightBounds.sections(
                        lightSections, getRenderBoundingBox().inflate(1), lastLightBounds);
    }

    @Override
    protected AABB getRenderBoundingBox() {
        return new AABB(pos);
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> collector) {
        collector.accept(lever);
    }

    @Override
    protected void _delete() {
        lever.delete();
    }
}
