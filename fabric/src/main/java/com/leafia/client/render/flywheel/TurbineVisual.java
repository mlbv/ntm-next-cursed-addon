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

import com.leafia.blockentity.machine.turbine.TurbineComponentBlockEntity;
import com.leafia.blockentity.machine.turbine.TurbinePart;
import com.leafia.client.render.SourceFloatTintInstance;
import com.leafia.client.render.TurbineMeshes;
import com.leafia.client.render.TurbineMotion;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.visual.AbstractBoundedBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.function.Consumer;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public final class TurbineVisual<T extends TurbineComponentBlockEntity>
        extends AbstractBoundedBlockEntityVisual<T>
        implements ShaderLightVisual, CulledDynamicVisual {
    private final TurbinePart part;
    private final Direction facing;
    private final TransformedInstance shaft;
    private final TransformedInstance[] blades;
    private final SourceFloatTintInstance[] wheels;
    private final Matrix4f world = new Matrix4f();

    public TurbineVisual(VisualizationContext context, T entity, float partial) {
        super(context, entity, partial);
        part = entity.part();
        facing = entity.direction().getOpposite();
        var meshes = TurbineMeshes.parts();
        shaft =
                instancerProvider()
                        .instancer(InstanceTypes.TRANSFORMED, meshes.shaft())
                        .createInstance();
        blades = new TransformedInstance[part.role() == TurbinePart.Role.BLADES ? 2 : 0];
        for (int i = 0; i < blades.length; i++)
            blades[i] =
                    instancerProvider()
                            .instancer(InstanceTypes.TRANSFORMED, meshes.blades())
                            .createInstance();
        wheels =
                new SourceFloatTintInstance
                        [part.role() == TurbinePart.Role.FLYWHEEL ? (part.size() <= 3 ? 4 : 2) : 0];
        for (int i = 0; i < wheels.length; i++) {
            int model = TurbineMeshes.wheelIndex(part.size()) + i % 2;
            wheels[i] =
                    instancerProvider()
                            .instancer(SourceFloatTintInstance.TYPE, meshes.wheels()[model])
                            .createInstance();
        }
        updatePose(partial);
    }

    @Override
    public void frame(Context context) {
        updatePose(context.partialTick());
    }

    private void updatePose(float partial) {
        var frame = blockEntity.frame();
        Matrix4f rotor = TurbineMotion.rotor(new Matrix4f(), part, facing, frame.angle(partial));
        shaft.setTransform(
                        world.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ())
                                .mul(TurbineMotion.shaft(new Matrix4f(rotor), part)))
                .light(0)
                .setChanged();
        for (int i = 0; i < blades.length; i++)
            blades[i]
                    .setTransform(
                            world.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ())
                                    .mul(
                                            TurbineMotion.blade(
                                                    new Matrix4f(rotor),
                                                    facing,
                                                    frame.bladeDiameter(),
                                                    i)))
                    .light(0)
                    .setChanged();
        for (int i = 0; i < wheels.length; i++) {
            float tint = i % 2 == 0 ? TurbineMotion.LIGHT : TurbineMotion.DARK;
            wheels[i]
                    .setTransform(
                            world.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ())
                                    .mul(
                                            TurbineMotion.flywheel(
                                                    new Matrix4f(rotor), part.size(), i / 2)))
                    .color(tint, tint, tint, 1)
                    .light(0)
                    .setChanged();
        }
    }

    @Override
    protected AABB getRenderBoundingBox() {
        return new AABB(
                pos.getX() - 5,
                pos.getY() - 1,
                pos.getZ() - 5,
                pos.getX() + 5,
                pos.getY() + 10,
                pos.getZ() + 5);
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> output) {
        output.accept(shaft);
        for (var blade : blades) output.accept(blade);
        for (var wheel : wheels) output.accept(wheel);
    }

    @Override
    protected void _delete() {
        shaft.delete();
        for (var blade : blades) blade.delete();
        for (var wheel : wheels) wheel.delete();
    }
}
