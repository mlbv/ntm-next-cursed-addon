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

import com.hbm.api.client.ShaderPacks;
import com.hbm.platform.Platform;
import com.leafia.client.render.FogOverrides;
import com.leafia.client.render.SodiumFogBridge;
import com.leafia.client.render.TerrainExpFog;
import com.leafia.client.render.TerrainFogPayload;
import com.leafia.client.render.TerrainFogWriter;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FogRenderer.class, priority = 900)
public abstract class MixinFogRenderer implements TerrainFogWriter {
    @Shadow @Final @Mutable public static int FOG_UBO_SIZE;
    @Shadow private static boolean fogEnabled;

    @Shadow
    public abstract GpuBufferSlice getBuffer(FogRenderer.FogMode mode);

    @Unique private float leafia$writtenDensity;
    @Unique private int leafia$writtenFlags;
    @Unique private FogOverrides.@Nullable Selection leafia$override;

    @Override
    public boolean leafia$fogEnabled() {
        return fogEnabled;
    }

    @Override
    public GpuBufferSlice leafia$worldFog() {
        return getBuffer(FogRenderer.FogMode.WORLD);
    }

    @Override
    public float leafia$writtenDensity() {
        return leafia$writtenDensity;
    }

    @Override
    public int leafia$writtenFlags() {
        return leafia$writtenFlags;
    }

    @ModifyExpressionValue(
            method = "setupFog",
            at = @At(value = "NEW", target = "net/minecraft/client/renderer/fog/FogData"))
    private FogData leafia$medium(
            FogData data,
            Camera camera,
            int renderDistance,
            DeltaTracker delta,
            float darkenWorld,
            ClientLevel level) {
        leafia$override = FogOverrides.select(level, camera);
        boolean exponential =
                leafia$override != null && leafia$override.density() >= 0 && !ShaderPacks.inUse();
        ((com.leafia.client.render.TerrainFogPayload) (data))
                .leafia$payload(
                        exponential ? leafia$override.density() : 0,
                        exponential ? TerrainExpFog.EXP : 0);
        return data;
    }

    @ModifyExpressionValue(
            method = "computeFogColor",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;redFloat(I)F"))
    private float leafia$baseRed(float original) {
        return leafia$override != null && leafia$override.baseColor()
                ? leafia$override.red()
                : original;
    }

    @ModifyExpressionValue(
            method = "computeFogColor",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;greenFloat(I)F"))
    private float leafia$baseGreen(float original) {
        return leafia$override != null && leafia$override.baseColor()
                ? leafia$override.green()
                : original;
    }

    @ModifyExpressionValue(
            method = "computeFogColor",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;blueFloat(I)F"))
    private float leafia$baseBlue(float original) {
        return leafia$override != null && leafia$override.baseColor()
                ? leafia$override.blue()
                : original;
    }

    @WrapOperation(
            method = "setupFog",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/renderer/fog/environment/FogEnvironment;setupFog(Lnet/minecraft/client/renderer/fog/FogData;Lnet/minecraft/client/Camera;Lnet/minecraft/client/multiplayer/ClientLevel;FLnet/minecraft/client/DeltaTracker;)V"))
    private void leafia$finalColor(
            FogEnvironment environment,
            FogData data,
            Camera camera,
            ClientLevel level,
            float distance,
            DeltaTracker delta,
            Operation<Void> original) {
        original.call(environment, data, camera, level, distance, delta);
        if (leafia$override != null && !leafia$override.baseColor())
            leafia$override.applyColor(data);
    }

    @Inject(method = "setupFog", at = @At("RETURN"), order = 1100)
    private void leafia$sodiumSnapshot(
            Camera camera,
            int distance,
            DeltaTracker delta,
            float darken,
            ClientLevel level,
            CallbackInfoReturnable<FogData> cir) {
        if (Platform.isModLoaded("sodium"))
            SodiumFogBridge.captureStored((FogRenderer) (Object) this, cir.getReturnValue());
    }

    @Inject(method = "updateBuffer(Lnet/minecraft/client/renderer/fog/FogData;)V", at = @At("HEAD"))
    private void leafia$captureWriter(FogData data, CallbackInfo ci) {
        TerrainExpFog.fogEnabled = fogEnabled;
        TerrainFogPayload payload = ((com.leafia.client.render.TerrainFogPayload) (data));
        leafia$writtenDensity = fogEnabled ? payload.leafia$density() : 0;
        leafia$writtenFlags = fogEnabled ? payload.leafia$flags() : 0;
    }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void leafia$appendFogSize(CallbackInfo ci) {
        assert FOG_UBO_SIZE == TerrainExpFog.NATIVE_PREFIX;
        FOG_UBO_SIZE = TerrainExpFog.NATIVE_SIZE;
    }

    @Inject(
            method = "updateBuffer(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V",
            at = @At("TAIL"))
    private void leafia$fogTail(
            ByteBuffer bytes,
            int offset,
            Vector4f color,
            float start,
            float end,
            float renderStart,
            float renderEnd,
            float skyEnd,
            float cloudEnd,
            CallbackInfo ci) {
        bytes.order(ByteOrder.nativeOrder())
                .putFloat(offset + TerrainExpFog.NATIVE_PREFIX, leafia$writtenDensity)
                .putInt(offset + TerrainExpFog.NATIVE_PREFIX + 4, leafia$writtenFlags);
        bytes.position(offset + TerrainExpFog.NATIVE_SIZE);
    }
}
