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
import com.leafia.blockentity.network.SPKCableBlockEntity;
import com.leafia.client.render.SPKBeamVisual;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.visual.AbstractDynamicExtentBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public final class SPKCableVisual
        extends AbstractDynamicExtentBlockEntityVisual<SPKCableBlockEntity>
        implements CulledDynamicVisual {
    private final VisualizationContext context;
    private final List<SPKBeamVisual> beams = new ArrayList<>();
    private final Matrix4f base = new Matrix4f();
    private SPKCableBlockEntity.Frame previous;

    public SPKCableVisual(
            VisualizationContext context, SPKCableBlockEntity entity, float partialTick) {
        super(context, entity, partialTick);
        this.context = context;
    }

    @Override
    public void frame(Context context) {
        var frame = blockEntity.frame();
        int index = 0;
        for (var beam : frame.beams()) {
            if (index == beams.size()) beams.add(new SPKBeamVisual(this.context));
            var direction = beam.direction();
            double distance = Math.sqrt(blockEntity.getBlockPos().distSqr(beam.target()));
            double length = distance - 3 / 16D * (beam.terminal() ? 1 : 2);
            base.translation(
                    visualPos.getX() + .5F + direction.getStepX() * 3 / 16F,
                    visualPos.getY() + .5F + direction.getStepY() * 3 / 16F,
                    visualPos.getZ() + .5F + direction.getStepZ() * 3 / 16F);
            beams.get(index++)
                    .update(
                            base,
                            direction,
                            length,
                            (int) (distance * 5),
                            (int) (GameTime.ticks() % 1000));
        }
        for (int unused = index; unused < beams.size(); unused++) beams.get(unused).hide();
    }

    @Override
    public void beforeFrame() {
        var frame = blockEntity.frame();
        if (frame != previous) {
            previous = frame;
            refreshVisibleBounds();
        }
    }

    @Override
    protected AABB getRenderBoundingBox() {
        return blockEntity.frame().bounds();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {}

    @Override
    protected void _delete() {
        for (SPKBeamVisual beam : beams) beam.delete();
        beams.clear();
    }
}
