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

package com.leafia.control.editor;

import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueComposite;
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueString;
import org.jspecify.annotations.Nullable;

public final class ValueLiterals {
    private ValueLiterals() {}

    public static @Nullable DataValue parse(DataValue.DataType type, String source) {
        try {
            return switch (type) {
                case NUMBER -> new DataValueFloat(Float.parseFloat(source.trim()));
                case BOOLEAN ->
                        switch (source.trim()) {
                            case "true" -> new DataValueBoolean(true);
                            case "false" -> new DataValueBoolean(false);
                            default -> null;
                        };
                case STRING -> new DataValueString(source);
                case COMPOSITE -> new DataValueComposite();
                case ENUM, GENERIC -> null;
            };
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
