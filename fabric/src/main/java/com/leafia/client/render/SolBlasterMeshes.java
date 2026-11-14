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
import com.hbm.render.loader.HFRWavefrontObject;
import dev.engine_room.flywheel.api.model.Model;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.resources.Identifier;

public final class SolBlasterMeshes {
    public static final Identifier MESH = Identifier.parse("leafia:models/solblaster.obj");
    public static final Identifier CHEMICAL =
            Identifier.parse("hbm:textures/block/models/machines/chemical_plant.png");
    public static final Identifier CONCRETE =
            Identifier.parse("hbm:textures/block/brick_concrete.png");
    public static final Identifier DUCRETE =
            Identifier.parse("hbm:textures/block/brick_ducrete.png");
    public static final Identifier DOOR =
            Identifier.parse("leafia:textures/_integrated/machines/crafting/solblaster/door.png");
    public static final Identifier ALTERNATE =
            Identifier.parse(
                    "leafia:textures/_integrated/decoration/doors/reactordoor/reactordoor.png");
    public static final Identifier CHARGE =
            Identifier.parse("leafia:textures/_integrated/machines/crafting/solblaster/charge.png");
    public static final Identifier STAIN =
            Identifier.parse("leafia:textures/_integrated/machines/crafting/solblaster/stain.png");
    public static final Identifier SOLID = Identifier.parse("leafia:textures/solid.png");
    public static final Set<String> BAKED =
            Set.of("Base", "Frame", "Containment", "ContainmentInside", "SolidBlack", "Stain");
    public static final Set<String> FLOAT_MATERIAL = Set.of("Hemisphere", "Tower");
    public static final String[] RUNTIME = {
        "Door",
        "DoorAlt",
        "Handle",
        "Hemisphere",
        "Tower",
        "Cover1",
        "Cover2",
        "Cover3",
        "Cover4",
        "Charge1",
        "Charge2",
        "Charge3",
        "Charge4"
    };
    private static volatile Parts parts;

    public record Parts(HFRWavefrontObject mesh, int[] ids, Model[] models) {}

    private SolBlasterMeshes() {}

    public static Identifier texture(String part) {
        return switch (part) {
            case "Base", "Frame" -> CHEMICAL;
            case "Containment" -> CONCRETE;
            case "ContainmentInside" -> DUCRETE;
            case "Door" -> DOOR;
            case "DoorAlt", "Handle" -> ALTERNATE;
            case "Charge1", "Charge2", "Charge3", "Charge4" -> CHARGE;
            case "Stain" -> STAIN;
            case "SolidBlack", "Hemisphere", "Tower", "Cover1", "Cover2", "Cover3", "Cover4" ->
                    SOLID;
            default -> throw new IllegalArgumentException("Unknown Sol Blaster part " + part);
        };
    }

    public static void requireGroups(HFRWavefrontObject mesh) {
        var expected = new HashSet<>(BAKED);
        expected.addAll(List.of(RUNTIME));
        if (mesh.groups.length != expected.size()
                || !Set.copyOf(mesh.getGroupNames()).equals(expected))
            throw new IllegalStateException(
                    "Unexpected Sol Blaster OBJ groups " + mesh.getGroupNames());
    }

    public static Parts parts() {
        var loaded = parts;
        if (loaded != null) return loaded;
        var mesh = Meshes.load(MESH);
        requireGroups(mesh);
        int[] ids = new int[RUNTIME.length];
        Model[] models = new Model[RUNTIME.length];
        for (int i = 0; i < RUNTIME.length; i++) {
            ids[i] = mesh.partId(RUNTIME[i]);
            models[i] =
                    MeshPart.obj(mesh.groups[ids[i]], true, MeshPart.litCutout(texture(RUNTIME[i])))
                            .model();
        }
        loaded = new Parts(mesh, ids, models);
        parts = loaded;
        return loaded;
    }

    public static void reload() {
        parts = null;
    }
}
