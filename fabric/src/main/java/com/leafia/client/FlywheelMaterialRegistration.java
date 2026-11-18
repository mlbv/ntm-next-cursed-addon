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

import com.hbm.client.render.flywheel.FlywheelResources;
import com.hbm.platform.Platform;
import com.leafia.client.particle.NullVisual;
import com.leafia.client.render.ElevatorMeshes;
import com.leafia.client.render.FabricationRenderers;
import com.leafia.client.render.LeafiaFuelRenderers;
import com.leafia.client.render.RBMKSmokeRenderers;
import com.leafia.client.render.flywheel.ControlPanelVisual;

public final class FlywheelMaterialRegistration implements CursedClientRegistration {
    @Override
    public void registerFlywheelVisualizers() {
        if (!Platform.isModLoaded("crankshaft")) return;
        FlywheelResources.onInitialize(
                () -> {
                    RBMKSmokeRenderers.initModels();
                    FabricationRenderers.initModels();
                    NullVisual.initModels();
                    ControlPanelVisual.registerWarmupVariants();
                    ElevatorMeshes.registerWarmupVariants();
                    LeafiaFuelRenderers.registerWarmupVariants();
                });
    }
}
