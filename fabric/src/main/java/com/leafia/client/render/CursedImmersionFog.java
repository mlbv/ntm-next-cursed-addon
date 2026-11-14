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

import com.hbm.platform.Platform;
import com.leafia.inventory.fluid.CursedImmersionFluid;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jspecify.annotations.Nullable;

public final class CursedImmersionFog {
    private CursedImmersionFog() {}

    public static void init() {
        FogOverrides.register(CursedImmersionFog::select);
        if (!Platform.isModLoaded("hbmspace") && Platform.isModLoaded("distanthorizons"))
            DistantHorizonsFog.install();
    }

    public static FogOverrides.@Nullable Selection select(ClientLevel level, Camera camera) {
        var pos = camera.blockPosition();
        var chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk == null) return null;
        var state = chunk.getBlockState(pos);
        if (!(state.getBlock() instanceof CursedImmersionFluid fluid)) return null;
        double height = fluid.immersionHeight(state, level, pos);
        if (height <= 0 || camera.position().y >= pos.getY() + height) return null;
        var rgb = fluid.immersionFogColor();
        float density = fluid.immersionFogDensity();
        return new FogOverrides.Selection(
                (float) rgb.x, (float) rgb.y, (float) rgb.z, density, density < 0);
    }
}
