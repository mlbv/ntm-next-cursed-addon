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

import com.hbm.blockentity.machine.dfc.DfcChamberBlockEntity;
import com.hbm.util.GameTime;
import com.leafia.client.render.DfcBeamVisual;
import com.leafia.client.render.DfcCoreEffectInstance;
import com.leafia.client.render.DfcCoreMeshes;
import com.leafia.client.render.DfcCoreSnapshot;
import com.leafia.client.render.DfcCoreSparks;
import com.leafia.client.render.DfcFloatColorInstance;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.*;
import dev.engine_room.flywheel.lib.visual.AbstractBoundedBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public final class DfcCoreVisual extends AbstractBoundedBlockEntityVisual<DfcChamberBlockEntity>
        implements CulledDynamicVisual {
    private record Draw(Model model, DfcFloatColorInstance instance, boolean solid) {}

    private final VisualizationContext context;
    private final List<Draw> draws = new ArrayList<>();
    private final List<DfcCoreEffectInstance> tubes = new ArrayList<>();
    private final List<DfcBeamVisual> beams = new ArrayList<>();
    private final List<Integer> layers = new ArrayList<>();
    private final Matrix4f world = new Matrix4f();
    private DfcCoreEffectInstance flare;
    private final DfcCoreSparks sparks;

    public DfcCoreVisual(
            VisualizationContext context, DfcChamberBlockEntity entity, float partial) {
        super(context, entity, partial);
        this.context = context;
        this.sparks = new DfcCoreSparks(context);
        updateParts(partial);
    }

    @Override
    public void frame(Context context) {
        updateParts(context.partialTick());
    }

    private void updateParts(float partial) {
        var snapshot = DfcCoreSnapshot.extract(blockEntity, partial);
        int index = 0;
        for (var draw : snapshot.draws) {
            if (draw.material() == DfcCoreSnapshot.Material.PREMULTIPLIED) continue;
            Model model = DfcCoreMeshes.model(draw);
            Draw instance;
            if (index == draws.size()) {
                instance =
                        new Draw(
                                model,
                                instancerProvider()
                                        .instancer(DfcFloatColorInstance.TYPE, model)
                                        .createInstance(),
                                draw.material() == DfcCoreSnapshot.Material.OPAQUE_CULL);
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
                                            .createInstance(),
                                    draw.material() == DfcCoreSnapshot.Material.OPAQUE_CULL);
                    draws.set(index, instance);
                }
            }
            world.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ())
                    .mul(draw.pose());
            instance.instance().setVisible(true);
            instance.instance().updatePose(world, draw.r(), draw.g(), draw.b(), draw.a());
            index++;
        }
        for (int i = index; i < draws.size(); i++) draws.get(i).instance().setVisible(false);
        if (snapshot.flare != null) {
            if (flare == null)
                flare =
                        instancerProvider()
                                .instancer(DfcCoreEffectInstance.FLARE, DfcCoreMeshes.flare())
                                .createInstance();
            world.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ())
                    .mul(snapshot.flare);
            flare.updatePose(world, snapshot.color | 0xFF000000, 0, 0, 0, 0);
        } else if (flare != null) flare.setVisible(false);
        index = 0;
        for (var tube : snapshot.tubes) {
            if (index == tubes.size())
                tubes.add(
                        instancerProvider()
                                .instancer(DfcCoreEffectInstance.TUBE, DfcCoreMeshes.tube())
                                .createInstance());
            world.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ())
                    .mul(tube.pose());
            tubes.get(index++)
                    .updatePose(
                            world,
                            -1,
                            (float) tube.distance(),
                            (float) tube.startRadius(),
                            (float) tube.endRadius(),
                            tube.scroll());
        }
        for (int i = index; i < tubes.size(); i++) tubes.get(i).setVisible(false);
        world.translation(visualPos.getX() + .5F, visualPos.getY() + .5F, visualPos.getZ() + .5F)
                .scale(.25F * 1.25F);
        sparks.updateParts(world, GameTime.millis(), snapshot.sparks);
        index = 0;
        for (var beam : snapshot.beams) {
            if (index == beams.size()) {
                beams.add(new DfcBeamVisual(context, beam.layers()));
                layers.add(beam.layers());
            } else if (layers.get(index) != beam.layers()) {
                beams.get(index).delete();
                beams.set(index, new DfcBeamVisual(context, beam.layers()));
                layers.set(index, beam.layers());
            }
            world.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ())
                    .mul(beam.pose());
            beams.get(index++)
                    .update(
                            world,
                            beam.direction(),
                            beam.wave(),
                            beam.seed(),
                            beam.segments(),
                            beam.radius(),
                            beam.thickness(),
                            beam.outer(),
                            beam.inner());
        }
        for (int i = index; i < beams.size(); i++) beams.get(i).hide();
    }

    @Override
    protected AABB getRenderBoundingBox() {
        return new AABB(pos).inflate(256);
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {}

    @Override
    protected void _delete() {
        for (var draw : draws) draw.instance().delete();
        for (var tube : tubes) tube.delete();
        for (var beam : beams) beam.delete();
        if (flare != null) flare.delete();
        sparks.delete();
        draws.clear();
        tubes.clear();
        beams.clear();
    }
}
