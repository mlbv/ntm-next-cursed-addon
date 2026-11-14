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

package com.leafia.inventory.fluid;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public final class TaggedFluidStack {
    public static final Codec<TaggedFluidStack> CODEC =
            RecordCodecBuilder.create(
                    instance ->
                            instance.group(
                                            BuiltInRegistries.FLUID
                                                    .byNameCodec()
                                                    .fieldOf("fluid")
                                                    .forGetter(TaggedFluidStack::fluid),
                                            Codec.intRange(0, Integer.MAX_VALUE)
                                                    .fieldOf("amount")
                                                    .forGetter(TaggedFluidStack::amount),
                                            DataComponentPatch.CODEC
                                                    .optionalFieldOf(
                                                            "components", DataComponentPatch.EMPTY)
                                                    .forGetter(TaggedFluidStack::components))
                                    .apply(instance, TaggedFluidStack::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, TaggedFluidStack> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.registry(Registries.FLUID),
                    TaggedFluidStack::fluid,
                    ByteBufCodecs.VAR_INT,
                    TaggedFluidStack::amount,
                    DataComponentPatch.STREAM_CODEC,
                    TaggedFluidStack::components,
                    TaggedFluidStack::new);
    public static final TaggedFluidStack EMPTY =
            new TaggedFluidStack(Fluids.EMPTY, 0, DataComponentPatch.EMPTY);
    private final Fluid fluid;
    private final int amount;
    private final DataComponentPatch components;

    public TaggedFluidStack(Fluid fluid, int amount, CompoundTag data) {
        this(
                fluid,
                amount,
                data.isEmpty()
                        ? DataComponentPatch.EMPTY
                        : DataComponentPatch.builder()
                                .set(DataComponents.CUSTOM_DATA, CustomData.of(data))
                                .build());
    }

    public TaggedFluidStack(Fluid fluid, int amount) {
        this(fluid, amount, DataComponentPatch.EMPTY);
    }

    public TaggedFluidStack(Fluid fluid, int amount, DataComponentPatch components) {
        if (amount < 0 || (amount > 0 && fluid == Fluids.EMPTY))
            throw new IllegalArgumentException(
                    "Invalid tagged fluid amount " + amount + " for " + fluid);
        this.fluid = amount == 0 ? Fluids.EMPTY : fluid;
        this.amount = amount;
        this.components = amount == 0 ? DataComponentPatch.EMPTY : components;
    }

    public Fluid fluid() {
        return fluid;
    }

    public int amount() {
        return amount;
    }

    public boolean isEmpty() {
        return amount == 0;
    }

    public DataComponentPatch components() {
        return components;
    }

    public CompoundTag data() {
        CustomData data = components.get(DataComponentMap.EMPTY, DataComponents.CUSTOM_DATA);
        return data == null ? new CompoundTag() : data.copyTag();
    }

    public TaggedFluidStack withAmount(int amount) {
        return amount == this.amount ? this : new TaggedFluidStack(fluid, amount, components);
    }

    public TaggedFluidStack withData(CompoundTag data) {
        if (data().equals(data)) return this;
        var split = components.split();
        var builder = DataComponentPatch.builder().set(split.added());
        split.removed().forEach(builder::remove);
        return new TaggedFluidStack(
                fluid,
                amount,
                builder.set(DataComponents.CUSTOM_DATA, CustomData.of(data)).build());
    }

    public boolean sameFluidAndData(TaggedFluidStack other) {
        return fluid == other.fluid && components.equals(other.components);
    }

    public boolean sameOtherComponents(TaggedFluidStack other) {
        return components
                .forget(type -> type == DataComponents.CUSTOM_DATA)
                .equals(other.components.forget(type -> type == DataComponents.CUSTOM_DATA));
    }

    public CompoundTag save() {
        return save(NbtOps.INSTANCE);
    }

    public CompoundTag save(HolderLookup.Provider registries) {
        return save(RegistryOps.create(NbtOps.INSTANCE, registries));
    }

    private CompoundTag save(DynamicOps<Tag> ops) {
        CompoundTag saved = new CompoundTag();
        saved.putString("fluid", BuiltInRegistries.FLUID.getKey(fluid).toString());
        saved.putInt("amount", amount);
        saved.put("components", DataComponentPatch.CODEC.encodeStart(ops, components).getOrThrow());
        return saved;
    }

    public static TaggedFluidStack load(CompoundTag saved) {
        return load(saved, NbtOps.INSTANCE);
    }

    public static TaggedFluidStack load(CompoundTag saved, HolderLookup.Provider registries) {
        return load(saved, RegistryOps.create(NbtOps.INSTANCE, registries));
    }

    private static TaggedFluidStack load(CompoundTag saved, DynamicOps<Tag> ops) {
        Identifier id = Identifier.parse(saved.getString("fluid").orElseThrow());
        Fluid fluid =
                BuiltInRegistries.FLUID
                        .getOptional(id)
                        .orElseThrow(
                                () -> new IllegalArgumentException("Unknown tagged fluid " + id));
        return new TaggedFluidStack(
                fluid,
                saved.getInt("amount").orElseThrow(),
                DataComponentPatch.CODEC
                        .parse(ops, saved.getCompound("components").orElseThrow())
                        .getOrThrow());
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof TaggedFluidStack stack
                && amount == stack.amount
                && sameFluidAndData(stack);
    }

    @Override
    public int hashCode() {
        return 31 * (31 * fluid.hashCode() + amount) + components.hashCode();
    }
}
