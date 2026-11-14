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
import com.leafia.client.CursedItemVisuals;
import com.leafia.client.model.CatwalkRailingModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

public record CatwalkRailingItemModel(Identifier base) implements ItemModel.Unbaked {
    public static final MapCodec<CatwalkRailingItemModel> MAP_CODEC =
            Identifier.CODEC
                    .fieldOf("base")
                    .xmap(CatwalkRailingItemModel::new, CatwalkRailingItemModel::base);
    public static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/_integrated/decoration/catwalks/railings/curved.png");
    private static final List<String> PARTS =
            List.of(
                    "curve_nXnZ",
                    "curve_nXpZ",
                    "curve_pXnZ",
                    "curve_pXpZ",
                    "post_nX",
                    "post_nZ",
                    "post_pX",
                    "post_pZ");
    private static final ItemTransform THIRD = transform(70, -45, 0, 0, 2 / 16F, 0, .375F),
            FIRST = transform(0, 45, 0, 0, 0, 0, .4F),
            HEAD = transform(0, 90, 0, 0, 0, 0, 1),
            GUI = transform(30, -45, 0, 0, 0, 0, .625F),
            GROUND = transform(0, 0, 0, 0, -.25F, 0, .25F),
            FIXED = transform(0, 90, 0, 0, -.035F, .03125F, .625F);

    public static void register(
            BiConsumer<Identifier, MapCodec<? extends ItemModel.Unbaked>> registrar) {
        var id = Identifier.parse("leafia:catwalk_railing_curved");
        registrar.accept(id, MAP_CODEC);
        CursedItemVisuals.include(id);
    }

    private static ItemTransform transform(
            float rx, float ry, float rz, float tx, float ty, float tz, float scale) {
        return new ItemTransform(
                new Vector3f(rx, ry, rz),
                new Vector3f(tx, ty, tz),
                new Vector3f(scale, scale, scale));
    }

    public static Map<ItemDisplayContext, Matrix4f> poses() {
        var poses = new EnumMap<ItemDisplayContext, Matrix4f>(ItemDisplayContext.class);
        for (var context : ItemDisplayContext.values()) {
            if (context == ItemDisplayContext.ON_SHELF) continue;
            var transform =
                    switch (context) {
                        case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> THIRD;
                        case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND -> FIRST;
                        case HEAD -> HEAD;
                        case GUI -> GUI;
                        case GROUND -> GROUND;
                        case FIXED -> FIXED;
                        default -> ItemTransform.NO_TRANSFORM;
                    };
            var pose = new PoseStack();
            pose.translate(.5F, .5F, .5F);
            transform.apply(context.leftHand(), pose.last());
            pose.translate(0, -.75F, 0);
            pose.scale(.75F, .75F, .75F);
            pose.mulPose(new Matrix4f().rotationY((float) Math.PI));
            poses.put(context, new Matrix4f(pose.last().pose()));
        }
        poses.put(
                ItemDisplayContext.ON_SHELF,
                new Matrix4f()
                        .translation(.5F, .5F, .5F)
                        .rotateY((float) Math.PI)
                        .scale(2)
                        .mul(
                                new Matrix4f()
                                        .translation(-.5F, -.5F, -.5F)
                                        .mul(poses.get(ItemDisplayContext.FIXED))));
        return poses;
    }

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transform) {
        var draws =
                PARTS.stream()
                        .map(part -> new MeshItemRenderer.Draw(part, new Vector3f()))
                        .toList();
        var unbaked =
                new MeshItemRenderer.Unbaked(
                        base,
                        CatwalkRailingModel.MESH,
                        true,
                        false,
                        true,
                        Optional.empty(),
                        List.of(draws),
                        List.of(TEXTURE),
                        Optional.empty(),
                        Optional.empty(),
                        Optional.empty());
        var renderer =
                (MeshItemRenderer)
                        ((DynamicSpecialWrapper<?>) unbaked.bake(context, transform)).renderer();
        return new DynamicSpecialWrapper<>(
                renderer,
                (stack, display, owner) -> null,
                false,
                DynamicSpecialWrapper.properties(context, base),
                poses(),
                transform);
    }

    @Override
    public MapCodec<? extends ItemModel.Unbaked> type() {
        return MAP_CODEC;
    }
}
