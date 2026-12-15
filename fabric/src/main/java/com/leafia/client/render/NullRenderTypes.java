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

import com.hbm.client.render.WorldRenderPipeline;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import java.util.function.Consumer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

public final class NullRenderTypes {
    public static final Identifier BODY_TEXTURE =
            Identifier.parse("leafia:textures/omfgitsnullminecraft.png");
    public static final Identifier EYE_TEXTURE =
            Identifier.parse("leafia:textures/omfgitsnullminecraft_e.png");
    public static final RenderPipeline EYE_PIPELINE =
            WorldRenderPipeline.of(
                    RenderPipeline.builder(RenderPipelines.ENTITY_EMISSIVE_SNIPPET)
                            .withLocation(Identifier.parse("leafia:pipeline/null_eyes"))
                            .withShaderDefine("NO_OVERLAY")
                            .withShaderDefine("NO_CARDINAL_LIGHTING")
                            .withShaderDefine("ALPHA_CUTOUT", .1F)
                            .withCull(false));
    public static final RenderPipeline BODY_PIPELINE =
            WorldRenderPipeline.of(
                    RenderPipeline.builder(RenderPipelines.ENTITY_SNIPPET)
                            .withLocation(Identifier.parse("leafia:pipeline/null_body"))
                            .withShaderDefine("NO_OVERLAY")
                            .withShaderDefine("ALPHA_CUTOUT", .1F)
                            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                            .withCull(false));
    public static final RenderType EYES =
            RenderType.create(
                    "leafia_null_eyes",
                    RenderSetup.builder(EYE_PIPELINE)
                            .withTexture("Sampler0", EYE_TEXTURE)
                            .createRenderSetup());
    public static final RenderType BODY =
            RenderType.create(
                    "leafia_null_body",
                    RenderSetup.builder(BODY_PIPELINE)
                            .withTexture("Sampler0", BODY_TEXTURE)
                            .useLightmap()
                            .createRenderSetup());

    private NullRenderTypes() {}

    public static void pipelines(Consumer<RenderPipeline> consumer) {
        consumer.accept(EYE_PIPELINE);
        consumer.accept(BODY_PIPELINE);
    }
}
