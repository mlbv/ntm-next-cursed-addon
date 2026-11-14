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
import com.hbm.client.render.flywheel.LightBounds;
import com.leafia.blockentity.machine.pwr.PWRDebrisKind;
import com.leafia.client.render.PWRDebrisMeshes;
import com.leafia.client.render.PWRDebrisRenderer;
import com.leafia.client.render.PWRSpriteRepeats;
import com.leafia.client.render.PWRWreckSkins;
import com.leafia.entity.effect.PWRDebrisEntity;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.visual.component.FireComponent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

public final class PWRDebrisVisual extends HbmDynamicEntityVisual<PWRDebrisEntity>
        implements ShaderLightVisual {
    private final FireComponent fire;
    private TransformedInstance[] parts = new TransformedInstance[0];
    private Model[] models = new Model[0];
    private @Nullable PWRDebrisKind kind;
    private @Nullable BlockState original;
    private final Vector3f position = new Vector3f();
    private final Matrix4f pose = new Matrix4f();
    private @Nullable SectionCollector lightSections;
    private net.minecraft.world.phys.@Nullable AABB lastLightBounds;

    public PWRDebrisVisual(VisualizationContext context, PWRDebrisEntity entity, float partial) {
        super(context, entity, partial);
        fire = new FireComponent(context, entity);
        writeFrame(partial);
    }

    private void clear() {
        for (var part : parts) part.delete();
        parts = new TransformedInstance[0];
        models = new Model[0];
    }

    private void writeFrame(float partial) {
        var current = entity.kind();
        var state = entity.original();
        var loaded = PWRDebrisMeshes.get(current);
        var skin = PWRWreckSkins.get(state);
        for (var part : loaded.parts()) {
            var sprite = skin.material(part.face()).sprite();
            if (loaded.repeating()
                    && sprite.isAnimated()
                    && !PWRSpriteRepeats.request(sprite).ready()) {
                clear();
                return;
            }
        }
        if (kind != current || original != state || parts.length == 0) {
            clear();
            parts = new TransformedInstance[loaded.parts().size()];
            models = new Model[parts.length];
            for (int i = 0; i < parts.length; i++) {
                var part = loaded.parts().get(i);
                models[i] =
                        PWRDebrisMeshes.model(
                                        current, part.id(), skin.material(part.face()).sprite())
                                .model();
                parts[i] =
                        instancerProvider()
                                .instancer(InstanceTypes.TRANSFORMED, models[i])
                                .createInstance();
            }
            kind = current;
            original = state;
        }
        getVisualPosition(partial, position);
        pose.translation(position)
                .mul(PWRDebrisRenderer.pose(entity.getId(), entity.lastRot, entity.rot, partial));
        resetDrawn();
        int light = computePackedLight(partial);
        AABB bounds = null;
        var origin = renderOrigin();
        var lightOrigin = new BlockPos(origin.getX(), origin.getY(), origin.getZ());
        for (int i = 0; i < parts.length; i++) {
            includeDrawn(pose, models[i]);
            parts[i].setVisible(true);
            parts[i].setTransform(pose).light(light).setChanged();
            var partBounds = LightBounds.lightBounds(models[i], pose, lightOrigin);
            bounds = bounds == null ? partBounds : bounds.minmax(partBounds);
        }
        if (bounds != null)
            lastLightBounds = LightBounds.sections(lightSections, bounds, lastLightBounds);
    }

    @Override
    public void setSectionCollector(SectionCollector collector) {
        lightSections = collector;
        lastLightBounds = null;
        writeFrame(0);
    }

    @Override
    public boolean isVisible(FrustumIntersection frustum) {
        return super.isVisible(frustum) || drawnVisible(frustum);
    }

    @Override
    protected void frame(Context context) {
        writeFrame(context.partialTick());
        fire.beginFrame(context);
    }

    @Override
    protected void _delete() {
        clear();
        fire.delete();
    }
}
