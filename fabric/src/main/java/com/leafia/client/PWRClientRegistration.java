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

package com.leafia.client;

import com.hbm.client.ClientRegistry;
import com.hbm.platform.Platform;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.client.render.PWRControlRenderers;
import com.leafia.client.render.PWRDebrisRenderer;
import com.leafia.client.render.flywheel.PWRDebrisVisual;
import com.leafia.entity.CursedEntities;
import dev.engine_room.flywheel.lib.visualization.SimpleEntityVisualizer;

public final class PWRClientRegistration implements CursedClientRegistration {
    @Override
    public void registerBlockEntityRenderers(
            ClientRegistry.BlockEntityRendererRegistrar registrar) {
        registrar.accept(
                CursedBlockEntities.LWR_CONTROL.get(), PWRControlRenderers.nativeRenderer());
    }

    @Override
    public void registerEntityRenderers(ClientRegistry.EntityRendererRegistrar registrar) {
        registrar.accept(CursedEntities.ENTITY_LWR_DEBRIS.get(), PWRDebrisRenderer::new);
    }

    @Override
    public void registerFlywheelVisualizers() {
        if (Platform.isModLoaded("crankshaft")) {
            PWRControlRenderers.registerRetained();
            SimpleEntityVisualizer.builder(CursedEntities.ENTITY_LWR_DEBRIS.get())
                    .factory(PWRDebrisVisual::new)
                    .apply();
        }
    }
}
