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
import com.hbm.util.DataCodecs;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class CursedDfcRecipe extends GenericRecipe {
    public static final MapCodec<CursedDfcRecipe> MAP_CODEC =
            GenericRecipe.mapCodec(
                    CursedDfcRecipe::new,
                    DataCodecs.LONG
                            .validate(
                                    value ->
                                            value > 0
                                                    ? DataResult.success(value)
                                                    : DataResult.error(
                                                            () -> "DFC flux must be positive"))
                            .fieldOf("required_flux"),
                    (recipe, flux) -> recipe.requiredFlux = flux,
                    recipe -> recipe.requiredFlux);
    private static final StreamCodec<RegistryFriendlyByteBuf, Long> FLUX_CODEC =
            StreamCodec.of(
                    (buffer, flux) -> buffer.writeVarLong(flux),
                    RegistryFriendlyByteBuf::readVarLong);
    public static final StreamCodec<RegistryFriendlyByteBuf, CursedDfcRecipe> STREAM_CODEC =
            GenericRecipe.streamCodec(
                    CursedDfcRecipe::new,
                    FLUX_CODEC,
                    CursedDfcRecipe::flux,
                    CursedDfcRecipe::requiredFlux);
    public static final RecipeSerializer<CursedDfcRecipe> SERIALIZER =
            new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    private long requiredFlux;

    public CursedDfcRecipe(String name) {
        super(name);
    }

    public long requiredFlux() {
        return requiredFlux;
    }

    public CursedDfcRecipe flux(long flux) {
        if (flux <= 0) throw new IllegalArgumentException("DFC flux must be positive");
        requiredFlux = flux;
        return this;
    }

    @Override
    public GenericRecipes<?, ?> table() {
        return CursedDfcRecipes.INSTANCE;
    }

    @Override
    public void materialize() {
        super.materialize();
        if (requiredFlux <= 0
                || inputItem.length != 1
                || inputItem[0].count() != 1
                || inputFluid.length != 0
                || outputFluid.length != 0
                || outputItems().length != 1
                || outputItems()[0].unwrap().size() != 1
                || outputItems()[0].unwrap().getFirst().value().isEmpty())
            throw new IllegalArgumentException(
                    "DFC recipe must have one singular item input and one deterministic item output: "
                            + getInternalName());
    }

    public ItemStack result() {
        return outputItems()[0].unwrap().getFirst().value().copy();
    }
}
