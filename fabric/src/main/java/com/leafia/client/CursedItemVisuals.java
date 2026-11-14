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

package com.leafia.client;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.resources.Identifier;

public final class CursedItemVisuals {
    private static final Set<Identifier> TYPES = new HashSet<>();

    private CursedItemVisuals() {}

    public static void include(Identifier... types) {
        Collections.addAll(TYPES, types);
    }

    public static boolean declares(Identifier type) {
        return TYPES.contains(type);
    }
}
