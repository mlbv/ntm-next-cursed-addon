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
import com.hbm.client.render.DoorGenericRenderer;
import com.hbm.platform.Platform;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.client.render.CursedDoorRenderer;
import com.leafia.client.render.RainbowRenderer;
import com.leafia.client.render.flywheel.CursedDoorVisual;
import com.leafia.client.render.flywheel.RainbowVisual;
import com.leafia.client.render.flywheel.ReactorDoorVisual;
import com.leafia.entity.CursedEntities;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import dev.engine_room.flywheel.lib.visualization.SimpleEntityVisualizer;

public final class CursedDoorClientRegistration implements CursedClientRegistration {
    @Override
    public void registerBlockEntityRenderers(
            ClientRegistry.BlockEntityRendererRegistrar registrar) {
        registrar.accept(CursedBlockEntities.DOOR.get(), context -> new CursedDoorRenderer());
        registrar.accept(
                CursedBlockEntities.REACTOR_DOOR.get(), context -> new DoorGenericRenderer());
    }

    @Override
    public void registerEntityRenderers(ClientRegistry.EntityRendererRegistrar registrar) {
        registrar.accept(CursedEntities.ENTITY_RAINBOW.get(), RainbowRenderer::new);
    }

    @Override
    public void registerFlywheelVisualizers() {
        if (!Platform.isModLoaded("crankshaft")) return;
        SimpleEntityVisualizer.builder(CursedEntities.ENTITY_RAINBOW.get())
                .factory(RainbowVisual::new)
                .skipVanillaRender(entity -> true)
                .apply();
        SimpleBlockEntityVisualizer.builder(CursedBlockEntities.DOOR.get())
                .factory(CursedDoorVisual::new)
                .skipVanillaRender(entity -> true)
                .apply();
        SimpleBlockEntityVisualizer.builder(CursedBlockEntities.REACTOR_DOOR.get())
                .factory(ReactorDoorVisual::new)
                .skipVanillaRender(entity -> true)
                .apply();
    }
}
