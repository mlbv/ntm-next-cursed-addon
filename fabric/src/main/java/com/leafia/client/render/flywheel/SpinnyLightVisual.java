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

import com.hbm.client.render.RenderTextures;
import com.hbm.client.render.flywheel.EffectVisuals;
import com.hbm.client.render.flywheel.MeshPart;
import com.hbm.util.RegistryUtil;
import com.leafia.blockentity.machine.SpinnyLightBlockEntity;
import com.leafia.blocks.machine.SpinnyLightBlock;
import com.leafia.client.render.SpinnyLightMeshes;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.material.CardinalLightingMode;
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.material.WriteMask;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.material.LightShaders;
import dev.engine_room.flywheel.lib.material.SimpleCutoutShader;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import dev.engine_room.flywheel.lib.visual.AbstractBoundedBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.function.Consumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public final class SpinnyLightVisual
        extends AbstractBoundedBlockEntityVisual<SpinnyLightBlockEntity>
        implements ShaderLightVisual, CulledDynamicVisual {
    private enum Part {
        ROTOR,
        DOME_ON,
        CONES
    }

    private static final RendererReloadCache<Part, Model> MODELS =
            new RendererReloadCache<>(SpinnyLightVisual::model);
    private final TransformedInstance rotor, dome, cones;
    private final boolean powered;
    private final Matrix4f base;

    public SpinnyLightVisual(
            VisualizationContext context, SpinnyLightBlockEntity entity, float partial) {
        super(context, entity, partial);
        powered = blockState.getValue(SpinnyLightBlock.POWERED);
        base = SpinnyLightMeshes.pose(blockState.getValue(SpinnyLightBlock.FACING));
        rotor =
                instancerProvider()
                        .instancer(InstanceTypes.TRANSFORMED, MODELS.get(Part.ROTOR))
                        .createInstance();
        dome =
                powered
                        ? instancerProvider()
                                .instancer(InstanceTypes.TRANSFORMED, MODELS.get(Part.DOME_ON))
                                .createInstance()
                        : null;
        cones =
                powered
                        ? instancerProvider()
                                .instancer(InstanceTypes.TRANSFORMED, MODELS.get(Part.CONES))
                                .createInstance()
                        : null;
    }

    private static Model model(Part part) {
        var source = SpinnyLightMeshes.parts();
        var material = SimpleMaterial.builderOf(MeshPart.litCutout(SpinnyLightMeshes.TEXTURE));
        if (part != Part.ROTOR) {
            var glow =
                    SimpleMaterial.builder()
                            .texture(RenderTextures.WHITE)
                            .mipmap(false)
                            .useOverlay(false)
                            .useLight(false)
                            .light(LightShaders.NONE)
                            .ambientOcclusion(false)
                            .cardinalLightingMode(CardinalLightingMode.OFF)
                            .backfaceCulling(false)
                            .cutout(new SimpleCutoutShader(RegistryUtil.id("cutout/zero.glsl")))
                            .transparency(Transparency.ORDER_INDEPENDENT_ADDITIVE)
                            .writeMask(WriteMask.COLOR)
                            .fog(EffectVisuals.FADE)
                            .build();
            return part == Part.CONES
                    ? MeshPart.create(SpinnyLightMeshes.coneMesh(), glow).model()
                    : MeshPart.obj(source.model().groups[source.dome()], true, glow).model();
        }
        return MeshPart.obj(
                        source.model().groups[part == Part.ROTOR ? source.rotor() : source.dome()],
                        true,
                        material.build())
                .model();
    }

    @Override
    public void frame(Context context) {
        var pose =
                new Matrix4f()
                        .translation(visualPos.getX(), visualPos.getY(), visualPos.getZ())
                        .mul(base);
        float angle =
                SpinnyLightMeshes.angle(
                        powered, blockEntity.animationStart(), context.partialTick());
        var dye = blockEntity.color();
        var rotating = new Matrix4f(pose).rotateY((float) Math.toRadians(angle));
        int light = powered ? LightCoordsUtil.FULL_BRIGHT : 0;
        rotor.overlay(OverlayTexture.NO_OVERLAY);
        rotor.setTransform(rotating)
                .colorArgb(SpinnyLightMeshes.color(dye, 1))
                .light(light)
                .setChanged();
        if (dome != null) {
            dome.overlay(OverlayTexture.NO_OVERLAY);
            dome.setTransform(pose)
                    .colorArgb(SpinnyLightMeshes.squaredColor(dye, 1, false))
                    .light(light)
                    .setChanged();
        }
        if (cones != null) {
            cones.overlay(OverlayTexture.NO_OVERLAY);
            cones.setTransform(rotating)
                    .colorArgb(SpinnyLightMeshes.squaredColor(dye, 1, true))
                    .setChanged();
        }
    }

    @Override
    protected AABB getRenderBoundingBox() {
        return new AABB(pos);
    }

    @Override
    protected AABB visibleBounds() {
        return new AABB(pos).inflate(10);
    }

    @Override
    protected void _delete() {
        rotor.delete();
        if (dome != null) dome.delete();
        if (cones != null) cones.delete();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        if (!powered) consumer.accept(rotor);
    }
}
