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

import com.hbm.api.fluidmk2.FluidPipeTintData;
import com.hbm.blocks.network.FluidPipeBlock;
import com.leafia.blockentity.network.DuctGaugeBlockEntity;
import com.leafia.blockentity.network.DuctValveBlockEntity;
import com.leafia.client.render.DuctEquipmentMeshes;
import com.leafia.client.render.DuctEquipmentPoses;
import com.leafia.client.render.DuctEquipmentRenderer;
import com.leafia.client.render.SourceFloatTintInstance;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.function.Consumer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.joml.Matrix4f;

public final class DuctEquipmentVisual<T extends BlockEntity> extends AbstractBlockEntityVisual<T>
        implements ShaderLightVisual, CulledDynamicVisual {
    private final SourceFloatTintInstance pipe;
    private final TransformedInstance moving;
    private final Matrix4f pose = new Matrix4f();

    public DuctEquipmentVisual(VisualizationContext context, T entity, float partial) {
        super(context, entity, partial);
        var parts = DuctEquipmentMeshes.parts(DuctEquipmentRenderer.kind(entity));
        pipe =
                instancerProvider()
                        .instancer(SourceFloatTintInstance.TYPE, parts.pipeModel())
                        .createInstance();
        moving =
                parts.moving() < 0
                        ? null
                        : instancerProvider()
                                .instancer(InstanceTypes.TRANSFORMED, parts.movingModel())
                                .createInstance();
        write(partial);
    }

    @Override
    public void frame(Context context) {
        write(context.partialTick());
    }

    private void write(float partial) {
        DuctEquipmentPoses.local(
                pose.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ()),
                blockEntity.getBlockState());
        int color =
                FluidPipeTintData.colorFor(FluidPipeBlock.pipeFluidAt(blockEntity.getLevel(), pos));
        pipe.setTransform(pose)
                .color(
                        DuctEquipmentPoses.channel(color >>> 16 & 255),
                        DuctEquipmentPoses.channel(color >>> 8 & 255),
                        DuctEquipmentPoses.channel(color & 255),
                        1)
                .light(0)
                .setChanged();
        if (moving != null) {
            float angle =
                    blockEntity instanceof DuctGaugeBlockEntity gauge
                            ? gauge.angle()
                            : DuctValveBlockEntity.angle(
                                    ((DuctValveBlockEntity) blockEntity).frame(), partial);
            pose.rotateZ((float) Math.toRadians(angle));
            moving.setTransform(pose).light(0).setChanged();
        }
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> output) {
        output.accept(pipe);
        if (moving != null) output.accept(moving);
    }

    @Override
    protected void _delete() {
        pipe.delete();
        if (moving != null) moving.delete();
    }
}
