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

import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;

public final class DuctEquipmentRenderTypes {
    private static final RendererReloadCache<Integer, RenderType> PIPES =
            new RendererReloadCache<>(
                    color ->
                            SourceDrawTint.create(
                                    "leafia_fluid_equipment_pipe_" + Integer.toHexString(color),
                                    RenderSetup.builder(RenderPipelines.ENTITY_CUTOUT_CULL)
                                            .withTexture(
                                                    "Sampler0", DuctEquipmentMeshes.PIPE_TEXTURE)
                                            .useLightmap()
                                            .useOverlay()
                                            .affectsCrumbling()
                                            .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                                            .createRenderSetup(),
                                    DuctEquipmentPoses.channel(color >>> 16 & 255),
                                    DuctEquipmentPoses.channel(color >>> 8 & 255),
                                    DuctEquipmentPoses.channel(color & 255),
                                    1));

    private DuctEquipmentRenderTypes() {}

    public static RenderType pipe(int color) {
        return PIPES.get(color & 0xffffff);
    }
}
