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

import com.leafia.blockentity.machine.pwr.PWRWreckBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.client.PWRWreckParticles;
import com.leafia.client.render.flywheel.PWRWreckVisual;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public final class PWRWreckRenderers {
    private PWRWreckRenderers() {}

    public static BlockEntityRendererProvider<PWRWreckBlockEntity, PWRWreckRenderer.State>
            nativeRenderer() {
        return PWRWreckRenderer::new;
    }

    public static void initializeClient() {
        SourceFloatTintInstance.initTypes();
        PWRWreckParticles.register();
    }

    public static void registerRetained() {
        SimpleBlockEntityVisualizer.builder(CursedBlockEntities.LWRWRECK.get())
                .factory(PWRWreckVisual::new)
                .skipVanillaRender(entity -> true)
                .apply();
    }
}
