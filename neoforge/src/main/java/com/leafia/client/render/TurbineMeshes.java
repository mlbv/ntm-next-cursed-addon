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
import com.leafia.blockentity.machine.turbine.TurbinePart;
import dev.engine_room.flywheel.api.material.Material;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import java.util.Set;
import net.minecraft.resources.Identifier;

public final class TurbineMeshes {
    public static final Identifier EXPORT =
            Identifier.parse("leafia:models/modular_turbines/export.obj");
    public static final Identifier FLYWHEEL =
            Identifier.parse("leafia:models/modular_turbines/flywheel.obj");
    public static final Identifier GENERATOR =
            Identifier.parse("leafia:models/modular_turbines/gen3x3.obj");
    public static final Identifier HARDWARE =
            Identifier.parse("leafia:textures/_integrated/machines/modular_turbines/texture1.png");
    public static final Identifier SOLID = Identifier.parse("leafia:textures/solid.png");
    public static final String[] FLYWHEEL_PARTS = {
        "Flywheel2x2",
        "Flywheel2x2.001",
        "Flywheel3x3",
        "Flywheel3x3.001",
        "Flywheel5x5",
        "Flywheel5x5.001",
        "Flywheel7x7",
        "Flywheel7x7.001",
        "Flywheel9x9",
        "Flywheel9x9.001"
    };
    private static final Set<String> EXPORT_PARTS =
            Set.of(
                    "Shaft",
                    "Block2_3",
                    "Tube2",
                    "Tube5",
                    "Block5",
                    "Block7",
                    "Block9",
                    "Tube7",
                    "Tube9",
                    "Tube9.001",
                    "Tube7.001",
                    "Tube5.001",
                    "Tube3.001",
                    "Tube2.001",
                    "Core",
                    "Blades");
    private static volatile Parts parts;

    public record Parts(
            HFRWavefrontObject mesh,
            HFRWavefrontObject flywheel,
            int shaftId,
            int bladeId,
            int[] wheelIds,
            Model shaft,
            Model blades,
            Model[] wheels) {}

    private TurbineMeshes() {}

    public static Identifier skin(TurbinePart.Skin skin) {
        return Identifier.parse(
                "leafia:textures/_integrated/machines/modular_turbines/texture0"
                        + switch (skin) {
                            case DEFAULT -> "";
                            case GLASS -> "_glass";
                            case SMOOTH -> "_smooth";
                            case GLASS_SMOOTH -> "_glass_smooth";
                        }
                        + ".png");
    }

    public static int wheelIndex(int size) {
        return switch (size) {
            case 2 -> 0;
            case 3 -> 2;
            case 5 -> 4;
            case 7 -> 6;
            case 9 -> 8;
            default -> throw new IllegalArgumentException("Invalid flywheel size " + size);
        };
    }

    public static Parts parts() {
        var loaded = parts;
        if (loaded != null) return loaded;
        var mesh = Meshes.load(EXPORT);
        var wheel = Meshes.load(FLYWHEEL);
        if (mesh.groups.length != EXPORT_PARTS.size()
                || !Set.copyOf(mesh.getGroupNames()).equals(EXPORT_PARTS))
            throw new IllegalStateException(
                    "Unexpected turbine component mesh groups " + mesh.getGroupNames());
        if (wheel.groups.length != FLYWHEEL_PARTS.length
                || !Set.copyOf(wheel.getGroupNames()).equals(Set.of(FLYWHEEL_PARTS)))
            throw new IllegalStateException(
                    "Unexpected turbine flywheel groups " + wheel.getGroupNames());
        Material hardware = MeshPart.litCutout(HARDWARE);
        Model shaft = MeshPart.obj(mesh.groups[mesh.partId("Shaft")], true, hardware).model();
        Model blades =
                MeshPart.obj(
                                mesh.groups[mesh.partId("Blades")],
                                true,
                                SimpleMaterial.builderOf(hardware).backfaceCulling(false).build())
                        .model();
        Model[] wheels = new Model[FLYWHEEL_PARTS.length];
        int[] ids = new int[wheels.length];
        for (int i = 0; i < wheels.length; i++) {
            ids[i] = wheel.partId(FLYWHEEL_PARTS[i]);
            wheels[i] = MeshPart.obj(wheel.groups[ids[i]], true, MeshPart.litCutout(SOLID)).model();
        }
        loaded =
                new Parts(
                        mesh,
                        wheel,
                        mesh.partId("Shaft"),
                        mesh.partId("Blades"),
                        ids,
                        shaft,
                        blades,
                        wheels);
        parts = loaded;
        return loaded;
    }

    public static void reload() {
        parts = null;
    }
}
