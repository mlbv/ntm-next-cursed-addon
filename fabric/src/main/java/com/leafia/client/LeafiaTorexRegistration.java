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
import com.leafia.client.render.LeafiaTorexRenderer;
import com.leafia.client.render.flywheel.LeafiaTorexVisual;
import com.leafia.entity.CursedEntities;
import dev.engine_room.flywheel.lib.visualization.SimpleEntityVisualizer;

public final class LeafiaTorexRegistration implements CursedClientRegistration {
    @Override
    public void registerBlockEntityRenderers(
            ClientRegistry.BlockEntityRendererRegistrar registrar) {}

    @Override
    public void registerEntityRenderers(ClientRegistry.EntityRendererRegistrar registrar) {
        registrar.accept(
                CursedEntities.ENTITY_CURSED_TOREX.get(),
                context -> new LeafiaTorexRenderer(context));
    }

    @Override
    public void registerFlywheelVisualizers() {
        if (Platform.isModLoaded("crankshaft"))
            SimpleEntityVisualizer.builder(CursedEntities.ENTITY_CURSED_TOREX.get())
                    .factory(LeafiaTorexVisual::new)
                    .apply();
    }
}
