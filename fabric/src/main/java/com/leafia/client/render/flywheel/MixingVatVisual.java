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

import com.hbm.inventory.fluid.NTMFluidProperties;
import com.leafia.blockentity.machine.lftr.MixingVatBlockEntity;
import com.leafia.blocks.machine.lftr.MixingVatBlock;
import com.leafia.client.render.MixingVatMeshes;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.visual.AbstractBoundedBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.function.Consumer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public final class MixingVatVisual extends AbstractBoundedBlockEntityVisual<MixingVatBlockEntity>
        implements ShaderLightVisual, CulledDynamicVisual {
    private final TransformedInstance spinner, fluid;
    private final Matrix4f base, local = new Matrix4f(), world = new Matrix4f();
    private float lastRotation = Float.NaN, lastLevel = Float.NaN;
    private int lastColor;

    public MixingVatVisual(
            VisualizationContext context, MixingVatBlockEntity entity, float partial) {
        super(context, entity, partial);
        var parts = MixingVatMeshes.parts();
        spinner =
                instancerProvider()
                        .instancer(InstanceTypes.TRANSFORMED, parts.spinnerModel())
                        .createInstance();
        fluid =
                instancerProvider()
                        .instancer(InstanceTypes.TRANSFORMED, parts.fluidModel())
                        .createInstance();
        base = MixingVatMeshes.base(entity.getBlockState().getValue(MixingVatBlock.FACING));
        writeFrame(partial);
    }

    @Override
    public void frame(Context context) {
        writeFrame(context.partialTick());
    }

    private void writeFrame(float partial) {
        float rotation = Mth.lerp(partial, blockEntity.previousRotation, blockEntity.mixerRotation);
        if (rotation != lastRotation) {
            MixingVatMeshes.spinner(local.set(base), rotation);
            write(spinner, local, -1);
            lastRotation = rotation;
        }
        float level =
                Math.max(
                        blockEntity.input.contents().amount()
                                / (float) blockEntity.input.capacity(),
                        blockEntity.output.contents().amount()
                                / (float) blockEntity.output.capacity());
        int color = NTMFluidProperties.get(blockEntity.inputType()).colorARGB();
        if (level != lastLevel || color != lastColor) {
            fluid.setVisible(level > 0);
            if (level > 0) {
                MixingVatMeshes.fluid(local.set(base), level);
                write(fluid, local, color);
            }
            lastLevel = level;
            lastColor = color;
        }
    }

    private void write(TransformedInstance instance, Matrix4f pose, int color) {
        instance.setTransform(
                        world.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ())
                                .mul(pose))
                .light(0)
                .colorArgb(color)
                .setChanged();
    }

    @Override
    protected AABB getRenderBoundingBox() {
        return new AABB(pos).inflate(2, 0, 2).expandTowards(0, 1, 0);
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        consumer.accept(spinner);
    }

    @Override
    protected void _delete() {
        spinner.delete();
        fluid.delete();
    }
}
