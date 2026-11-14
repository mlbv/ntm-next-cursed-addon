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
import com.leafia.client.render.DfcShrapnelMeshes;
import com.leafia.client.render.DfcShrapnelRenderer;
import com.leafia.entity.effect.AbsorberShrapnelEntity;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.*;
import org.joml.*;

public final class DfcShrapnelVisual extends HbmDynamicEntityVisual<AbsorberShrapnelEntity> {
    private final TransformedInstance part;
    private final Vector3f position = new Vector3f();
    private final Matrix4f pose = new Matrix4f();

    public DfcShrapnelVisual(
            VisualizationContext context, AbsorberShrapnelEntity entity, float partial) {
        super(context, entity, partial);
        part =
                instancerProvider()
                        .instancer(
                                InstanceTypes.TRANSFORMED,
                                DfcShrapnelMeshes.MODELS.get(entity.kind()))
                        .createInstance();
        updatePose(partial);
    }

    @Override
    protected void frame(Context context) {
        updatePose(context.partialTick());
    }

    private void updatePose(float partial) {
        getVisualPosition(partial, position);
        pose.translation(position).mul(DfcShrapnelRenderer.pose(entity, partial));
        part.setTransform(pose).light(computePackedLight(partial)).setChanged();
    }

    @Override
    protected void _delete() {
        part.delete();
    }
}
