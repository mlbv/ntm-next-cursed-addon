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
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

public record ContextMeshItemModel(
        Identifier base,
        Identifier mesh,
        Identifier texture,
        Map<ItemDisplayContext, Matrix4fc> poses,
        List<String> parts)
        implements ItemModel.Unbaked {
    public static final MapCodec<ContextMeshItemModel> MAP_CODEC =
            RecordCodecBuilder.mapCodec(
                    i ->
                            i.group(
                                            Identifier.CODEC
                                                    .fieldOf("base")
                                                    .forGetter(ContextMeshItemModel::base),
                                            Identifier.CODEC
                                                    .fieldOf("mesh")
                                                    .forGetter(ContextMeshItemModel::mesh),
                                            Identifier.CODEC
                                                    .fieldOf("texture")
                                                    .forGetter(ContextMeshItemModel::texture),
                                            Codec.unboundedMap(
                                                            ItemDisplayContext.CODEC,
                                                            ExtraCodecs.MATRIX4F)
                                                    .fieldOf("poses")
                                                    .forGetter(ContextMeshItemModel::poses),
                                            Codec.STRING
                                                    .listOf()
                                                    .optionalFieldOf("parts", List.of())
                                                    .forGetter(ContextMeshItemModel::parts))
                                    .apply(i, ContextMeshItemModel::new));

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
        List<List<MeshItemRenderer.Draw>> draws =
                parts.isEmpty()
                        ? List.of()
                        : List.of(
                                parts.stream()
                                        .map(
                                                part ->
                                                        new MeshItemRenderer.Draw(
                                                                part, new Vector3f()))
                                        .toList());
        var delegate =
                new MeshItemRenderer.Unbaked(
                        base,
                        mesh,
                        true,
                        false,
                        true,
                        Optional.empty(),
                        draws,
                        List.of(texture),
                        Optional.empty(),
                        Optional.empty(),
                        Optional.empty());
        var renderer =
                (MeshItemRenderer)
                        ((DynamicSpecialWrapper<?>) delegate.bake(context, transformation))
                                .renderer();
        var local = new EnumMap<ItemDisplayContext, Matrix4f>(ItemDisplayContext.class);
        poses.forEach((display, pose) -> local.put(display, new Matrix4f(pose)));
        return new DynamicSpecialWrapper<>(
                renderer,
                (stack, display, owner) -> new MeshItemRenderer.Argument(0, 0),
                false,
                DynamicSpecialWrapper.properties(context, base),
                local,
                transformation);
    }

    @Override
    public MapCodec<? extends ItemModel.Unbaked> type() {
        return MAP_CODEC;
    }
}
