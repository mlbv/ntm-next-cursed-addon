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

import com.hbm.blockentity.door.DoorBlockEntity;
import com.hbm.client.render.WorldRenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import java.util.function.Consumer;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

public final class CursedDoorRenderTypes {
    private static final RenderPipeline LAMP =
            WorldRenderPipeline.of(
                    RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                            .withLocation(Identifier.parse("leafia:pipeline/door_lamp"))
                            .withVertexShader("core/entity")
                            .withFragmentShader("core/entity")
                            .withShaderDefine("EMISSIVE")
                            .withShaderDefine("NO_OVERLAY")
                            .withShaderDefine("NO_CARDINAL_LIGHTING")
                            .withShaderDefine("ALPHA_CUTOUT", .1F)
                            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                            .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                            .withPrimitiveTopology(PrimitiveTopology.QUADS)
                            .withDepthStencilState(DepthStencilState.DEFAULT)
                            .withCull(true));
    private static final RendererReloadCache<Integer, RenderType> LAMPS =
            new RendererReloadCache<>(
                    lamp -> {
                        float[] color = color(lamp.byteValue());
                        return SourceDrawTint.create(
                                "leafia_door_lamp_" + lamp,
                                RenderSetup.builder(LAMP)
                                        .withTexture("Sampler0", CrimsonDoorMeshes.SOLID)
                                        .createRenderSetup(),
                                color[0],
                                color[1],
                                color[2],
                                1);
                    });
    private static final float[] OPEN = {0, 1, 0}, CLOSED = {1, 0, 0}, MOVING = {1, .9F, 0};

    private CursedDoorRenderTypes() {}

    public static float[] color(byte state) {
        return state == DoorBlockEntity.OPEN
                ? OPEN
                : state == DoorBlockEntity.CLOSED ? CLOSED : MOVING;
    }

    public static RenderType lamp(byte state) {
        return LAMPS.get(
                state == DoorBlockEntity.OPEN || state == DoorBlockEntity.CLOSED
                        ? (int) state
                        : -1);
    }

    public static void forEach(Consumer<RenderPipeline> output) {
        output.accept(LAMP);
        output.accept(RainbowRenderer.PIPELINE);
    }
}
