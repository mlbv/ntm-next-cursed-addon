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

package com.leafia.data;

import com.hbm.data.DataGroup;
import com.hbm.data.DataGroups;
import com.hbm.registration.Registrar;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public final class CursedMachineData {
    public static final ResourceKey<Registry<DataGroup>> REGISTRY =
            ResourceKey.createRegistryKey(Identifier.parse("leafia:machine_config"));
    private static final List<DataGroups.Group> GROUPS = new ArrayList<>();
    private static final DataGroups.Group IC10 =
            DataGroups.group(GROUPS, Identifier.parse("leafia:ic10"));
    public static final DataGroups.Param<Integer> IC10_MAX_REGISTER_INDEX =
            IC10.integer("max_register_index", 64);
    public static final DataGroups.Param<Integer> IC10_MAX_STACK_SIZE =
            IC10.positive("max_stack_size", 512);
    private static final DataGroups.Group BARRELS =
            DataGroups.group(GROUPS, Identifier.parse("leafia:barrels"));
    public static final DataGroups.Param<Boolean> BARREL_SIDE_PORTS =
            BARRELS.bool("enable_side_ports", true);
    private static final DataGroups.Group ZIRNOX =
            DataGroups.group(GROUPS, Identifier.parse("leafia:zirnox"));
    public static final DataGroups.Param<Boolean> DISABLE_ZIRNOX =
            ZIRNOX.bool("disable_addon_zirnox", false);

    private CursedMachineData() {}

    public static void register() {
        Registrar.registerSyncedDataPackRegistry(REGISTRY, DataGroup.CODEC);
        DataGroups.addon(CursedMachineData::applyDataPack);
    }

    public static List<DataGroups.Group> groups() {
        return List.copyOf(GROUPS);
    }

    public static void applyDataPack(RegistryAccess registries) {
        DataGroups.apply(registries, REGISTRY, GROUPS);
    }
}
