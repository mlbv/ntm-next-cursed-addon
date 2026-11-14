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

package com.leafia.client.particle;

import com.hbm.client.render.flywheel.LightBounds;
import com.leafia.client.RBMKJumpReplay;
import dev.engine_room.flywheel.api.visual.*;
import dev.engine_room.flywheel.api.visualization.*;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.SectionPos;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

final class RBMKJumpBodyVisual
        implements EffectVisual<RBMKJumpBodyParticle>, SimpleDynamicVisual, ShaderLightVisual {
    private final VisualizationContext context;
    private final RBMKJumpBodyParticle particle;
    private final VisualEmbedding embedding;
    private final @Nullable BlockEntityVisual<?> child;
    private RBMKJumpBodyParticle.Geometry geometry;
    private @Nullable TransformedInstance core, top;
    private @Nullable SectionCollector collector;
    private LongSet childSections = new LongOpenHashSet(), lastSections = new LongOpenHashSet();
    private final Matrix4f pose = new Matrix4f();
    private final Matrix3f normal = new Matrix3f();
    private boolean childRetired;

    @SuppressWarnings({"rawtypes", "unchecked"})
    RBMKJumpBodyVisual(VisualizationContext context, RBMKJumpBodyParticle particle, float partial) {
        this.context = context;
        this.particle = particle;
        embedding = context.createEmbedding(context.renderOrigin());
        var visualizer = VisualizerRegistry.getVisualizer(particle.owner.getType());
        child =
                visualizer == null
                        ? null
                        : ((BlockEntityVisualizer) visualizer)
                                .createVisual(embedding, particle.owner, partial);
        if (child instanceof RBMKJumpReplay replay) replay.cursed$jumpReplay(true);
        if (child instanceof SectionTrackedVisual tracked)
            tracked.setSectionCollector(sections -> childSections = new LongOpenHashSet(sections));
        geometry = particle.geometry();
        replace();
        write(partial);
    }

    private void replace() {
        if (core != null) core.delete();
        if (top != null) top.delete();
        core =
                geometry.core().vertices() == 0
                        ? null
                        : context.instancerProvider()
                                .instancer(InstanceTypes.TRANSFORMED, geometry.core().model)
                                .createInstance();
        top =
                geometry.top().vertices() == 0
                        ? null
                        : context.instancerProvider()
                                .instancer(InstanceTypes.TRANSFORMED, geometry.top().model)
                                .createInstance();
    }

    private void write(float partial) {
        if (geometry != particle.geometry()) {
            geometry = particle.geometry();
            replace();
        }
        boolean alive = particle.isAlive();
        if (core != null) core.setVisible(alive);
        if (top != null) top.setVisible(alive);
        if (!alive) {
            retireChild();
            return;
        }
        double height = particle.height(partial);
        var origin = context.renderOrigin();
        float x = particle.core.getX() - origin.getX(),
                y = (float) (particle.core.getY() - origin.getY() + height),
                z = particle.core.getZ() - origin.getZ();
        if (core != null) core.setTransform(pose.translation(x, y, z)).light(0).setChanged();
        if (top != null)
            top.setTransform(pose.translation(x, y + particle.top.getY() - particle.core.getY(), z))
                    .light(0)
                    .setChanged();
        embedding.transforms(pose.translation(0, (float) height, 0), normal.identity());
        if (child != null) child.update(partial);
        publishLight(height);
    }

    private void publishLight(double height) {
        if (collector == null) return;
        var sections = new LongOpenHashSet();
        LightBounds.sections(
                sections::addAll,
                LightBounds.lightBounds(
                        geometry.core().model,
                        pose.translation(0, (float) height, 0),
                        particle.core),
                null);
        LightBounds.sections(
                sections::addAll,
                LightBounds.lightBounds(
                        geometry.top().model, pose.translation(0, (float) height, 0), particle.top),
                null);
        for (long section : childSections) {
            int x = SectionPos.x(section), y = SectionPos.y(section), z = SectionPos.z(section);
            int first = SectionPos.blockToSectionCoord((int) Math.floor(y * 16D + height - 1)),
                    last =
                            SectionPos.blockToSectionCoord(
                                    (int) Math.floor(y * 16D + 15 + height + 1));
            for (int sy = first; sy <= last; sy++) sections.add(SectionPos.asLong(x, sy, z));
        }
        if (!sections.equals(lastSections)) {
            lastSections = sections;
            collector.sections(sections);
        }
    }

    @Override
    public void setSectionCollector(SectionCollector collector) {
        this.collector = collector;
        lastSections = new LongOpenHashSet();
        publishLight(particle.height(1));
    }

    private void retireChild() {
        if (!childRetired) {
            if (child != null) child.delete();
            childRetired = true;
        }
    }

    @Override
    public void beginFrame(DynamicVisual.Context context) {
        write(context.partialTick());
        if (!particle.isAlive()) return;
        if (child instanceof SimpleDynamicVisual dynamic) dynamic.beginFrame(context);
        publishLight(particle.height(context.partialTick()));
    }

    @Override
    public void update(float partial) {
        write(partial);
    }

    @Override
    public void delete() {
        if (core != null) core.delete();
        if (top != null) top.delete();
        retireChild();
        embedding.delete();
    }
}
