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

import com.hbm.client.render.DynamicSpecialWrapper;
import com.hbm.client.render.MeshItemRenderer;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

public record SPKItemModel(Identifier base) implements ItemModel.Unbaked {
    public static final MapCodec<SPKItemModel> MAP_CODEC =
            Identifier.CODEC.fieldOf("base").xmap(SPKItemModel::new, SPKItemModel::base);

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
        var draws =
                List.of("Core", "posX", "posZ", "negX", "negZ").stream()
                        .map(part -> new MeshItemRenderer.Draw(part, new Vector3f()))
                        .toList();
        var unbaked =
                new MeshItemRenderer.Unbaked(
                        base,
                        SPKCableRenderer.MESH,
                        true,
                        false,
                        true,
                        Optional.empty(),
                        List.of(draws),
                        List.of(SPKCableRenderer.TEXTURE),
                        Optional.empty(),
                        Optional.empty(),
                        Optional.empty());
        var mesh =
                (MeshItemRenderer)
                        ((DynamicSpecialWrapper<?>) unbaked.bake(context, transformation))
                                .renderer();
        return new DynamicSpecialWrapper<>(
                new SPKItemRenderer(mesh),
                (stack, display, owner) -> null,
                true,
                DynamicSpecialWrapper.properties(context, base),
                SPKItemFrames.local(),
                transformation);
    }

    @Override
    public MapCodec<? extends ItemModel.Unbaked> type() {
        return MAP_CODEC;
    }
}
