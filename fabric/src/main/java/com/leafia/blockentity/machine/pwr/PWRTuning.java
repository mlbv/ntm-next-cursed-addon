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

package com.leafia.blockentity.machine.pwr;

import com.hbm.data.DataGroup;
import com.hbm.data.DataGroups;
import com.hbm.registration.Registrar;
import com.leafia.items.machine.LeafiaFuelDefinition;
import com.leafia.items.machine.LeafiaFuelItem;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public final class PWRTuning {
    public static final ResourceKey<Registry<DataGroup>> REGISTRY =
            ResourceKey.createRegistryKey(Identifier.parse("leafia:pwr_config"));
    private static final List<DataGroups.Group> GROUPS = new ArrayList<>();
    private static final DataGroups.Group FUELS =
            DataGroups.group(GROUPS, Identifier.parse("leafia:generic_fuels2"));
    private static final EnumMap<LeafiaFuelDefinition, Parameters> PARAMETERS =
            new EnumMap<>(LeafiaFuelDefinition.class);
    private static final EnumMap<LeafiaFuelDefinition, LeafiaFuelItem> ITEMS =
            new EnumMap<>(LeafiaFuelDefinition.class);

    static {
        for (LeafiaFuelDefinition definition : LeafiaFuelDefinition.values()) {
            if (definition.life <= 0) continue;
            PARAMETERS.put(
                    definition,
                    new Parameters(
                            FUELS.real(definition.function + "-life", definition.life),
                            FUELS.real(definition.function + "-emission", definition.emission),
                            FUELS.real(
                                    definition.function + "-reactivity", definition.reactivity)));
        }
    }

    private record Parameters(
            DataGroups.Param<Double> life,
            DataGroups.Param<Double> emission,
            DataGroups.Param<Double> reactivity) {}

    private PWRTuning() {}

    public static void track(LeafiaFuelItem item) {
        if (ITEMS.putIfAbsent(item.definition, item) != null)
            throw new IllegalStateException("Duplicate PWR fuel singleton " + item.definition.id());
    }

    public static List<DataGroups.Group> groups() {
        return List.copyOf(GROUPS);
    }

    public static void register() {
        PWRContentConfig.register();
        Registrar.registerSyncedDataPackRegistry(REGISTRY, DataGroup.CODEC);
        DataGroups.addon(PWRTuning::applyDataPack);
    }

    public static void applyDataPack(RegistryAccess registries) {
        DataGroups.apply(registries, REGISTRY, GROUPS);
        var values = new EnumMap<LeafiaFuelDefinition, double[]>(LeafiaFuelDefinition.class);
        PARAMETERS.forEach(
                (definition, parameters) -> {
                    double life = parameters.life.get(),
                            emission = parameters.emission.get(),
                            reactivity = parameters.reactivity.get();
                    if (!Double.isFinite(life)
                            || !Double.isFinite(emission)
                            || !Double.isFinite(reactivity)
                            || life < 0
                            || emission < 0
                            || reactivity < 0)
                        throw new IllegalArgumentException(
                                "Invalid PWR fuel tuning for " + definition.id());
                    values.put(definition, new double[] {life, emission, reactivity});
                });
        values.forEach(
                (definition, value) -> ITEMS.get(definition).tune(value[0], value[1], value[2]));
    }
}
