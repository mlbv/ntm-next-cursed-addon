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

import com.leafia.blockentity.machine.SolBlasterBlockEntity;
import com.leafia.blocks.machine.SolBlasterBlock;
import com.leafia.client.render.SolBlasterMeshes;
import com.leafia.client.render.SolBlasterMotion;
import com.leafia.client.render.SourceFloatTintInstance;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.visual.AbstractBoundedBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.function.Consumer;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public final class SolBlasterVisual extends AbstractBoundedBlockEntityVisual<SolBlasterBlockEntity>
        implements ShaderLightVisual, CulledDynamicVisual {
    private final TransformedInstance[] moving = new TransformedInstance[7];
    private final SourceFloatTintInstance[] material = new SourceFloatTintInstance[6];
    private final Matrix4f base, world = new Matrix4f();
    private float lastRatio = Float.NaN;
    private int lastCharges = -1;

    public SolBlasterVisual(
            VisualizationContext context, SolBlasterBlockEntity entity, float partial) {
        super(context, entity, partial);
        var parts = SolBlasterMeshes.parts();
        base =
                SolBlasterMotion.body(
                        new Matrix4f(), entity.getBlockState().getValue(SolBlasterBlock.FACING));
        for (int i = 0; i < 3; i++)
            moving[i] =
                    instancerProvider()
                            .instancer(InstanceTypes.TRANSFORMED, parts.models()[i])
                            .createInstance();
        for (int i = 0; i < 6; i++)
            material[i] =
                    instancerProvider()
                            .instancer(SourceFloatTintInstance.TYPE, parts.models()[i + 3])
                            .createInstance();
        for (int i = 0; i < 4; i++)
            moving[i + 3] =
                    instancerProvider()
                            .instancer(InstanceTypes.TRANSFORMED, parts.models()[i + 9])
                            .createInstance();
        writeFrame(partial);
    }

    @Override
    public void frame(Context context) {
        writeFrame(context.partialTick());
    }

    private void writeFrame(float partial) {
        long frames = blockEntity.doorFrames();
        float ratio = SolBlasterMotion.ratio((int) frames, (int) (frames >>> 32), partial);
        int charges = blockEntity.chargeMask();
        if (ratio != lastRatio) {
            Matrix4f door = SolBlasterMotion.door(new Matrix4f(base), ratio),
                    handle = SolBlasterMotion.handle(new Matrix4f(door), ratio);
            for (int i = 0; i < 3; i++)
                moving[i]
                        .setTransform(
                                world.translation(
                                                visualPos.getX(),
                                                visualPos.getY(),
                                                visualPos.getZ())
                                        .mul(i == 2 ? handle : door))
                        .light(0)
                        .setChanged();
            lastRatio = ratio;
        }
        if (charges != lastCharges) {
            world.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ()).mul(base);
            for (int i = 0; i < 6; i++) {
                boolean visible = i < 2 || (charges & 1 << (i - 2)) != 0;
                material[i].setVisible(visible);
                if (visible)
                    material[i]
                            .setTransform(world)
                            .color(
                                    SolBlasterMotion.RED,
                                    SolBlasterMotion.GREEN,
                                    SolBlasterMotion.BLUE,
                                    1)
                            .light(0)
                            .setChanged();
            }
            for (int i = 0; i < 4; i++) {
                boolean visible = (charges & 1 << i) != 0;
                moving[i + 3].setVisible(visible);
                if (visible) moving[i + 3].setTransform(world).light(0).setChanged();
            }
            lastCharges = charges;
        }
    }

    @Override
    protected AABB getRenderBoundingBox() {
        return new AABB(pos).inflate(3, 0, 3).expandTowards(0, 5, 0);
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> output) {
        for (var instance : moving) output.accept(instance);
        for (var instance : material) output.accept(instance);
    }

    @Override
    protected void _delete() {
        for (var instance : moving) instance.delete();
        for (var instance : material) instance.delete();
    }
}
