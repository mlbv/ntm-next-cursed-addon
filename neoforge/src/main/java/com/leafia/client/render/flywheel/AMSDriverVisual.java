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
import com.leafia.blockentity.machine.ams.AMSDriverBlockEntity;
import com.leafia.blocks.machine.ams.AMSBlock;
import com.leafia.client.render.AMSDriverRenderer;
import com.leafia.client.render.AMSMeshes;
import com.leafia.client.render.AMSPoses;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.visual.AbstractBoundedBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.Random;
import java.util.function.Consumer;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public final class AMSDriverVisual extends AbstractBoundedBlockEntityVisual<AMSDriverBlockEntity>
        implements CulledDynamicVisual {
    private final TransformedInstance[] beams;
    private final Matrix4f local = new Matrix4f(), world = new Matrix4f();
    private final Random random = new Random(0);
    private final double[] points = new double[14];
    private long tick = Long.MIN_VALUE;
    private int visibility = -1;

    public AMSDriverVisual(
            VisualizationContext context, AMSDriverBlockEntity driver, float partial) {
        super(context, driver, partial);
        beams = new TransformedInstance[driver.emitter ? 23 : 2];
        for (int index = 0; index < beams.length; index++) {
            var model = driver.emitter ? AMSMeshes.emitter(index >= 21) : AMSMeshes.stabilizer();
            beams[index] =
                    instancerProvider()
                            .instancer(InstanceTypes.TRANSFORMED, model)
                            .createInstance();
            beams[index].setVisible(false);
        }
        if (driver.emitter)
            for (int layer = 1; layer <= 2; layer++) {
                AMSPoses.emitterStraight(local, .04F * layer);
                write(20 + layer);
            }
        else
            for (int layer = 0; layer < 2; layer++) {
                AMSPoses.stabilizer(
                        local,
                        driver.getBlockState().getValue(AMSBlock.FACING),
                        layer == 0 ? .12F : .24F);
                write(layer);
            }
        writeFrame();
    }

    private void writeFrame() {
        boolean active = !blockEntity.locked && blockEntity.linkedBase() != null,
                working = blockEntity.efficiency > 0;
        if (active && working && blockEntity.emitter) {
            long now = GameTime.ticks();
            if (tick != now) {
                tick = now;
                AMSPoses.noise(
                        random,
                        points,
                        AMSPoses.frameSeed(blockEntity.getBlockPos().asLong(), now));
                for (int segment = 0; segment < 7; segment++)
                    for (int layer = 1; layer <= 3; layer++) {
                        AMSPoses.emitter(local, segment, .04F * layer, points);
                        write(segment * 3 + layer - 1);
                    }
            }
        }
        int next = active ? (working ? 2 : 1) : 0;
        if (visibility != next) {
            visibility = next;
            for (int index = 0; index < beams.length; index++)
                beams[index].setVisible(
                        active
                                && (blockEntity.emitter
                                        ? index >= 21 || working
                                        : index == 0 || working));
        }
    }

    private void write(int index) {
        beams[index]
                .setTransform(
                        world.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ())
                                .mul(local))
                .light(0)
                .setChanged();
    }

    @Override
    public void frame(Context context) {
        writeFrame();
    }

    @Override
    protected AABB getRenderBoundingBox() {
        return AMSDriverRenderer.bounds(blockEntity);
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> collector) {}

    @Override
    protected void _delete() {
        for (var instance : beams) instance.delete();
    }
}
