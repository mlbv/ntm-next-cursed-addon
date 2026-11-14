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

import com.hbm.blockentity.machine.rbmk.RBMKRodBlockEntity;
import com.hbm.blockentity.machine.rbmk.RbmkParams;
import com.hbm.blocks.ModBlockEntities;
import com.hbm.client.render.flywheel.PackedQuadMesh;
import com.hbm.client.render.flywheel.RBMKFuelRodVisual;
import com.leafia.blockentity.machine.rbmk.CursedRBMKFuelColor;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.client.render.SourceFloatTintInstance;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.*;
import dev.engine_room.flywheel.lib.model.SingleMeshModel;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import dev.engine_room.flywheel.lib.visual.AbstractBoundedBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import java.util.function.Consumer;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public final class RBMKFuelGlowVisual extends AbstractBoundedBlockEntityVisual<RBMKRodBlockEntity>
        implements ShaderLightVisual, CulledDynamicVisual {
    private static final RendererReloadCache<Integer, Model> GLOWS =
            new RendererReloadCache<>(
                    layers -> {
                        if (layers < 1 || layers > 16)
                            throw new IllegalArgumentException(
                                    "Invalid RBMK layer count " + layers);
                        int quads = (layers - 1) * 4 + 1;
                        var mesh = PackedQuadMesh.builder(quads);
                        for (int row = 0; row < quads; row++) {
                            float y = row * .25F;
                            mesh.vertex(-.5F, y, -.5F, -1)
                                    .vertex(-.5F, y, .5F, -1)
                                    .vertex(.5F, y, .5F, -1)
                                    .vertex(.5F, y, -.5F, -1);
                        }
                        return new SingleMeshModel(mesh.build(), RBMKFuelRodVisual.GLOW_MATERIAL);
                    });
    private final TransformedInstance[] rods = new TransformedInstance[16];
    private final SourceFloatTintInstance glow;
    private final Matrix4f pose = new Matrix4f();
    private int lastLayers = -1, lastColor, lastProfile = -1;
    private boolean lastHasRod, lastGlow;

    public RBMKFuelGlowVisual(
            VisualizationContext context, RBMKRodBlockEntity owner, float partial) {
        super(context, owner, partial);
        var rodModel = RBMKFuelRodVisual.ROD_PART.model();
        for (int i = 0; i < rods.length; i++)
            rods[i] =
                    instancerProvider()
                            .instancer(InstanceTypes.TRANSFORMED, rodModel)
                            .createInstance();
        int layers = RbmkParams.columnHeight();
        glow =
                instancerProvider()
                        .instancer(SourceFloatTintInstance.TYPE, GLOWS.get(layers))
                        .createInstance();
        write();
    }

    public static void register() {
        SimpleBlockEntityVisualizer.builder(ModBlockEntities.RBMK_ROD.get())
                .factory(RBMKFuelGlowVisual::new)
                .apply();
        SimpleBlockEntityVisualizer.builder(ModBlockEntities.RBMK_ROD_REASIM.get())
                .factory(RBMKFuelGlowVisual::new)
                .apply();
        SimpleBlockEntityVisualizer.builder(CursedBlockEntities.RBMK_REALERSIM.get())
                .factory(RBMKFuelGlowVisual::new)
                .apply();
    }

    private void write() {
        int layers = RbmkParams.columnHeight(),
                color = ARGB.opaque(blockEntity.rodColor),
                profile =
                        ((com.leafia.blockentity.machine.rbmk.CursedRBMKFuelColor) (blockEntity))
                                .cursed$glowProfile();
        boolean fuel = blockEntity.hasRod, bright = blockEntity.fluxQuantity > 5;
        if (lastLayers == layers
                && lastColor == color
                && lastProfile == profile
                && lastHasRod == fuel
                && lastGlow == bright) return;
        if (lastLayers >= 0 && lastLayers != layers)
            instancerProvider()
                    .instancer(SourceFloatTintInstance.TYPE, GLOWS.get(layers))
                    .stealInstance(glow);
        for (int i = 0; i < rods.length; i++) {
            rods[i].setVisible(fuel && i < layers);
            if (fuel && i < layers)
                rods[i].setTransform(
                                pose.translation(
                                        visualPos.getX() + .5F,
                                        visualPos.getY() + i,
                                        visualPos.getZ() + .5F))
                        .light(0)
                        .colorArgb(color)
                        .setChanged();
        }
        glow.setVisible(fuel && bright);
        if (fuel && bright)
            glow.setTransform(
                            pose.translation(
                                    visualPos.getX() + .5F,
                                    visualPos.getY() + .75F,
                                    visualPos.getZ() + .5F))
                    .light(0)
                    .color(
                            CursedRBMKFuelColor.red(profile),
                            CursedRBMKFuelColor.green(profile),
                            CursedRBMKFuelColor.blue(profile),
                            .1F)
                    .setChanged();
        lastLayers = layers;
        lastColor = color;
        lastProfile = profile;
        lastHasRod = fuel;
        lastGlow = bright;
    }

    @Override
    public void frame(Context context) {
        write();
    }

    @Override
    public void update(float partial) {
        write();
    }

    @Override
    protected AABB getRenderBoundingBox() {
        return new AABB(
                        pos.getX(),
                        pos.getY(),
                        pos.getZ(),
                        pos.getX() + 1D,
                        pos.getY() + 17D,
                        pos.getZ() + 1D)
                .inflate(1);
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        for (var rod : rods) consumer.accept(rod);
    }

    @Override
    protected void _delete() {
        for (var rod : rods) rod.delete();
        glow.delete();
    }
}
