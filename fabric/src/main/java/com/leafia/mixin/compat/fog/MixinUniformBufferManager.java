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

package com.leafia.mixin.compat.fog;

import com.leafia.client.render.SodiumFogBridge;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.caffeinemc.mods.sodium.client.render.chunk.ChunkRenderMatrices;
import net.caffeinemc.mods.sodium.client.render.chunk.UniformBufferManager;
import net.caffeinemc.mods.sodium.client.util.FogParameters;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Pseudo
@Mixin(value = UniformBufferManager.class, remap = false)
public abstract class MixinUniformBufferManager {
    @Coerce
    @ModifyExpressionValue(
            method = "update",
            at =
                    @At(
                            value = "NEW",
                            target =
                                    "net/caffeinemc/mods/sodium/client/render/chunk/UniformBufferManager$GlobalUniforms"))
    private Object leafia$frameSnapshot(
            @Coerce Object original, ChunkRenderMatrices matrices, FogParameters parameters) {
        return SodiumFogBridge.project(
                original,
                ((com.leafia.client.render.BoundTerrainFog) (java.lang.Object) (parameters)));
    }
}
