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

import com.hbm.client.render.flywheel.HbmDynamicEntityVisual;
import com.hbm.client.render.flywheel.LightBounds;
import com.leafia.client.render.ElevatorFrame;
import com.leafia.client.render.ElevatorInstances;
import dev.engine_room.flywheel.api.visual.SectionTrackedVisual.SectionCollector;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import java.util.function.BiFunction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

public final class ElevatorEntityVisual<T extends Entity> extends HbmDynamicEntityVisual<T>
        implements ShaderLightVisual {
    private final BiFunction<T, Float, ElevatorFrame> capture;
    private final ElevatorInstances parts;
    private final Matrix4f world = new Matrix4f();
    private final Vector3f position = new Vector3f();
    private @Nullable SectionCollector sections;
    private @Nullable AABB lastLight, bounds;

    public ElevatorEntityVisual(
            VisualizationContext context,
            T entity,
            float partial,
            BiFunction<T, Float, ElevatorFrame> capture) {
        super(context, entity, partial);
        this.capture = capture;
        parts = new ElevatorInstances(instancerProvider());
        write(partial);
    }

    @Override
    public void setSectionCollector(SectionCollector collector) {
        sections = collector;
        lastLight = null;
        write(1);
    }

    @Override
    public boolean isVisible(FrustumIntersection frustum) {
        if (isFirstPersonCameraEntity()) return false;
        var frame = capture.apply(entity, 1F);
        getVisualPosition(1, position);
        var origin = renderOrigin();
        var current =
                parts.bounds(frame, world.translation(position))
                        .move(origin.getX(), origin.getY(), origin.getZ());
        return visible(frustum, current, origin)
                || bounds != null && visible(frustum, bounds, origin);
    }

    private static boolean visible(FrustumIntersection frustum, AABB box, Vec3i origin) {
        return frustum.testAab(
                (float) (box.minX - origin.getX()),
                (float) (box.minY - origin.getY()),
                (float) (box.minZ - origin.getZ()),
                (float) (box.maxX - origin.getX()),
                (float) (box.maxY - origin.getY()),
                (float) (box.maxZ - origin.getZ()));
    }

    @Override
    protected void frame(Context context) {
        write(context.partialTick());
    }

    private void write(float partial) {
        var frame = capture.apply(entity, partial);
        getVisualPosition(partial, position);
        parts.write(frame, world.translation(position), 0);
        var origin = renderOrigin();
        bounds = parts.bounds(frame, world).move(origin.getX(), origin.getY(), origin.getZ());
        lastLight = LightBounds.sections(sections, bounds.inflate(1), lastLight);
    }

    @Override
    protected void _delete() {
        parts.delete();
    }
}
