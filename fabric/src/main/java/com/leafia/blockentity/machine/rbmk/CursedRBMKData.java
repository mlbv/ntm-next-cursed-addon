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

package com.leafia.blockentity.machine.rbmk;

import com.hbm.data.DataGroup;
import com.hbm.data.DataGroups;
import com.hbm.registration.Registrar;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public final class CursedRBMKData {
    public static final ResourceKey<Registry<DataGroup>> REGISTRY =
            ResourceKey.createRegistryKey(Identifier.parse("leafia:rbmk"));
    private static final List<DataGroups.Group> GROUPS = new ArrayList<>();
    private static final DataGroups.Group REALERSIM =
            DataGroups.group(GROUPS, Identifier.parse("leafia:realersim"));
    private static final DataGroups.Param<Integer> STREAM_COUNT =
            REALERSIM.bounded("stream_count", 6, 1, 24);

    private CursedRBMKData() {}

    public static int streamCount() {
        return STREAM_COUNT.get();
    }

    public static List<DataGroups.Group> groups() {
        return List.copyOf(GROUPS);
    }

    public static void register() {
        Registrar.registerSyncedDataPackRegistry(REGISTRY, DataGroup.CODEC);
        DataGroups.addon(registries -> DataGroups.apply(registries, REGISTRY, GROUPS));
    }
}
