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

import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.client.render.flywheel.LightBounds;
import com.leafia.blockentity.machine.CoolantHeatexBlockEntity;
import com.leafia.client.render.CoolantHeatexMeshes;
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

public final class CoolantHeatexVisual
        extends AbstractBoundedBlockEntityVisual<CoolantHeatexBlockEntity>
        implements ShaderLightVisual, CulledDynamicVisual {
    private final TransformedInstance fan1, fan2;
    private final Matrix4f base, local = new Matrix4f(), world = new Matrix4f();
    private final AABB bodyBounds;
    private float lastRotation = Float.NaN;

    public CoolantHeatexVisual(
            VisualizationContext context, CoolantHeatexBlockEntity entity, float partial) {
        super(context, entity, partial);
        var parts = CoolantHeatexMeshes.parts();
        fan1 =
                instancerProvider()
                        .instancer(InstanceTypes.TRANSFORMED, parts.fan1Model())
                        .createInstance();
        fan2 =
                instancerProvider()
                        .instancer(InstanceTypes.TRANSFORMED, parts.fan2Model())
                        .createInstance();
        base = CoolantHeatexMeshes.base(blockState.getValue(MultiblockCoreBlock.FACING));
        bodyBounds = LightBounds.of(parts.mesh(), "Condenser", base, pos);
        writeFrame(partial);
    }

    @Override
    public void frame(Context context) {
        writeFrame(context.partialTick());
    }

    public void writeFrame(float partial) {
        float rotation = Mth.lerp(partial, blockEntity.lastSpin, blockEntity.spin);
        if (rotation == lastRotation) return;
        write(fan1, CoolantHeatexMeshes.fan(local.set(base), rotation));
        write(fan2, CoolantHeatexMeshes.fan(local.set(base), -rotation));
        lastRotation = rotation;
    }

    private void write(TransformedInstance instance, Matrix4f pose) {
        instance.setTransform(
                        world.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ())
                                .mul(pose))
                .light(0)
                .setChanged();
    }

    @Override
    protected AABB getRenderBoundingBox() {
        return bodyBounds.minmax(
                new AABB(
                                pos.getX() - 3,
                                pos.getY(),
                                pos.getZ() - 3,
                                pos.getX() + 4,
                                pos.getY() + 3,
                                pos.getZ() + 4)
                        .inflate(1));
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        consumer.accept(fan1);
        consumer.accept(fan2);
    }

    @Override
    protected void _delete() {
        fan1.delete();
        fan2.delete();
    }
}
