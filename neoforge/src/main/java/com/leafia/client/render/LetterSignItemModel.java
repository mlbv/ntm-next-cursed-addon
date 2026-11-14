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
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public record LetterSignItemModel(
        Identifier base, String letter, Map<ItemDisplayContext, Matrix4fc> poses)
        implements ItemModel.Unbaked {
    public static final MapCodec<LetterSignItemModel> MAP_CODEC =
            RecordCodecBuilder.mapCodec(
                    instance ->
                            instance.group(
                                            Identifier.CODEC
                                                    .fieldOf("base")
                                                    .forGetter(LetterSignItemModel::base),
                                            Codec.STRING
                                                    .fieldOf("letter")
                                                    .forGetter(LetterSignItemModel::letter),
                                            Codec.unboundedMap(
                                                            ItemDisplayContext.CODEC,
                                                            ExtraCodecs.MATRIX4F)
                                                    .fieldOf("poses")
                                                    .forGetter(LetterSignItemModel::poses))
                                    .apply(instance, LetterSignItemModel::new));

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
        var local = new EnumMap<ItemDisplayContext, Matrix4f>(ItemDisplayContext.class);
        poses.forEach((display, pose) -> local.put(display, new Matrix4f(pose)));
        return new DynamicSpecialWrapper<>(
                new LetterSignItemRenderer(letter),
                (stack, display, owner) -> display,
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
