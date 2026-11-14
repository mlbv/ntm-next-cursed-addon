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

import com.leafia.blockentity.FluorescentLightBlockEntity;
import com.leafia.blocks.generic.FluorescentLightBlock;
import com.leafia.client.render.FluorescentLightMeshes;
import com.leafia.client.render.SourceFloatTintInstance;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.visual.AbstractBoundedBlockEntityVisual;
import java.util.function.Consumer;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public final class FluorescentLightVisual
        extends AbstractBoundedBlockEntityVisual<FluorescentLightBlockEntity>
        implements ShaderLightVisual {
    private final SourceFloatTintInstance base;

    public FluorescentLightVisual(
            VisualizationContext context, FluorescentLightBlockEntity entity, float partial) {
        super(context, entity, partial);
        base =
                instancerProvider()
                        .instancer(
                                SourceFloatTintInstance.TYPE,
                                FluorescentLightMeshes.parts().baseModel())
                        .createInstance();
        var pose =
                new Matrix4f()
                        .translation(visualPos.getX(), visualPos.getY(), visualPos.getZ())
                        .mul(
                                FluorescentLightMeshes.pose(
                                        blockState.getValue(FluorescentLightBlock.FACING)));
        base.setTransform(pose)
                .color(
                        FluorescentLightMeshes.BASE_TINT,
                        FluorescentLightMeshes.BASE_TINT,
                        FluorescentLightMeshes.BASE_TINT,
                        1)
                .setChanged();
    }

    @Override
    protected AABB getRenderBoundingBox() {
        return new AABB(pos).inflate(1);
    }

    @Override
    protected void _delete() {
        base.delete();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        consumer.accept(base);
    }
}
