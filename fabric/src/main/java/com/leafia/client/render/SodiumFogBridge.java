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

import com.mojang.blaze3d.systems.RenderSystem;
import net.caffeinemc.mods.sodium.client.util.FogParameters;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;

public final class SodiumFogBridge {
    private SodiumFogBridge() {}

    public static void captureStored(FogRenderer renderer, FogData data) {
        capture(
                ((net.caffeinemc.mods.sodium.client.util.FogStorage) (renderer))
                        .sodium$getFogParameters(),
                ((com.leafia.client.render.TerrainFogPayload) (data)),
                ((com.leafia.client.render.TerrainFogWriter) (renderer)));
    }

    public static Object capture(
            Object original, TerrainFogPayload source, TerrainFogWriter writer) {
        FogParameters parameters = (FogParameters) original;
        BoundTerrainFog snapshot =
                ((com.leafia.client.render.BoundTerrainFog) (java.lang.Object) (parameters));
        boolean enabled = writer.leafia$fogEnabled();
        int flags = enabled ? source.leafia$flags() : 0;
        if ((flags & TerrainExpFog.EXP) != 0) {
            float cull =
                    (flags & TerrainExpFog.DARKNESS) != 0
                            ? Math.min(parameters.renderEnd(), parameters.environmentalEnd())
                            : parameters.renderEnd();
            snapshot.leafia$cullDistance(cull);
        }
        snapshot.leafia$payload(enabled ? source.leafia$density() : 0F, flags);
        snapshot.leafia$writer(writer);
        var buffer = writer.leafia$worldFog();
        snapshot.leafia$binding(buffer.buffer(), buffer.offset(), buffer.length());
        return parameters;
    }

    public static Object project(Object original, BoundTerrainFog source) {
        TerrainFogWriter writer = source.leafia$writer();
        if (writer != null) {
            var actual = RenderSystem.getShaderFog();
            assert actual.buffer() == source.leafia$buffer()
                    && actual.offset() == source.leafia$offset()
                    && actual.length() == source.leafia$length();
            assert Float.floatToIntBits(writer.leafia$writtenDensity())
                    == Float.floatToIntBits(source.leafia$density());
            assert writer.leafia$writtenFlags() == source.leafia$flags();
        } else {
            assert source.leafia$density() == 0F && source.leafia$flags() == 0;
        }
        ((TerrainFogPayload) original)
                .leafia$payload(source.leafia$density(), source.leafia$flags());
        return original;
    }
}
