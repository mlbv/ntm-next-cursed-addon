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
import com.hbm.client.render.flywheel.PackedQuadMesh;
import com.hbm.render.loader.HFRWavefrontObject;
import com.leafia.blockentity.machine.pwr.PWRDebrisKind;
import dev.engine_room.flywheel.lib.model.RetexturedMesh;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public final class PWRDebrisMeshes {
    public record Part(int id, @Nullable Direction face) {}

    public record Loaded(HFRWavefrontObject mesh, List<Part> parts, boolean repeating) {}

    private record ModelKey(PWRDebrisKind kind, int part, TextureAtlasSprite sprite) {}

    private static final RendererReloadCache<PWRDebrisKind, Loaded> MESHES =
            new RendererReloadCache<>(PWRDebrisMeshes::load);
    private static final RendererReloadCache<ModelKey, MeshPart> MODELS =
            new RendererReloadCache<>(
                    key -> {
                        var loaded = get(key.kind);
                        boolean atlas = PWRWreckSkins.atlas(key.sprite, loaded.repeating);
                        Identifier texture =
                                atlas
                                        ? key.sprite.atlasLocation()
                                        : key.sprite.isAnimated()
                                                ? PWRSpriteRepeats.request(key.sprite).id()
                                                : PWRWreckSkins.file(key.sprite);
                        var mesh = PackedQuadMesh.of(loaded.mesh, key.part);
                        return MeshPart.create(
                                atlas ? new RetexturedMesh(mesh, key.sprite) : mesh,
                                MeshPart.litCutout(texture));
                    });

    private PWRDebrisMeshes() {}

    public static Loaded get(PWRDebrisKind kind) {
        return MESHES.get(kind);
    }

    public static MeshPart model(PWRDebrisKind kind, int part, TextureAtlasSprite sprite) {
        return MODELS.get(new ModelKey(kind, part, sprite));
    }

    private static Loaded load(PWRDebrisKind kind) {
        var path =
                switch (kind) {
                    case BLANK -> "blank_unwrap";
                    case CONCRETE -> "concrete_unwrap";
                    case SHRAPNEL -> "shrapnel";
                    case GRAPHITE -> null;
                    case CONTROL_FRAME -> "control_frame";
                    case CONTROL_ROD -> "control_rod";
                    case CHANNEL_1X -> "channel1x";
                    case CHANNEL_3X -> "channel3x";
                };
        var id =
                path == null
                        ? Identifier.parse("hbm:models/projectiles/deb_graphite.obj")
                        : Identifier.parse("leafia:models/leafia/pwrdebris/" + path + ".obj");
        var mesh = Meshes.flatShaded(Meshes.load(id));
        var parts = new ArrayList<Part>();
        switch (kind) {
            case CHANNEL_1X, CHANNEL_3X, CONTROL_FRAME, CONTROL_ROD -> {
                parts.add(new Part(mesh.partId("SIDE"), null));
                parts.add(new Part(mesh.partId("TOP"), Direction.UP));
            }
            default -> {
                for (int i = 0; i < mesh.groups.length; i++) parts.add(new Part(i, null));
            }
        }
        var claimed = new boolean[mesh.groups.length];
        boolean repeating = false;
        for (var part : parts) {
            if (claimed[part.id])
                throw new IllegalArgumentException("Duplicate PWR debris mesh part " + id);
            claimed[part.id] = true;
            var quads = mesh.groups[part.id].quads(true);
            for (int at = 0; at < quads.length; at += 8)
                repeating |=
                        quads[at + 3] < 0
                                || quads[at + 3] > 1
                                || quads[at + 4] < 0
                                || quads[at + 4] > 1;
        }
        for (int i = 0; i < claimed.length; i++)
            if (!claimed[i])
                throw new IllegalArgumentException(
                        "Unclaimed PWR debris part " + id + " " + mesh.groups[i].name);
        return new Loaded(mesh, List.copyOf(parts), repeating);
    }
}
