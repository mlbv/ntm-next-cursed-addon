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

import com.leafia.client.PWRWreckColor;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

public final class PWRWreckRenderTypes {
    private record Key(Identifier texture, int scorch) {}

    private static final RendererReloadCache<Key, RenderType> TYPES =
            new RendererReloadCache<>(
                    key -> {
                        var tint = PWRWreckColor.at(key.scorch());
                        return SourceDrawTint.create(
                                "leafia_pwr_wreck",
                                RenderSetup.builder(RenderPipelines.ENTITY_CUTOUT)
                                        .withTexture("Sampler0", key.texture())
                                        .useLightmap()
                                        .useOverlay()
                                        .affectsCrumbling()
                                        .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                                        .createRenderSetup(),
                                tint.red(),
                                tint.green(),
                                tint.blue(),
                                1);
                    });

    private PWRWreckRenderTypes() {}

    public static RenderType get(Identifier texture, int scorch) {
        return TYPES.get(new Key(texture, scorch));
    }
}
