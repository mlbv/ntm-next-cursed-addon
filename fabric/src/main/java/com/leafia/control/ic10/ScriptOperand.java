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

import com.leafia.control.types.DataValueFormatException;

public sealed interface ScriptOperand
        permits ScriptOperand.Register,
                ScriptOperand.Integer,
                ScriptOperand.Number,
                ScriptOperand.Text,
                ScriptOperand.Value {
    record Register(int value) implements ScriptOperand {}

    record Integer(int value) implements ScriptOperand {}

    record Number(double value) implements ScriptOperand {
        public Number {
            if (!Double.isFinite(value))
                throw new DataValueFormatException("IC10 operand must be finite");
        }
    }

    record Text(String value) implements ScriptOperand {}

    record Value(ScriptValue value) implements ScriptOperand {}
}
