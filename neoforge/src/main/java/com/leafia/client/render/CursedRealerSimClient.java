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

import com.hbm.client.ClientRegistry;
import com.hbm.client.render.RBMKFuelRodRenderer;
import com.hbm.platform.Platform;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.client.CursedClientRegistration;
import com.leafia.client.render.flywheel.RBMKFuelGlowVisual;

public final class CursedRealerSimClient implements CursedClientRegistration {
    @Override
    public void registerBlockEntityRenderers(ClientRegistry.BlockEntityRendererRegistrar output) {
        output.accept(
                CursedBlockEntities.RBMK_REALERSIM.get(), context -> new RBMKFuelRodRenderer());
    }

    @Override
    public void registerEntityRenderers(ClientRegistry.EntityRendererRegistrar output) {}

    @Override
    public void registerFlywheelVisualizers() {
        if (Platform.isModLoaded("crankshaft")) RBMKFuelGlowVisual.register();
    }
}
