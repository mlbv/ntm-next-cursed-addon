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

package com.leafia.inventory.recipes;

import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class SolBlasterRecipe extends GenericRecipe {
    public enum Kind implements StringRepresentable {
        PRIMARY("primary"),
        FALLBACK("fallback"),
        DESTROY("destroy");
        public static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);
        private final String name;

        Kind(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public static final MapCodec<SolBlasterRecipe> MAP_CODEC =
            GenericRecipe.mapCodec(
                    SolBlasterRecipe::new,
                    Kind.CODEC.optionalFieldOf("kind", Kind.PRIMARY),
                    (recipe, kind) -> recipe.kind = kind,
                    SolBlasterRecipe::kind);
    private static final StreamCodec<RegistryFriendlyByteBuf, Kind> KIND_CODEC =
            StreamCodec.of(
                    (buffer, kind) -> buffer.writeEnum(kind),
                    buffer -> buffer.readEnum(Kind.class));
    public static final StreamCodec<RegistryFriendlyByteBuf, SolBlasterRecipe> STREAM_CODEC =
            GenericRecipe.streamCodec(
                    SolBlasterRecipe::new,
                    KIND_CODEC,
                    (recipe, kind) -> recipe.kind = kind,
                    SolBlasterRecipe::kind);
    public static final RecipeSerializer<SolBlasterRecipe> SERIALIZER =
            new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    private Kind kind = Kind.PRIMARY;

    public SolBlasterRecipe(String name) {
        super(name);
    }

    public Kind kind() {
        return kind;
    }

    public SolBlasterRecipe kind(Kind value) {
        kind = value;
        return this;
    }

    @Override
    public GenericRecipes<?, ?> table() {
        return SolBlasterRecipes.INSTANCE;
    }

    @Override
    public void materialize() {
        super.materialize();
        if (inputItem.length != 1
                || inputItem[0].count() != 1
                || inputFluid.length != 0
                || outputFluid.length != 0
                || duration != 0
                || power != 0)
            throw new IllegalArgumentException(
                    "Sol Blaster requires one item, no fluids or timed/energy work: "
                            + getInternalName());
        var outputs = outputItems();
        if (kind == Kind.DESTROY) {
            if (outputs.length != 0)
                throw new IllegalArgumentException(
                        "Sol Blaster destroy fallback declares an output: " + getInternalName());
        } else if (outputs.length != 1
                || outputs[0].unwrap().size() != 1
                || outputs[0].unwrap().getFirst().value().isEmpty()
                || outputs[0].unwrap().getFirst().value().getCount() != 1)
            throw new IllegalArgumentException(
                    "Sol Blaster requires one deterministic single-item output: "
                            + getInternalName());
    }

    public ItemStack result() {
        return kind == Kind.DESTROY
                ? ItemStack.EMPTY
                : outputItems()[0].unwrap().getFirst().value().copy();
    }
}
