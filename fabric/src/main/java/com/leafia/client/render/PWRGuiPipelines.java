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

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class PWRGuiPipelines {
    public enum Tint {
        FULL(1, 1, false),
        HOVER(.85F, 1, false),
        UNEQUAL(1, .4F, false),
        HOVER_UNEQUAL(.85F, .4F, false),
        DEMAND(1, .25F, false),
        HOVER_DEMAND(.85F, .25F, false),
        GLOW_FULL(1, 1, true),
        GLOW_CORE(1, .1F, true),
        GLOW_HALO(1, .2F, true);
        public final float rgb, alpha;
        public final boolean additive;
        public final RenderPipeline pipeline;

        Tint(float rgb, float alpha, boolean additive) {
            this.rgb = rgb;
            this.alpha = alpha;
            this.additive = additive;
            var builder =
                    RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
                            .withLocation(
                                    Identifier.fromNamespaceAndPath(
                                            "leafia",
                                            "pipeline/pwr_gui_" + name().toLowerCase(Locale.ROOT)))
                            .withFragmentShader(Identifier.parse("leafia:core/pwr_gui_tint"))
                            .withShaderDefine("PWR_TINT_RGB", rgb)
                            .withShaderDefine("PWR_TINT_ALPHA", alpha)
                            .withColorTargetState(
                                    new ColorTargetState(
                                            additive
                                                    ? BlendFunction.LIGHTNING
                                                    : BlendFunction.TRANSLUCENT));
            if (additive) builder.withShaderDefine("PWR_ALPHA_ALWAYS");
            pipeline = builder.build();
        }
    }

    private PWRGuiPipelines() {}

    public static void forEach(Consumer<RenderPipeline> registrar) {
        for (var tint : Tint.values()) registrar.accept(tint.pipeline);
    }
}
