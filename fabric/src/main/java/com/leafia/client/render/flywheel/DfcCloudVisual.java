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
import com.leafia.client.DfcCloudSnapshot;
import com.leafia.client.render.DfcCloudMeshes;
import com.leafia.client.render.DfcFloatColorInstance;
import com.leafia.entity.effect.FolkvangrCloud;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.*;
import java.util.*;
import net.minecraft.util.*;
import net.minecraft.world.entity.Entity;
import org.joml.*;

public final class DfcCloudVisual<T extends Entity> extends HbmDynamicEntityVisual<T> {
    private record Draw(Model model, DfcFloatColorInstance instance) {}

    private final List<Draw> draws = new ArrayList<>();
    private final Vector3f position = new Vector3f();
    private final Matrix4f pose = new Matrix4f();

    public DfcCloudVisual(VisualizationContext context, T entity, float partial) {
        super(context, entity, partial);
        updateParts(partial);
    }

    @Override
    public boolean isVisible(FrustumIntersection frustum) {
        return sphereVisible(frustum, 0, ((FolkvangrCloud) entity).dfc$radius() * 4);
    }

    @Override
    protected void frame(Context context) {
        updateParts(context.partialTick());
    }

    private void updateParts(float partial) {
        var snapshot = DfcCloudSnapshot.extract(entity, partial);
        getVisualPosition(partial, position);
        int index = 0;
        for (var draw : snapshot.draws()) {
            Model model = DfcCloudMeshes.MODELS.get(draw.material());
            Draw instance;
            if (index == draws.size()) {
                instance =
                        new Draw(
                                model,
                                instancerProvider()
                                        .instancer(DfcFloatColorInstance.TYPE, model)
                                        .createInstance());
                draws.add(instance);
            } else {
                instance = draws.get(index);
                if (instance.model() != model) {
                    instance.instance().delete();
                    instance =
                            new Draw(
                                    model,
                                    instancerProvider()
                                            .instancer(DfcFloatColorInstance.TYPE, model)
                                            .createInstance());
                    draws.set(index, instance);
                }
            }
            pose.translation(position).scale(draw.scale());
            instance.instance().setVisible(true);
            instance.instance().updatePose(pose, draw.r(), draw.g(), draw.b(), draw.a());
            index++;
        }
        for (int i = index; i < draws.size(); i++) draws.get(i).instance().setVisible(false);
    }

    @Override
    protected void _delete() {
        for (var draw : draws) draw.instance().delete();
        draws.clear();
    }
}
