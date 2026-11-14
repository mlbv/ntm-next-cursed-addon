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

package com.leafia.handler.seismic;

import com.hbm.config.ConfigEntry;
import com.hbm.config.ConfigSchemaExtension;
import com.hbm.config.HbmConfig;
import com.hbm.config.RuntimeConfig;
import java.util.List;

public final class SeismicConfig implements ConfigSchemaExtension {
    public static final ConfigEntry<Boolean> AUTOMATIC =
            ConfigEntry.bool(
                    ConfigEntry.Domain.RUNTIME,
                    "leafia_world",
                    "enable_structural_integrity",
                    false,
                    "Check structural support after block neighbor changes, independently of impact seismic activity.");

    @Override
    public List<ConfigEntry<?>> entries() {
        return List.of(AUTOMATIC);
    }

    public static boolean automatic() {
        return ((RuntimeConfig) HbmConfig.RUNTIME).store().get(AUTOMATIC);
    }
}
