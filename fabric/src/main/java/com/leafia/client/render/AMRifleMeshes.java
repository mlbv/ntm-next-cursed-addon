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
import com.hbm.main.ResourceManager;
import com.hbm.render.item.weapon.sedna.WeaponItemRenderer;
import com.hbm.render.loader.HFRWavefrontObject;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.api.model.Model;
import java.util.Set;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public final class AMRifleMeshes {
    public static final Identifier
            MODEL = Identifier.parse("leafia:models/weapons/am_rifle/am_rifle.obj"),
            TEXTURE = Identifier.parse("leafia:textures/_integrated/weapons/am_rifle/am_rifle.png");
    public static final String[] NAMES = {
        "Gun", "Fan", "Scope", "Grip", "BarrelBase", "Barrel", "BarrelShotgun"
    };
    public final HFRWavefrontObject[] meshes;
    public final int[] ids;
    public final Identifier[] textures;
    public final Model[] models;
    public final RenderType[] types;

    public AMRifleMeshes() {
        var source = Meshes.load(MODEL);
        if (source.groups.length != 5
                || !Set.copyOf(source.getGroupNames())
                        .equals(Set.of("Gun", "Fan", "Grip", "BarrelBase", "Barrel")))
            throw new IllegalStateException(
                    "Unexpected AM rifle mesh partition " + source.getGroupNames());
        meshes =
                new HFRWavefrontObject[] {
                    source,
                    source,
                    ResourceManager.lilmac,
                    source,
                    source,
                    source,
                    ResourceManager.lasrifle_mods
                };
        ids = new int[NAMES.length];
        textures =
                new Identifier[] {
                    TEXTURE,
                    TEXTURE,
                    ResourceManager.lilmac_scope_tex,
                    ResourceManager.lasrifle_tex,
                    ResourceManager.lasrifle_tex,
                    ResourceManager.lasrifle_tex,
                    ResourceManager.lasrifle_mods_tex
                };
        models = new Model[NAMES.length];
        types = new RenderType[NAMES.length];
        for (int index = 0; index < NAMES.length; index++) {
            ids[index] = meshes[index].partId(NAMES[index]);
            models[index] =
                    MeshPart.obj(
                                    meshes[index].groups[ids[index]],
                                    true,
                                    MeshPart.litCutout(textures[index]))
                            .model();
            types[index] = RenderTypes.entityCutoutCull(textures[index]);
        }
    }

    public void submit(int index, PoseStack pose, SubmitNodeCollector collector, int light) {
        WeaponItemRenderer.submitPart(
                collector, pose, types[index], meshes[index], ids[index], light);
    }
}
