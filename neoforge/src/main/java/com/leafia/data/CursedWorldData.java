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

public final class CursedWorldData {
    public static final ResourceKey<Registry<DataGroup>> REGISTRY =
            ResourceKey.createRegistryKey(Identifier.parse("leafia:world_config"));
    private static final List<DataGroups.Group> GROUPS = new ArrayList<>();
    private static final DataGroups.Group METEORS =
            DataGroups.group(GROUPS, Identifier.parse("leafia:meteors"));
    public static final DataGroups.Param<Integer> DIVERTER_MIN_ALIVE_SECONDS =
            METEORS.integer("diverter_min_alive_seconds", 1800);
    public static final DataGroups.Param<Integer> DIVERTER_RADIUS_CHUNKS =
            METEORS.integer("diverter_radius_chunks", 3);
    public static final DataGroups.Param<Boolean> CRATERS = METEORS.bool("craters", true);

    private CursedWorldData() {}

    public static void register() {
        Registrar.registerSyncedDataPackRegistry(REGISTRY, DataGroup.CODEC);
        DataGroups.addon(CursedWorldData::applyDataPack);
    }

    public static List<DataGroups.Group> groups() {
        return List.copyOf(GROUPS);
    }

    public static void applyDataPack(RegistryAccess registries) {
        DataGroups.apply(registries, REGISTRY, GROUPS);
    }
}
