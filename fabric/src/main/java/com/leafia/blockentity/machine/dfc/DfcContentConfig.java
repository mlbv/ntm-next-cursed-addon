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

package com.leafia.blockentity.machine.dfc;

import com.hbm.config.ConfigEntry;
import com.hbm.config.ConfigSchemaExtension;
import com.hbm.config.ContentConfig;
import com.hbm.config.HbmConfig;
import java.util.List;

public final class DfcContentConfig implements ConfigSchemaExtension {
    public static final ConfigEntry<Boolean> DISABLED =
            ConfigEntry.bool(
                    ConfigEntry.Domain.CONTENT,
                    "leafia_dfc",
                    "disable_addon_dfc",
                    false,
                    "Disable Cursed DFC hardware behavior and its hardware crafting recipes. Tungsten-crate conversions remain available.");
    public static final ConfigEntry<Boolean> SLUDGE_UNITS =
            ConfigEntry.bool(
                    ConfigEntry.Domain.CLIENT,
                    "leafia_units",
                    "enable_sludge_units",
                    false,
                    "Display the Sludge unit system in machine gauges and DFC controls.");
    public static final ConfigEntry<Boolean> SHADERS_DISABLED =
            ConfigEntry.bool(
                    ConfigEntry.Domain.CLIENT,
                    "leafia_effects",
                    "disable_cursed_shaders",
                    false,
                    "Disable the Cursed nuclear bloom, circular blur and Digamma dose post effects.");

    @Override
    public List<ConfigEntry<?>> entries() {
        return List.of(DISABLED, SLUDGE_UNITS, SHADERS_DISABLED);
    }

    public static boolean enabled() {
        return !((ContentConfig) HbmConfig.CONTENT).store().get(DISABLED);
    }
}
