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

import com.hbm.client.model.Meshes;
import com.hbm.client.render.flywheel.MeshPart;
import com.hbm.render.loader.GroupObject;
import com.hbm.render.loader.HFRWavefrontObject;
import dev.engine_room.flywheel.api.material.CardinalLightingMode;
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.material.CutoutShaders;
import dev.engine_room.flywheel.lib.material.LightShaders;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import dev.engine_room.flywheel.lib.util.ShaderWarmupRegistry;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public final class ElevatorMeshes {
    public static final Identifier SUPPORT = texture("support"),
            ROPE = texture("rope"),
            STEEL = Identifier.parse("hbm:textures/block/block_steel.png"),
            CONCRETE = Identifier.parse("hbm:textures/block/concrete_ext_machine.png");
    private static final RendererReloadCache<String, HFRWavefrontObject> SOURCES =
            new RendererReloadCache<>(
                    name ->
                            Meshes.load(
                                    Identifier.parse(
                                            "leafia:models/leafia/elevators/" + name + ".obj")));
    private static final RendererReloadCache<Key, Model> MODELS =
            new RendererReloadCache<>(ElevatorMeshes::create);

    private static Model create(Key key) {
        var material =
                material(key.unlit(), key.item(), key.gui(), key.cull())
                        .texture(key.texture())
                        .build();
        return MeshPart.obj(group(key), true, material).model();
    }

    public static void registerWarmupVariants() {
        for (boolean unlit : new boolean[] {false, true})
            ShaderWarmupRegistry.register(material(unlit, true, false, true).variant());
    }

    private static SimpleMaterial.Builder material(
            boolean unlit, boolean item, boolean gui, boolean cull) {
        return SimpleMaterial.builder()
                .mipmap(false)
                .cutout(CutoutShaders.ONE_TENTH)
                .light(LightShaders.SMOOTH)
                .useLight(!unlit)
                .useOverlay(false)
                .ambientOcclusion(false)
                .cardinalLightingMode(
                        unlit ? CardinalLightingMode.OFF : CardinalLightingMode.ENTITY)
                .backfaceCulling(cull)
                .transparency(
                        item
                                ? (gui
                                        ? Transparency.TRANSLUCENT
                                        : Transparency.TRANSLUCENT_ALPHA_REPLACE)
                                : Transparency.OPAQUE);
    }

    private static final GroupObject QUAD =
            GroupObject.ofPosUv(
                    "elevator panel",
                    new float[] {0, 0, 0, 0, 1, 1, 0, 0, 1, 1, 1, 1, 0, 1, 0, 0, 1, 0, 0, 0});
    private static final GroupObject CABLE =
            GroupObject.ofPosUv(
                    "elevator rope",
                    new float[] {
                        -.5F, 0, .5F, 0, 1, .5F, 0, .5F, 1, 1, .5F, 1, .5F, 1, 0, -.5F, 1, .5F, 0,
                                0,
                        .5F, 0, -.5F, 0, 1, -.5F, 0, -.5F, 1, 1, -.5F, 1, -.5F, 1, 0, .5F, 1, -.5F,
                                0, 0,
                        -.5F, 0, -.5F, 0, 1, -.5F, 0, .5F, 1, 1, -.5F, 1, .5F, 1, 0, -.5F, 1, -.5F,
                                0, 0,
                        .5F, 0, .5F, 0, 1, .5F, 0, -.5F, 1, 1, .5F, 1, -.5F, 1, 0, .5F, 1, .5F, 0, 0
                    });

    private ElevatorMeshes() {}

    public static Identifier texture(String name) {
        return Identifier.parse("leafia:textures/models/leafia/elevator/" + name + ".png");
    }

    public static Identifier digit(boolean skylift, char digit) {
        char lower = Character.toLowerCase(digit);
        if ("0123456789-lrbe".indexOf(lower) < 0)
            return texture((skylift ? "skylift" : "s6") + "/indicator/off");
        return texture((skylift ? "skylift" : "s6") + "/indicator/" + lower);
    }

    public static HFRWavefrontObject source(String name) {
        return SOURCES.get(name);
    }

    public static GroupObject group(Key key) {
        return switch (key.source()) {
            case "quad" -> QUAD;
            case "cable" -> CABLE;
            default -> {
                var source = source(key.source());
                yield source.groups[source.partId(key.part())];
            }
        };
    }

    public static Model model(Key key) {
        return MODELS.get(key);
    }

    public static RenderType nativeType(Key key) {
        if (key.item())
            return ElevatorRenderTypes.item(key.texture(), key.unlit(), key.gui(), key.cull());
        return key.unlit()
                ? ElevatorRenderTypes.unlit(key.texture())
                : RenderTypes.entityCutoutCull(key.texture());
    }

    public record Key(
            String source,
            String part,
            Identifier texture,
            boolean unlit,
            boolean item,
            boolean gui,
            boolean cull) {
        public Key(String source, String part, Identifier texture, boolean unlit) {
            this(source, part, texture, unlit, false, false, true);
        }

        public Key item(boolean gui, boolean cull, boolean unlit) {
            return new Key(source, part, texture, this.unlit || unlit, true, gui, cull);
        }
    }
}
