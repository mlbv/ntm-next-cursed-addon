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
import com.hbm.client.render.flywheel.EffectVisuals;
import com.hbm.particle.QuadParticleGroup;
import com.leafia.client.particle.DfcMeshParticle;
import com.leafia.client.particle.DfcQuadParticle;
import com.leafia.particle.DfcMeshParticleGroup;
import dev.engine_room.flywheel.api.material.*;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.material.*;
import dev.engine_room.flywheel.lib.model.SingleMeshModel;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import java.util.function.*;
import net.minecraft.client.particle.*;
import net.minecraft.resources.Identifier;

public final class DfcParticleRenderers {
    private static final Identifier
            BASE = Identifier.parse("hbm:textures/particle/particle_base.png"),
            GLOW = Identifier.parse("leafia:textures/particle/glow.png"),
            OVERCHARGE = Identifier.parse("leafia:textures/particle/overcharge.png");
    private static final RendererReloadCache<DfcQuadParticle.Kind, Model> MODELS =
            new RendererReloadCache<>(
                    kind -> {
                        boolean lit =
                                kind == DfcQuadParticle.Kind.CLOUD
                                        || kind == DfcQuadParticle.Kind.VACUUM;
                        return new SingleMeshModel(
                                FogQuadMesh.INSTANCE,
                                SimpleMaterial.builder()
                                        .texture(texture(kind))
                                        .mipmap(false)
                                        .cutout(CutoutShaders.OFF)
                                        .light(lit ? LightShaders.FLAT : LightShaders.NONE)
                                        .useLight(lit)
                                        .useOverlay(false)
                                        .ambientOcclusion(false)
                                        .cardinalLightingMode(CardinalLightingMode.OFF)
                                        .backfaceCulling(false)
                                        .transparency(
                                                kind == DfcQuadParticle.Kind.VACUUM
                                                        ? Transparency.ORDER_INDEPENDENT
                                                        : Transparency.ORDER_INDEPENDENT_ADDITIVE)
                                        .writeMask(WriteMask.COLOR)
                                        .fog(EffectVisuals.FADE)
                                        .build());
                    });

    private DfcParticleRenderers() {}

    private static Identifier texture(DfcQuadParticle.Kind kind) {
        return switch (kind) {
            case CHARGE -> GLOW;
            case OVERCHARGE -> OVERCHARGE;
            default -> BASE;
        };
    }

    public static Model model(DfcQuadParticle.Kind kind) {
        return MODELS.get(kind);
    }

    public static void forEachGroup(
            BiConsumer<ParticleRenderType, Function<ParticleEngine, ParticleGroup<?>>> registrar) {
        registrar.accept(DfcMeshParticle.GROUP, DfcMeshParticleGroup::new);
        registrar.accept(
                DfcQuadParticle.CHARGE,
                engine -> new QuadParticleGroup(engine, DfcRenderTypes.additive(GLOW)));
        registrar.accept(
                DfcQuadParticle.OVERCHARGE,
                engine -> new QuadParticleGroup(engine, DfcRenderTypes.additive(OVERCHARGE)));
        registrar.accept(
                DfcQuadParticle.CLOUD,
                engine -> new QuadParticleGroup(engine, DfcRenderTypes.additive(BASE)));
        registrar.accept(
                DfcQuadParticle.VACUUM,
                engine -> new QuadParticleGroup(engine, ParticleRenderTypes.litTranslucent(BASE)));
    }
}
