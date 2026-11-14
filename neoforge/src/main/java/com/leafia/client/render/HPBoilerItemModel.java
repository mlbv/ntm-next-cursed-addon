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

import com.mojang.serialization.MapCodec;
import java.util.EnumMap;
import java.util.List;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public record HPBoilerItemModel(Identifier base) implements ItemModel.Unbaked {
    public static final MapCodec<HPBoilerItemModel> MAP_CODEC =
            Identifier.CODEC.fieldOf("base").xmap(HPBoilerItemModel::new, HPBoilerItemModel::base);
    public static final Identifier
            MESH = Identifier.parse("leafia:models/machine/hp_boiler/boiler.obj"),
            TEXTURE =
                    Identifier.parse(
                            "leafia:textures/_integrated/fluids/ntmf/ngf_hpboiler/boiler.png");

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transform) {
        var poses = new EnumMap<ItemDisplayContext, Matrix4fc>(ItemDisplayContext.class);
        poses.putAll(LeafiaItemFrames.local(6.8, -.12, new Matrix4f().scaling(.5F)));
        return new ContextMeshItemModel(base, MESH, TEXTURE, poses, List.of())
                .bake(context, transform);
    }

    @Override
    public MapCodec<? extends ItemModel.Unbaked> type() {
        return MAP_CODEC;
    }
}
