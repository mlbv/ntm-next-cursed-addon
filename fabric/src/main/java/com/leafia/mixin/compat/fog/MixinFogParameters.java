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

import com.leafia.client.render.BoundTerrainFog;
import com.leafia.client.render.TerrainFogWriter;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import net.caffeinemc.mods.sodium.client.util.FogParameters;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(value = FogParameters.class, remap = false)
public abstract class MixinFogParameters implements BoundTerrainFog {
    @Shadow @Final @Mutable private float cullDistance;
    @Unique private float leafia$density;
    @Unique private int leafia$flags;
    @Unique private TerrainFogWriter leafia$writer;
    @Unique private GpuBuffer leafia$buffer;
    @Unique private long leafia$offset;
    @Unique private long leafia$length;
    @Unique private boolean leafia$cullOverridden;

    @Override
    public float leafia$density() {
        return leafia$density;
    }

    @Override
    public int leafia$flags() {
        return leafia$flags;
    }

    @Override
    public TerrainFogWriter leafia$writer() {
        return leafia$writer;
    }

    @Override
    public void leafia$writer(TerrainFogWriter writer) {
        leafia$writer = writer;
    }

    @Override
    public GpuBuffer leafia$buffer() {
        return leafia$buffer;
    }

    @Override
    public long leafia$offset() {
        return leafia$offset;
    }

    @Override
    public long leafia$length() {
        return leafia$length;
    }

    @Override
    public void leafia$cullDistance(float distance) {
        cullDistance = distance;
        leafia$cullOverridden = true;
    }

    @Override
    public boolean leafia$cullOverridden() {
        return leafia$cullOverridden;
    }

    @Override
    public void leafia$binding(GpuBuffer buffer, long offset, long length) {
        leafia$buffer = buffer;
        leafia$offset = offset;
        leafia$length = length;
    }

    @Override
    public void leafia$payload(float density, int flags) {
        leafia$density = density;
        leafia$flags = flags;
    }

    @Inject(
            method =
                    "<init>(Lorg/joml/Vector4f;Lnet/caffeinemc/mods/sodium/client/util/FogParameters;)V",
            at = @At("RETURN"))
    private void leafia$copyFrame(Vector4f color, FogParameters previous, CallbackInfo ci) {
        BoundTerrainFog source =
                ((com.leafia.client.render.BoundTerrainFog) (java.lang.Object) (previous));
        leafia$payload(source.leafia$density(), source.leafia$flags());
        leafia$writer = source.leafia$writer();
        leafia$binding(source.leafia$buffer(), source.leafia$offset(), source.leafia$length());
        leafia$cullOverridden = source.leafia$cullOverridden();
        if (leafia$cullOverridden) cullDistance = previous.cullDistance();
    }
}
