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

package com.leafia.fabric.fluid;

import com.leafia.inventory.fluid.CursedPlacedFluids;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;

public final class CursedFabricPlacedFluidClient {
    private CursedFabricPlacedFluidClient() {}

    public static void initialize() {
        for (var handle : CursedPlacedFluids.FINITE_FLUIDS) {
            var fluid = handle.get();
            FluidRenderingRegistry.register(
                    fluid,
                    new FluidModel.Unbaked(
                            new Material(fluid.spec().still(), true),
                            new Material(fluid.spec().flowing(), true),
                            null,
                            null));
        }
    }
}
