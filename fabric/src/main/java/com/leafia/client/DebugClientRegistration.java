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
import com.leafia.client.render.DebugBlackholeRenderer;
import com.leafia.client.render.flywheel.DebugBlackholeVisual;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;

public final class DebugClientRegistration implements CursedClientRegistration {
    @Override
    public void registerBlockEntityRenderers(
            ClientRegistry.BlockEntityRendererRegistrar registrar) {
        registrar.accept(
                CursedBlockEntities.TEST_BLACKHOLE_RENDER.get(),
                context -> new DebugBlackholeRenderer());
    }

    @Override
    public void registerEntityRenderers(ClientRegistry.EntityRendererRegistrar registrar) {}

    @Override
    public void registerFlywheelVisualizers() {
        if (Platform.isModLoaded("crankshaft"))
            SimpleBlockEntityVisualizer.builder(CursedBlockEntities.TEST_BLACKHOLE_RENDER.get())
                    .factory(DebugBlackholeVisual::new)
                    .skipVanillaRender(entity -> true)
                    .apply();
    }
}
