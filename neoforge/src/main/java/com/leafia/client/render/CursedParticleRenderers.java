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

import com.hbm.client.particle.FogQuadMesh;
import com.hbm.client.render.ParticleRenderTypes;
import com.hbm.particle.QuadParticleGroup;
import com.hbm.util.RegistryUtil;
import com.leafia.client.particle.MeteorSmokeParticle;
import com.leafia.particle.BalefireLavaParticle;
import com.leafia.particle.BalefireParticle;
import com.leafia.particle.FireKParticle;
import com.leafia.particle.FireLavaKParticle;
import dev.engine_room.flywheel.api.material.CardinalLightingMode;
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.material.WriteMask;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.material.FogShaders;
import dev.engine_room.flywheel.lib.material.LightShaders;
import dev.engine_room.flywheel.lib.material.SimpleCutoutShader;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.model.SingleMeshModel;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.Identifier;

public final class CursedParticleRenderers {
    public static final Identifier BALEFIRE_TEXTURE =
            Identifier.parse("leafia:textures/particle/leafia/particle_balefire.png");
    public static final Identifier BALEFIRE_LAVA_TEXTURE =
            Identifier.parse("leafia:textures/particle/leafia/particle_balelava.png");
    public static final Identifier FIRE_K_TEXTURE =
            Identifier.parse("leafia:textures/particle/leafia/particle_fire_k.png");
    public static final Identifier FIRE_LAVA_K_TEXTURE =
            Identifier.parse("leafia:textures/particle/leafia/particle_lava_k.png");

    private CursedParticleRenderers() {}

    public static ParticleProvider<SimpleParticleType> balefireProvider() {
        return (options, level, x, y, z, xa, ya, za, random) ->
                new BalefireParticle(level, x, y, z);
    }

    public static ParticleProvider<SimpleParticleType> balefireLavaProvider() {
        return (options, level, x, y, z, xa, ya, za, random) ->
                new BalefireLavaParticle(level, x, y, z);
    }

    public static ParticleProvider<SimpleParticleType> fireProvider() {
        return (options, level, x, y, z, xa, ya, za, random) -> new FireKParticle(level, x, y, z);
    }

    public static ParticleProvider<SimpleParticleType> fireLavaProvider() {
        return (options, level, x, y, z, xa, ya, za, random) ->
                new FireLavaKParticle(level, x, y, z);
    }

    public static void forEachGroup(
            BiConsumer<ParticleRenderType, Function<ParticleEngine, ParticleGroup<?>>> registrar) {
        registrar.accept(
                MeteorSmokeParticle.GROUP,
                engine ->
                        new QuadParticleGroup(
                                engine,
                                ParticleRenderTypes.litTranslucent(MeteorSmokeParticle.TEXTURE)));
        registrar.accept(
                BalefireParticle.GROUP,
                engine ->
                        new QuadParticleGroup(
                                engine, ParticleRenderTypes.litTranslucent(BALEFIRE_TEXTURE)));
        registrar.accept(
                BalefireLavaParticle.GROUP,
                engine ->
                        new QuadParticleGroup(
                                engine, ParticleRenderTypes.litTranslucent(BALEFIRE_LAVA_TEXTURE)));
        registrar.accept(
                FireKParticle.GROUP,
                engine ->
                        new QuadParticleGroup(
                                engine, ParticleRenderTypes.litTranslucent(FIRE_K_TEXTURE)));
        registrar.accept(
                FireLavaKParticle.GROUP,
                engine ->
                        new QuadParticleGroup(
                                engine, ParticleRenderTypes.litTranslucent(FIRE_LAVA_K_TEXTURE)));
    }

    public static Model balefireModel() {
        return Models.BALEFIRE;
    }

    public static Model model() {
        return Models.LAVA;
    }

    public static Model fireModel() {
        return Models.FIRE;
    }

    public static Model fireLavaModel() {
        return Models.FIRE_LAVA;
    }

    private static Model model(Identifier texture) {
        return new SingleMeshModel(
                FogQuadMesh.INSTANCE,
                SimpleMaterial.builder()
                        .texture(texture)
                        .mipmap(false)
                        .useOverlay(false)
                        .transparency(Transparency.ORDER_INDEPENDENT)
                        .writeMask(WriteMask.COLOR)
                        .cutout(new SimpleCutoutShader(RegistryUtil.id("cutout/zero.glsl")))
                        .light(LightShaders.FLAT)
                        .useLight(true)
                        .ambientOcclusion(false)
                        .cardinalLightingMode(CardinalLightingMode.OFF)
                        .backfaceCulling(false)
                        .fog(FogShaders.LINEAR)
                        .build());
    }

    private static final class Models {
        private static final Model BALEFIRE = model(BALEFIRE_TEXTURE),
                LAVA = model(BALEFIRE_LAVA_TEXTURE),
                FIRE = model(FIRE_K_TEXTURE),
                FIRE_LAVA = model(FIRE_LAVA_K_TEXTURE);
    }
}
