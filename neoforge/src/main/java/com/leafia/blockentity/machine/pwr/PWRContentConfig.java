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

import com.hbm.compat.computercraft.ComputerCraft;
import com.hbm.config.ConfigEntry;
import com.hbm.config.ConfigSchemaExtension;
import com.hbm.config.ContentConfig;
import com.hbm.config.HbmConfig;
import com.leafia.data.CursedRecipeConditions;
import java.util.List;

public final class PWRContentConfig implements ConfigSchemaExtension {
    public static final ConfigEntry<Boolean> DISABLED =
            ConfigEntry.bool(
                    ConfigEntry.Domain.CONTENT,
                    "leafia_pwr",
                    "disable_addon_pwr",
                    false,
                    "Keep native PWR recipes, creative machine listings, and the native heating tooltip line. Existing Cursed reactor blocks continue operating.");

    @Override
    public List<ConfigEntry<?>> entries() {
        return List.of(DISABLED);
    }

    public static boolean enabled() {
        return !((ContentConfig) HbmConfig.CONTENT).store().get(DISABLED);
    }

    public static void register() {
        CursedRecipeConditions.add("leafia_pwr", PWRContentConfig::enabled);
        CursedRecipeConditions.add("leafia_computercraft", () -> ComputerCraft.LOADED);
    }
}
