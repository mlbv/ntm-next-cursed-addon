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
import com.hbm.client.render.flywheel.MeshPart;
import com.leafia.blockentity.machine.WindTurbineBlockEntity;
import com.leafia.client.render.WindTurbineMeshes;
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

public final class WindTurbineVisual
        extends AbstractBoundedBlockEntityVisual<WindTurbineBlockEntity>
        implements ShaderLightVisual, CulledDynamicVisual {
    private static final RendererReloadCache<Identifier, MeshPart> BLADE =
            new RendererReloadCache<>(
                    id -> {
                        var parts = WindTurbineMeshes.parts();
                        return MeshPart.obj(
                                parts.model().groups[parts.blades()],
                                true,
                                MeshPart.litCutout(WindTurbineMeshes.TEXTURE));
                    });
    private final TransformedInstance blades;
    private final Matrix4f local = new Matrix4f(), world = new Matrix4f();
    private float previous = Float.NaN;
    private @Nullable AABB lastLightBounds;

    public WindTurbineVisual(
            VisualizationContext context, WindTurbineBlockEntity entity, float partial) {
        super(context, entity, partial);
        blades =
                instancerProvider()
                        .instancer(
                                InstanceTypes.TRANSFORMED,
                                BLADE.get(WindTurbineMeshes.MODEL).model())
                        .createInstance();
        writeFrame(partial);
    }

    private void writeFrame(float partial) {
        float angle = WindTurbineMeshes.angle(blockEntity, partial);
        if (Float.compare(angle, previous) == 0) return;
        previous = angle;
        WindTurbineMeshes.pose(local, angle);
        world.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ()).mul(local);
        blades.setTransform(world).light(0).setChanged();
    }

    @Override
    public void frame(Context context) {
        writeFrame(context.partialTick());
    }

    @Override
    public void beforeFrame() {
        lastLightBounds =
                LightBounds.sections(
                        lightSections, getRenderBoundingBox().inflate(1), lastLightBounds);
    }

    @Override
    protected AABB getRenderBoundingBox() {
        return WindTurbineMeshes.bounds(blockEntity);
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> collector) {
        collector.accept(blades);
    }

    @Override
    protected void _delete() {
        blades.delete();
    }
}
