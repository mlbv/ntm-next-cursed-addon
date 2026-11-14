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
import com.hbm.config.HbmConfig;
import java.util.List;

public final class CursedWorldClientConfig implements ConfigSchemaExtension {
    public static final ConfigEntry<Boolean> SCHIZO_MODE =
            ConfigEntry.bool(
                    ConfigEntry.Domain.CLIENT,
                    "leafia_effects",
                    "enable_schizo_mode",
                    false,
                    "Apply the Digamma Crater's atmospheric and hallucination effects in every biome.");

    private static boolean forced;

    public static void forced(boolean value) {
        forced = value;
    }

    @Override
    public List<ConfigEntry<?>> entries() {
        return List.of(SCHIZO_MODE);
    }

    public static boolean schizoMode() {
        return forced || HbmConfig.STORE.get(SCHIZO_MODE);
    }
}
