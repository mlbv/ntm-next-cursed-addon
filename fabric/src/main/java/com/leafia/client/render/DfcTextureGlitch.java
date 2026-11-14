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

import com.hbm.blockentity.machine.dfc.DfcChamberBlockEntity;
import com.hbm.util.GameTime;
import com.leafia.blockentity.machine.dfc.DfcCore;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.util.Optional;
import java.util.OptionalDouble;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public final class DfcTextureGlitch {
    private static final BindGroupLayout PARAMETERS =
            BindGroupLayout.builder()
                    .withUniform("DfcTextureGlitchParameters", UniformType.UNIFORM_BUFFER)
                    .build();
    public static final RenderPipeline PIPELINE =
            RenderPipeline.builder(RenderPipelines.POST_PROCESSING_SNIPPET)
                    .withLocation(Identifier.parse("leafia:pipeline/dfc_texture_glitch"))
                    .withVertexShader("core/screenquad")
                    .withFragmentShader(Identifier.parse("leafia:post/dfc_texture_glitch"))
                    .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
                    .withBindGroupLayout(PARAMETERS)
                    .withColorTargetState(ColorTargetState.DEFAULT)
                    .withCull(false)
                    .build();
    private static final RandomSource RANDOM = RandomSource.create();
    private static DfcChamberBlockEntity core;
    private static ClientLevel level;
    private static long lastTick = Long.MIN_VALUE;
    private static float randomU, randomV;
    private static TextureTarget swap;
    private static MappableRingBuffer parameters;

    private DfcTextureGlitch() {}

    public static void track(DfcChamberBlockEntity candidate) {
        var state = (DfcCore) ((java.lang.Object) (candidate));
        if (state.dfc$coreType() == 3 && state.dfc$temperature() >= 100) core = candidate;
    }

    public static void tick() {
        var client = Minecraft.getInstance();
        if (client.level != level) {
            level = client.level;
            lastTick = Long.MIN_VALUE;
            randomU = randomV = 0;
            if (core != null && core.getLevel() != level) core = null;
        }
        if (level == null || client.player == null || client.isPaused()) return;
        long tick = GameTime.ticks();
        if (tick == lastTick) return;
        lastTick = tick;
        if (!active()) {
            randomU = randomV = 0;
            return;
        }
        randomU = (float) RANDOM.nextGaussian() * .05F;
        randomV = (float) RANDOM.nextGaussian() * .05F;
        RANDOM.nextGaussian();
    }

    private static boolean active() {
        return core != null
                && !core.isRemoved()
                && core.getLevel() == level
                && DfcRuntimeData.enabled()
                && ((com.leafia.blockentity.machine.dfc.DfcCore) (core)).dfc$coreType() == 3
                && ((com.leafia.blockentity.machine.dfc.DfcCore) (core)).dfc$temperature() >= 100;
    }

    public static GpuTextureView presentation(GpuTextureView input) {
        var client = Minecraft.getInstance();
        if (client.level != level || client.player == null || !active()) return input;
        double distance = client.player.position().distanceTo(Vec3.atCenterOf(core.getBlockPos()));
        float fade = (float) Math.pow(Math.clamp(1 - (distance - 3) / 125, 0, 1), 12);
        float u = randomU * fade, v = randomV * fade;
        if (u == 0 && v == 0) return input;
        int width = input.getWidth(0), height = input.getHeight(0);
        if (swap == null || swap.width != width || swap.height != height) {
            if (swap != null) swap.destroyBuffers();
            swap =
                    new TextureTarget(
                            "DFC presentation texture glitch",
                            width,
                            height,
                            GpuFormat.RGBA8_UNORM,
                            null);
        }
        if (parameters == null)
            parameters =
                    new MappableRingBuffer(
                            () -> "DFC presentation texture offsets",
                            GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_MAP_WRITE,
                            16);
        var buffer = parameters.currentBuffer();
        try (var mapped = buffer.map(false, true)) {
            Std140Builder.intoBuffer(mapped.data()).putVec4(u, v, 0, 0);
        }
        try (var pass =
                RenderSystem.getDevice()
                        .createCommandEncoder()
                        .createRenderPass(
                                () -> "DFC presentation texture glitch",
                                swap.getColorTextureView(),
                                Optional.empty(),
                                null,
                                OptionalDouble.empty())) {
            pass.setPipeline(RenderSystem.getCompiledPipeline(PIPELINE));
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DfcTextureGlitchParameters", buffer);
            pass.setUniform(
                    "InSampler",
                    input,
                    RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
            pass.draw(3, 1, 0, 0);
        }
        parameters.rotate();
        return swap.getColorTextureView();
    }

    public static void close() {
        if (swap != null) {
            swap.destroyBuffers();
            swap = null;
        }
        if (parameters != null) {
            parameters.close();
            parameters = null;
        }
    }

    public static void clear() {
        core = null;
        level = null;
        lastTick = Long.MIN_VALUE;
        randomU = randomV = 0;
        close();
    }
}
