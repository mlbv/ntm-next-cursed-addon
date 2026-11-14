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

package com.leafia.world;

import com.hbm.config.ConfigEntry;
import com.hbm.config.ConfigSchemaExtension;
import com.hbm.config.ContentConfig;
import com.hbm.config.HbmConfig;
import com.hbm.config.RuntimeConfig;
import java.util.List;

public final class CursedWorldServerConfig implements ConfigSchemaExtension {
    public static final ConfigEntry<Boolean> GLOBAL_DIGAMMA =
            ConfigEntry.bool(
                    ConfigEntry.Domain.RUNTIME,
                    "leafia_effects",
                    "global_digamma_exposure",
                    false,
                    "Apply sky-exposed Digamma outside the crater, independently of client atmosphere preferences.");
    public static final ConfigEntry<Boolean> FIRESTORM =
            ConfigEntry.bool(
                    ConfigEntry.Domain.RUNTIME,
                    "leafia_effects",
                    "enable_firestorm",
                    false,
                    "Allow fire to wreck chemical plants containing flammable or combustible fluids. Existing wrecks remain destroyed.");
    public static final ConfigEntry<Boolean> REFLECTOR_COMPAT =
            ConfigEntry.bool(
                    ConfigEntry.Domain.CONTENT,
                    "leafia_content",
                    "enable_reflector_compat",
                    false,
                    "Accept dense lead plates as RTG heater reflectors instead of tungsten-carbide plates. Native neutron reflectors remain valid.");
    public static final ConfigEntry<Boolean> CATACLYSM =
            ConfigEntry.bool(
                    ConfigEntry.Domain.RUNTIME,
                    "leafia_effects",
                    "enable_cataclysm",
                    false,
                    "Spawn a burning FOEQ satellite above each living entity that dies.");

    @Override
    public List<ConfigEntry<?>> entries() {
        return List.of(GLOBAL_DIGAMMA, FIRESTORM, REFLECTOR_COMPAT, CATACLYSM);
    }

    public static boolean globalDigamma() {
        return ((RuntimeConfig) HbmConfig.RUNTIME).store().get(GLOBAL_DIGAMMA);
    }

    public static boolean firestorm() {
        return ((RuntimeConfig) HbmConfig.RUNTIME).store().get(FIRESTORM);
    }

    public static boolean reflectorCompat() {
        return ((ContentConfig) HbmConfig.CONTENT).store().get(REFLECTOR_COMPAT);
    }

    public static boolean cataclysm() {
        return ((RuntimeConfig) HbmConfig.RUNTIME).store().get(CATACLYSM);
    }
}
