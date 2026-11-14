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
import com.leafia.items.weapon.CursedShieldKind;
import dev.engine_room.flywheel.api.model.Model;
import java.util.Set;
import net.minecraft.resources.Identifier;

public final class ShieldMeshes {
    public static final Identifier MESH = Identifier.parse("leafia:models/shield_kms.obj");
    private static volatile Parts parts;

    public record Parts(HFRWavefrontObject mesh, MeshPart[] groups) {}

    private ShieldMeshes() {}

    public static Parts parts() {
        var loaded = parts;
        if (loaded != null) return loaded;
        var mesh = Meshes.load(MESH);
        if (mesh.groups.length != 4
                || !Set.copyOf(mesh.getGroupNames())
                        .equals(Set.of("cube.001", "cube.002", "cube.003", "cube.004")))
            throw new IllegalStateException("Unexpected KMS shield parts " + mesh.getGroupNames());
        loaded =
                new Parts(
                        mesh,
                        MeshPart.objParts(
                                mesh,
                                MeshPart.litCutout(
                                        Identifier.parse(
                                                "leafia:textures/_integrated/items/shields/mysticite.png"))));
        parts = loaded;
        return loaded;
    }

    public static HFRWavefrontObject mesh(CursedShieldKind kind) {
        return kind.dash() ? parts().mesh() : OrdinaryShieldMeshes.mesh();
    }

    public static Model[] models(Identifier texture, CursedShieldKind kind) {
        var groups =
                kind.dash()
                        ? parts().groups()
                        : MeshPart.objParts(
                                OrdinaryShieldMeshes.mesh(), MeshPart.litCutout(texture));
        var result = new Model[groups.length];
        var material = MeshPart.litCutout(texture);
        for (int i = 0; i < result.length; i++)
            result[i] = groups[i].withMaterial(material).model();
        return result;
    }

    public static void reload() {
        parts = null;
        ShieldTextures.reload();
    }
}
