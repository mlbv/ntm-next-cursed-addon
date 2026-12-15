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

package com.leafia.client.render;

import com.hbm.client.render.ParticleRenderTypes;
import com.hbm.render.util.Vertices;
import com.leafia.client.AMRifleClientState;
import com.leafia.items.CursedItems;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionfc;

public final class AMRifleLockHud {
    public static final RenderPipeline PIPELINE =
            RenderPipeline.builder(ParticleRenderTypes.MATRICES_NO_FOG_SNIPPET)
                    .withLocation(Identifier.parse("leafia:pipeline/am_rifle_lock"))
                    .withVertexShader(ParticleRenderTypes.LIGHTNING_NO_FOG)
                    .withFragmentShader(ParticleRenderTypes.LIGHTNING_NO_FOG)
                    .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
                    .withPrimitiveTopology(PrimitiveTopology.LINES)
                    .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
                    .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
                    .withCull(false)
                    .build();
    private static final RenderType TYPE =
            RenderType.create(
                    "leafia_am_rifle_lock", RenderSetup.builder(PIPELINE).createRenderSetup());

    private AMRifleLockHud() {}

    public static int color(int ticks) {
        return ticks >= 32 ? 0xffff0000 : ticks >= 16 ? 0xffffaa00 : 0xffffffff;
    }

    public static Vec3[] vertices(double distance, int ticks) {
        if (distance == 0) return new Vec3[0];
        float scale = .4F,
                gap = ticks >= 32 ? 0 : ticks >= 16 ? .15F : .3F,
                factor = (float) (distance / 10);
        scale *= factor;
        gap *= factor;
        float edge = scale + gap;
        var rd = new Vec3(-edge, -edge, 0);
        var ru = new Vec3(-edge, edge, 0);
        var lu = new Vec3(edge, edge, 0);
        var ld = new Vec3(edge, -edge, 0);
        double fraction = .5 - (gap / (gap + scale)) / 2;
        return new Vec3[] {
            rd,
            rd.lerp(ld, fraction),
            rd,
            rd.lerp(ru, fraction),
            ru,
            ru.lerp(lu, fraction),
            ru,
            ru.lerp(rd, fraction),
            lu,
            lu.lerp(ru, fraction),
            lu,
            lu.lerp(ld, fraction),
            ld,
            ld.lerp(rd, fraction),
            ld,
            ld.lerp(lu, fraction)
        };
    }

    public static void submit(CameraRenderState camera, SubmitNodeCollector collector) {
        var client = Minecraft.getInstance();
        if (client.level == null || client.player == null) return;
        var stack = client.player.getMainHandItem();
        if (!stack.is(CursedItems.GUN_LEAFIA_AMRIFLE.get())) return;
        var lock = AMRifleClientState.lock(stack);
        if (lock.targetId() < 0) return;
        var target = client.level.getEntity(lock.targetId());
        if (target == null) return;
        Vec3 point = target.getEyePosition(),
                feet = client.getCameraEntity().getPosition(AMRifleRenderer.partial());
        var vertices = vertices(feet.distanceTo(point), lock.ticks());
        int color = color(lock.ticks());
        var pose = new PoseStack();
        pose.translate(point.x - camera.pos.x, point.y - camera.pos.y, point.z - camera.pos.z);
        pose.rotate((Quaternionfc) Axis.YP.rotationDegrees(-camera.yRot));
        pose.rotate((Quaternionfc) Axis.XP.rotationDegrees(camera.xRot));
        collector
                .order(1000)
                .submitCustomGeometry(
                        pose,
                        TYPE,
                        (matrix, buffer) -> {
                            for (var vertex : vertices)
                                Vertices.emit(
                                        buffer,
                                        matrix,
                                        (float) vertex.x,
                                        (float) vertex.y,
                                        (float) vertex.z,
                                        color);
                        });
    }
}
