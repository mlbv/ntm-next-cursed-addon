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

package com.leafia.control;

import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.Map;
import java.util.function.Function;

public final class ControlRegistry {
    private static final Map<String, Function<ControlPanel, Control>> FACTORIES =
            new Object2ObjectLinkedOpenHashMap<>();

    private ControlRegistry() {}

    public static void register(String name, Function<ControlPanel, Control> factory) {
        if (FACTORIES.putIfAbsent(name, factory) != null)
            throw new IllegalArgumentException("Duplicate control: " + name);
    }

    public static Control getNew(String name, ControlPanel panel) {
        Function<ControlPanel, Control> factory = FACTORIES.get(name);
        if (factory == null) throw new PanelFormatException("Unported or unknown control: " + name);
        return factory.apply(panel);
    }
}
