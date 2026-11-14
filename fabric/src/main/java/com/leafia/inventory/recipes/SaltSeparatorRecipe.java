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

import com.hbm.inventory.fluid.FluidStackNTM;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.recipes.ingredient.CountIngredient;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.leafia.blockentity.machine.lftr.MSRFuel;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public final class SaltSeparatorRecipe extends GenericRecipe {
    private static final Codec<String> SPECIES =
            Codec.STRING.validate(
                    name ->
                            MSRFuel.named(name) != null
                                    ? DataResult.success(name)
                                    : DataResult.error(() -> "Unknown LFTR fuel species " + name));
    private static final Codec<Double> CONCENTRATION =
            Codec.DOUBLE.validate(
                    value ->
                            Double.isFinite(value) && value > 0
                                    ? DataResult.success(value)
                                    : DataResult.error(
                                            () ->
                                                    "LFTR concentration must be finite and positive"));

    private record Salt(Fluid type, int amount, Map<String, Double> mixture) {}

    private static final MapCodec<Salt> SALT =
            RecordCodecBuilder.mapCodec(
                    instance ->
                            instance.group(
                                            BuiltInRegistries.FLUID
                                                    .byNameCodec()
                                                    .fieldOf("salt")
                                                    .forGetter(Salt::type),
                                            Codec.intRange(1, Integer.MAX_VALUE)
                                                    .fieldOf("salt_amount")
                                                    .forGetter(Salt::amount),
                                            Codec.unboundedMap(SPECIES, CONCENTRATION)
                                                    .fieldOf("mixture")
                                                    .forGetter(Salt::mixture))
                                    .apply(instance, Salt::new));
    public static final MapCodec<SaltSeparatorRecipe> MAP_CODEC =
            GenericRecipe.mapCodec(
                    SaltSeparatorRecipe::new,
                    SALT,
                    (recipe, salt) -> recipe.salt(salt.type, salt.amount, salt.mixture),
                    recipe -> new Salt(recipe.salt, recipe.saltAmount, recipe.mixture));
    private static final StreamCodec<RegistryFriendlyByteBuf, Salt> SALT_STREAM =
            StreamCodec.of(
                    (buffer, salt) -> {
                        ByteBufCodecs.registry(Registries.FLUID).encode(buffer, salt.type);
                        buffer.writeVarInt(salt.amount);
                        buffer.writeVarInt(salt.mixture.size());
                        salt.mixture.forEach(
                                (name, value) -> {
                                    buffer.writeUtf(name);
                                    buffer.writeDouble(value);
                                });
                    },
                    buffer -> {
                        Fluid fluid = ByteBufCodecs.registry(Registries.FLUID).decode(buffer);
                        int amount = buffer.readVarInt(), size = buffer.readVarInt();
                        if (size < 1 || size > MSRFuel.values().length)
                            throw new IllegalArgumentException(
                                    "Invalid LFTR separator mixture size " + size);
                        Map<String, Double> mixture = new LinkedHashMap<>();
                        for (int i = 0; i < size; i++) {
                            String name = buffer.readUtf();
                            double value = buffer.readDouble();
                            if (mixture.putIfAbsent(name, value) != null)
                                throw new IllegalArgumentException(
                                        "Duplicate LFTR separator species " + name);
                        }
                        return new Salt(fluid, amount, mixture);
                    });
    public static final StreamCodec<RegistryFriendlyByteBuf, SaltSeparatorRecipe> STREAM_CODEC =
            GenericRecipe.streamCodec(
                    SaltSeparatorRecipe::new,
                    SALT_STREAM,
                    (recipe, salt) -> recipe.salt(salt.type, salt.amount, salt.mixture),
                    recipe -> new Salt(recipe.salt, recipe.saltAmount, recipe.mixture));
    public static final RecipeSerializer<SaltSeparatorRecipe> SERIALIZER =
            new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    private Fluid salt = Fluids.EMPTY;
    private int saltAmount;
    private Map<String, Double> mixture = Map.of();

    public SaltSeparatorRecipe(String name) {
        super(name);
        inputItems(new CountIngredient[0]);
        outputItems(new ItemStack[0]);
        inputFluids(new FluidStackNTM[0]);
        outputFluids(new FluidStackNTM[0]);
    }

    public Fluid salt() {
        return salt;
    }

    public int saltAmount() {
        return saltAmount;
    }

    public Map<String, Double> mixture() {
        return mixture;
    }

    public SaltSeparatorRecipe salt(Fluid type, int amount, Map<String, Double> mixture) {
        if (type == Fluids.EMPTY || amount <= 0 || mixture.isEmpty())
            throw new IllegalArgumentException(
                    "Salt separator requires a real salt and positive batch/mixture");
        for (var entry : mixture.entrySet())
            if (MSRFuel.named(entry.getKey()) == null
                    || !Double.isFinite(entry.getValue())
                    || entry.getValue() <= 0)
                throw new IllegalArgumentException("Invalid salt separator fuel " + entry);
        salt = type;
        saltAmount = amount;
        this.mixture = Collections.unmodifiableMap(new LinkedHashMap<>(mixture));
        return this;
    }

    @Override
    public GenericRecipes<?, ?> table() {
        return SaltSeparatorRecipes.INSTANCE;
    }

    @Override
    public void materialize() {
        super.materialize();
        if (salt == Fluids.EMPTY
                || saltAmount <= 0
                || mixture.isEmpty()
                || duration <= 0
                || power <= 0
                || inputItem.length != 0
                || outputItems().length != 0
                || inputFluid.length > 2
                || outputFluid.length > 3)
            throw new IllegalArgumentException(
                    "Invalid salt separator recipe " + getInternalName());
    }

    @Override
    public List<Component> print() {
        List<Component> lines = new ArrayList<>();
        header(lines);
        autoSwitch(lines);
        duration(lines);
        power(lines);
        lines.add(
                Component.translatable("gui.leafia.separator.input_mix")
                        .append(":")
                        .withStyle(ChatFormatting.BOLD));
        lines.add(
                Component.translatable(
                                "gui.leafia.separator.salt_amount",
                                saltAmount,
                                NTMFluidProperties.getDisplayName(salt))
                        .withStyle(ChatFormatting.AQUA));
        mixture.forEach(
                (name, amount) ->
                        lines.add(
                                Component.translatable(
                                                "gui.leafia.separator.species_amount",
                                                amount,
                                                Component.translatable("tile.msr.fuel." + name))
                                        .withStyle(ChatFormatting.LIGHT_PURPLE)));
        input(lines);
        output(lines);
        return lines;
    }
}
