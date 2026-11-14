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

import com.leafia.blockentity.machine.pwr.PWRControlBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.client.render.flywheel.PWRControlVisual;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public final class PWRControlRenderers {
    private PWRControlRenderers() {}

    public static BlockEntityRendererProvider<PWRControlBlockEntity, PWRControlRenderer.State>
            nativeRenderer() {
        return PWRControlRenderer::new;
    }

    public static void registerRetained() {
        SimpleBlockEntityVisualizer.builder(CursedBlockEntities.LWR_CONTROL.get())
                .factory(PWRControlVisual::new)
                .skipVanillaRender(entity -> true)
                .apply();
    }
}
