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
import java.util.Map;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;

public record LeafiaFuelItemModel(
        Identifier base, Identifier casing, boolean special, boolean shake, boolean retained)
        implements ItemModel.Unbaked {
    public static final MapCodec<LeafiaFuelItemModel> NATIVE = codec(false);
    public static final MapCodec<LeafiaFuelItemModel> RETAINED = codec(true);

    private static MapCodec<LeafiaFuelItemModel> codec(boolean retained) {
        return RecordCodecBuilder.mapCodec(
                i ->
                        i.group(
                                        Identifier.CODEC
                                                .fieldOf("base")
                                                .forGetter(LeafiaFuelItemModel::base),
                                        Identifier.CODEC
                                                .fieldOf("casing")
                                                .forGetter(LeafiaFuelItemModel::casing),
                                        Codec.BOOL
                                                .optionalFieldOf("special", false)
                                                .forGetter(LeafiaFuelItemModel::special),
                                        Codec.BOOL
                                                .optionalFieldOf("shake", false)
                                                .forGetter(LeafiaFuelItemModel::shake))
                                .apply(
                                        i,
                                        (base, casing, special, shake) ->
                                                new LeafiaFuelItemModel(
                                                        base, casing, special, shake, retained)));
    }

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
        resolver.markDependency(casing);
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
        var baker = context.blockModelBaker();
        var model = baker.getModel(casing);
        var slots = model.getTopTextureSlots();
        var draw =
                LeafiaFuelRenderer.casing(
                        model.bakeTopGeometry(slots, baker, BlockModelRotation.IDENTITY).getAll(),
                        special);
        var heat =
                baker.materials()
                        .get(
                                new Material(
                                        Identifier.parse("leafia:item/leafia/rod_leafia_overlay")),
                                base::toString)
                        .sprite();
        var baleHeat =
                baker.materials()
                        .get(
                                new Material(
                                        Identifier.parse(
                                                "leafia:item/leafia/rod_leafia_overlay_draconic")),
                                base::toString)
                        .sprite();
        if (retained && special)
            throw new IllegalArgumentException("Special fuel body requires native compositing");
        LeafiaFuelRenderer renderer =
                retained
                        ? new LeafiaFuelRenderer.Retained(draw, heat, baleHeat)
                        : new LeafiaFuelRenderer(draw, heat, baleHeat, special);
        var authored = DynamicSpecialWrapper.properties(context, base);
        var properties =
                new ModelRenderProperties(true, authored.particleMaterial(), authored.transforms());
        ItemModel world =
                new DynamicSpecialWrapper<>(
                        renderer,
                        renderer::argument,
                        (argument, display, fallback) ->
                                new Matrix4f().translate(argument.shakeX(), argument.shakeY(), 0),
                        shake,
                        properties,
                        Map.of(),
                        transformation);
        ItemModel inventory =
                new DynamicSpecialWrapper<>(
                        renderer,
                        (stack, display, owner) -> renderer.argument(stack, display, owner, true),
                        (argument, display, fallback) ->
                                new Matrix4f().translate(argument.shakeX(), argument.shakeY(), 0),
                        shake,
                        properties,
                        Map.of(),
                        transformation);
        return new Scoped(world, inventory);
    }

    private record Scoped(ItemModel world, ItemModel inventory) implements ItemModel {
        @Override
        public void update(
                ItemStackRenderState output,
                ItemStack stack,
                ItemModelResolver resolver,
                ItemDisplayContext display,
                @Nullable ClientLevel level,
                @Nullable ItemOwner owner,
                int seed) {
            (display == ItemDisplayContext.GUI && output instanceof TrackingItemStackRenderState
                            ? inventory
                            : world)
                    .update(output, stack, resolver, display, level, owner, seed);
        }
    }

    @Override
    public MapCodec<? extends ItemModel.Unbaked> type() {
        return retained ? RETAINED : NATIVE;
    }
}
