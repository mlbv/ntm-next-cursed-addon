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

import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.client.particle.InstanceParticle;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.leafia.client.render.DfcBeamVisual;
import com.leafia.client.render.DfcComponentMeshes;
import com.leafia.client.render.DfcComponentSnapshot;
import com.leafia.client.render.DfcModelParts;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.visual.AbstractBoundedBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public class DfcComponentVisual extends AbstractBoundedBlockEntityVisual<MachineBlockEntity>
        implements CulledDynamicVisual {
    private record DrawInstance(Model model, TransformedInstance instance, boolean lit) {}

    private final VisualizationContext context;
    private final DfcComponentMeshes.Parts parts;
    private final List<DrawInstance> draws = new ArrayList<>();
    private final List<DfcBeamVisual> beams = new ArrayList<>();
    private final List<Integer> beamLayers = new ArrayList<>();
    private final Matrix4f world = new Matrix4f();
    private InstanceParticle flare;

    public DfcComponentVisual(
            VisualizationContext context, MachineBlockEntity entity, float partial) {
        super(context, entity, partial);
        this.context = context;
        parts = DfcComponentMeshes.PARTS.get(DfcModelParts.kind(entity));
        updateParts(partial);
    }

    @Override
    public void frame(Context context) {
        updateParts(context.partialTick());
    }

    protected void updateParts(float partial) {
        var snapshot = DfcComponentSnapshot.extract(blockEntity, partial);
        int index = 0;
        for (var draw : snapshot.draws) {
            if (draw.material() == DfcComponentSnapshot.Material.LENS
                    || draw.material() == DfcComponentSnapshot.Material.GLASS) continue;
            Model model = parts.model(draw.part());
            DrawInstance instance;
            if (index == draws.size()) {
                instance =
                        new DrawInstance(
                                model,
                                instancerProvider()
                                        .instancer(InstanceTypes.TRANSFORMED, model)
                                        .createInstance(),
                                draw.part().equals("Fan"));
                draws.add(instance);
            } else {
                instance = draws.get(index);
                if (instance.model() != model) {
                    instance.instance().delete();
                    instance =
                            new DrawInstance(
                                    model,
                                    instancerProvider()
                                            .instancer(InstanceTypes.TRANSFORMED, model)
                                            .createInstance(),
                                    draw.part().equals("Fan"));
                    draws.set(index, instance);
                }
            }
            world.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ())
                    .mul(draw.pose());
            instance.instance().setVisible(true);
            instance.instance()
                    .setTransform(world)
                    .colorArgb(draw.color())
                    .light(instance.lit() ? 0 : LightCoordsUtil.FULL_BRIGHT)
                    .setChanged();
            index++;
        }
        for (int i = index; i < draws.size(); i++) draws.get(i).instance().setVisible(false);
        index = 0;
        for (var beam : snapshot.beams) {
            if (index == beams.size()) {
                beams.add(new DfcBeamVisual(context, beam.layers()));
                beamLayers.add(beam.layers());
            } else if (beamLayers.get(index) != beam.layers()) {
                beams.get(index).delete();
                beams.set(index, new DfcBeamVisual(context, beam.layers()));
                beamLayers.set(index, beam.layers());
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
        if (snapshot.flare != null) {
            if (flare == null) {
                flare =
                        instancerProvider()
                                .instancer(InstanceParticle.TYPE, DfcComponentMeshes.flare())
                                .createInstance();
                flare.uvRegion(1, 0, -1, 1);
            }
            float x = visualPos.getX() + (float) snapshot.flare.x,
                    y = visualPos.getY() + (float) snapshot.flare.y,
                    z = visualPos.getZ() + (float) snapshot.flare.z;
            flare.setVisible(true);
            flare.position(x, y, z);
            flare.previousPosition(x, y, z);
            flare.size(8);
            flare.animation(0, 0, 0, 1);
            flare.colorArgb(-1).light(LightCoordsUtil.FULL_BRIGHT).setChanged();
        } else if (flare != null) flare.setVisible(false);
    }

    @Override
    protected AABB getRenderBoundingBox() {
        return new AABB(pos).inflate(5);
    }

    @Override
    protected AABB visibleBounds() {
        return new AABB(pos).inflate(DfcRuntimeData.COMPONENT_RANGE.get() + 5);
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        for (var draw : draws) if (draw.lit()) consumer.accept(draw.instance());
    }

    @Override
    protected void _delete() {
        for (var draw : draws) draw.instance().delete();
        for (var beam : beams) beam.delete();
        if (flare != null) flare.delete();
        draws.clear();
        beams.clear();
    }
}
