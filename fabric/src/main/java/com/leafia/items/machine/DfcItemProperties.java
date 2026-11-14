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

package com.leafia.items.machine;

import com.hbm.data.DataGroup;
import com.hbm.data.DataGroups;
import com.hbm.items.ModItems;
import com.hbm.registration.Registrar;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public final class DfcItemProperties {
    public static final ResourceKey<Registry<DataGroup>> REGISTRY =
            ResourceKey.createRegistryKey(Identifier.parse("leafia:dfc_item_properties"));
    private static final List<DataGroups.Group> GROUPS = new ArrayList<>();
    private static final CatalystBinding[] CATALYSTS = {
        catalyst("iron", () -> ModItems.AMS_CATALYST_IRON.get(), 10L, 0.50F, 1.50F, 1.50F, 2900),
        catalyst(
                "copper",
                () -> ModItems.AMS_CATALYST_COPPER.get(),
                100L,
                0.60F,
                1.20F,
                0.60F,
                2250),
        catalyst(
                "aluminium",
                () -> ModItems.AMS_CATALYST_ALUMINIUM.get(),
                250L,
                0.70F,
                0.85F,
                0.85F,
                2250),
        catalyst(
                "lithium",
                () -> ModItems.AMS_CATALYST_LITHIUM.get(),
                500L,
                0.80F,
                0.75F,
                1.15F,
                600),
        catalyst(
                "beryllium",
                () -> ModItems.AMS_CATALYST_BERYLLIUM.get(),
                1000L,
                0.90F,
                1.15F,
                0.75F,
                1287),
        catalyst(
                "tungsten",
                () -> ModItems.AMS_CATALYST_TUNGSTEN.get(),
                5000L,
                1.00F,
                1.00F,
                0.95F,
                3422),
        catalyst(
                "cobalt",
                () -> ModItems.AMS_CATALYST_COBALT.get(),
                10000L,
                1.02F,
                0.95F,
                1.00F,
                1495),
        catalyst(
                "niobium",
                () -> ModItems.AMS_CATALYST_NIOBIUM.get(),
                25000L,
                1.05F,
                1.15F,
                1.00F,
                2900),
        catalyst(
                "cerium",
                () -> ModItems.AMS_CATALYST_CERIUM.get(),
                50000L,
                1.05F,
                1.00F,
                1.15F,
                2900),
        catalyst(
                "thorium",
                () -> ModItems.AMS_CATALYST_THORIUM.get(),
                100000L,
                1.10F,
                0.95F,
                1.20F,
                800),
        catalyst(
                "strontium",
                () -> ModItems.AMS_CATALYST_STRONTIUM.get(),
                200000L,
                1.15F,
                0.90F,
                1.30F,
                3200),
        catalyst(
                "caesium",
                () -> ModItems.AMS_CATALYST_CAESIUM.get(),
                400000L,
                1.20F,
                0.85F,
                1.40F,
                1952),
        catalyst(
                "schrabidium",
                () -> ModItems.AMS_CATALYST_SCHRABIDIUM.get(),
                600000L,
                1.30F,
                0.70F,
                1.25F,
                3000),
        catalyst(
                "euphemium",
                () -> ModItems.AMS_CATALYST_EUPHEMIUM.get(),
                800000L,
                1.50F,
                1.25F,
                0.70F,
                4000),
        catalyst(
                "dineutronium",
                () -> ModItems.AMS_CATALYST_DINEUTRONIUM.get(),
                1000000L,
                2.00F,
                1.50F,
                2.00F,
                6000)
    };
    private static final CoreBinding[] CORES = {
        core("sing", () -> ModItems.AMS_CORE_SING.get(), 500, 0.8F, 1.5F),
        core("wormhole", () -> ModItems.AMS_CORE_WORMHOLE.get(), 650, 1.5F, 0.8F),
        core("eyeofharmony", () -> ModItems.AMS_CORE_EYEOFHARMONY.get(), 800, 1.5F, 2.0F),
        core("thingy", () -> ModItems.AMS_CORE_THINGY.get(), 2500, 0.7F, 0.7F)
    };

    private DfcItemProperties() {}

    public static List<DataGroups.Group> groups() {
        return List.copyOf(GROUPS);
    }

    public static void register() {
        Registrar.registerSyncedDataPackRegistry(REGISTRY, DataGroup.CODEC);
        DataGroups.addon(DfcItemProperties::apply);
    }

    public static void apply(RegistryAccess registries) {
        DataGroups.apply(registries, REGISTRY, GROUPS);
        for (var binding : CATALYSTS)
            ((DfcCatalyst) binding.item.get())
                    .dfc$properties(
                            binding.power.get(),
                            binding.powerModifier.get(),
                            binding.heatModifier.get(),
                            binding.fuelModifier.get(),
                            binding.melting.get());
        for (var binding : CORES)
            ((DfcCoreItem) binding.item.get())
                    .dfc$properties(
                            binding.power.get(),
                            binding.heatModifier.get(),
                            binding.fuelModifier.get());
    }

    private static CatalystBinding catalyst(
            String name,
            Supplier<? extends Item> item,
            long power,
            float powerModifier,
            float heatModifier,
            float fuelModifier,
            int melting) {
        var group = DataGroups.group(GROUPS, Identifier.parse("leafia:catalyst_" + name));
        return new CatalystBinding(
                item,
                group.longValue("absolute_power", power),
                modifier(group, "power_modifier", powerModifier),
                modifier(group, "heat_modifier", heatModifier),
                modifier(group, "fuel_modifier", fuelModifier),
                group.positive("melting_temperature", melting));
    }

    private static CoreBinding core(
            String name, Supplier<? extends Item> item, int power, float heat, float fuel) {
        var group = DataGroups.group(GROUPS, Identifier.parse("leafia:core_" + name));
        return new CoreBinding(
                item,
                group.positive("power", power),
                modifier(group, "heat_modifier", heat),
                modifier(group, "fuel_modifier", fuel));
    }

    private static DataGroups.Param<Float> modifier(
            DataGroups.Group group, String name, float value) {
        return group.add(
                name,
                value,
                Codec.FLOAT.validate(
                        v ->
                                Float.isFinite(v) && v >= 0
                                        ? DataResult.success(v)
                                        : DataResult.error(
                                                () -> "Expected finite nonnegative modifier")));
    }

    private record CatalystBinding(
            Supplier<? extends Item> item,
            DataGroups.Param<Long> power,
            DataGroups.Param<Float> powerModifier,
            DataGroups.Param<Float> heatModifier,
            DataGroups.Param<Float> fuelModifier,
            DataGroups.Param<Integer> melting) {}

    private record CoreBinding(
            Supplier<? extends Item> item,
            DataGroups.Param<Integer> power,
            DataGroups.Param<Float> heatModifier,
            DataGroups.Param<Float> fuelModifier) {}
}
