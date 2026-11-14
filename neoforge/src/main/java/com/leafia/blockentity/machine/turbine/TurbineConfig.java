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

package com.leafia.blockentity.machine.turbine;

import com.hbm.data.DataGroup;
import com.hbm.data.DataGroups;
import com.hbm.registration.Registrar;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public final class TurbineConfig {
    public static final ResourceKey<Registry<DataGroup>> REGISTRY =
            ResourceKey.createRegistryKey(Identifier.parse("leafia:modular_turbine"));
    private static final List<DataGroups.Group> GROUPS = new ArrayList<>();
    private static final DataGroups.Group ROTOR =
            DataGroups.group(GROUPS, Identifier.parse("leafia:rotor"));
    private static final DataGroups.Param<Boolean> GOVERNED = ROTOR.bool("governed", true);
    private static final DataGroups.Param<Double> GOVERNED_RPS = ROTOR.real("governed_rps", 60D);
    private static final DataGroups.Param<Integer> OPTIMAL_LENGTH =
            ROTOR.positive("optimal_blade_length", 5);
    private static final DataGroups.Param<Double> SURGE =
            ROTOR.real("surge_turbulence_multiplier", 1D);

    private TurbineConfig() {}

    public static boolean governed() {
        return GOVERNED.get();
    }

    public static double governedRps() {
        return GOVERNED_RPS.get();
    }

    public static int optimalLength() {
        return OPTIMAL_LENGTH.get();
    }

    public static double surgeMultiplier() {
        return SURGE.get();
    }

    public static List<DataGroups.Group> groups() {
        return List.copyOf(GROUPS);
    }

    public static void register() {
        Registrar.registerSyncedDataPackRegistry(REGISTRY, DataGroup.CODEC);
        DataGroups.addon(registries -> DataGroups.apply(registries, REGISTRY, GROUPS));
    }
}
