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
import com.leafia.client.render.ElevatorBlockRenderer;
import com.leafia.client.render.ElevatorFrame;
import com.leafia.client.render.ElevatorInstances;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.visual.AbstractDynamicExtentBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class ElevatorBlockVisual<T extends BlockEntity>
        extends AbstractDynamicExtentBlockEntityVisual<T>
        implements ShaderLightVisual, CulledDynamicVisual {
    private final ElevatorInstances parts;
    private final Matrix4f world = new Matrix4f();
    private volatile @Nullable ElevatorFrame captured;
    private @Nullable AABB lastLight;
    private volatile boolean retired;

    public ElevatorBlockVisual(VisualizationContext context, T entity, float partial) {
        super(context, entity, partial);
        parts = new ElevatorInstances(instancerProvider());
        request(partial);
    }

    private void request(float partial) {
        Minecraft.getInstance()
                .execute(
                        () -> {
                            if (!retired)
                                captured = ElevatorBlockRenderer.capture(blockEntity, partial);
                        });
    }

    @Override
    public void beforeFrame() {
        request(1);
        var frame = captured;
        if (frame != null) {
            refreshVisibleBounds();
            lastLight =
                    LightBounds.sections(
                            lightSections, frame.bounds().move(pos).inflate(1), lastLight);
        }
    }

    @Override
    public void frame(Context context) {
        request(context.partialTick());
        var frame = captured;
        if (frame != null)
            parts.write(
                    frame,
                    world.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ()),
                    0);
    }

    @Override
    protected AABB getRenderBoundingBox() {
        var frame = captured;
        return frame == null ? new AABB(pos) : frame.bounds().move(pos);
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> output) {
        parts.collect(output);
    }

    @Override
    protected void _delete() {
        retired = true;
        parts.delete();
    }
}
