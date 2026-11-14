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
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;

public final class FluorescentLightRenderTypes {
    private static final RendererReloadCache<Boolean, RenderType> BASE =
            new RendererReloadCache<>(
                    ignored ->
                            SourceDrawTint.create(
                                    "leafia_fluorescent_base",
                                    RenderSetup.builder(
                                                    WorldRenderPipeline.ONE_SIDED_CUTOUT_PIPELINE)
                                            .withTexture("Sampler0", FluorescentLightMeshes.TEXTURE)
                                            .useLightmap()
                                            .useOverlay()
                                            .affectsCrumbling()
                                            .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                                            .createRenderSetup(),
                                    FluorescentLightMeshes.BASE_TINT,
                                    FluorescentLightMeshes.BASE_TINT,
                                    FluorescentLightMeshes.BASE_TINT,
                                    1));

    private FluorescentLightRenderTypes() {}

    public static RenderType base() {
        return BASE.get(Boolean.TRUE);
    }
}
