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

package com.leafia.control.ic10;

import java.util.List;

public record ScriptArguments(List<ScriptOperand> values) {
    public ScriptArguments {
        values = List.copyOf(values);
    }

    public int register(int index) {
        return switch (values.get(index)) {
            case ScriptOperand.Register value -> value.value();
            default -> throw mismatch(index);
        };
    }

    public int integer(int index) {
        return switch (values.get(index)) {
            case ScriptOperand.Integer value -> value.value();
            default -> throw mismatch(index);
        };
    }

    public double number(int index) {
        return switch (values.get(index)) {
            case ScriptOperand.Number value -> value.value();
            default -> throw mismatch(index);
        };
    }

    public String text(int index) {
        return switch (values.get(index)) {
            case ScriptOperand.Text value -> value.value();
            default -> throw mismatch(index);
        };
    }

    public ScriptValue value(int index) {
        return switch (values.get(index)) {
            case ScriptOperand.Value value -> value.value();
            default -> throw mismatch(index);
        };
    }

    private IllegalStateException mismatch(int index) {
        return new IllegalStateException("IC10 instruction argument schema mismatch at " + index);
    }
}
