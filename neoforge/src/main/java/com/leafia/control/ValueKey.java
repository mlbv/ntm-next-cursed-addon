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

import com.leafia.control.types.DataValue;

public class ValueKey<T extends DataValue> {
    private final String name;
    private final ValueType<T> type;
    private final T initial;

    public ValueKey(String name, ValueType<T> type, T initial) {
        if (name.isBlank()) throw new IllegalArgumentException("Empty value key");
        this.name = name;
        this.type = type;
        this.initial = type.check(initial);
    }

    public final String name() {
        return name;
    }

    public final ValueType<T> type() {
        return type;
    }

    public final T initial() {
        return initial;
    }
}
