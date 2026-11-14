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

import com.leafia.control.nodes.Node;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueFloat;

public final class TruthInputPort extends InputPort<DataValueBoolean> {
    public TruthInputPort(String name, Node parent, int index, boolean initial) {
        super(name, parent, index, ValueType.BOOLEAN, DataValueBoolean.of(initial));
    }

    @Override
    public boolean accepts(ValueType<?> source) {
        return source == ValueType.NUMBER || super.accepts(source);
    }

    public TruthInputPort connectNumber(OutputPort<DataValueFloat> source) {
        connectChecked(source, true);
        return this;
    }

    @Override
    protected DataValueBoolean adapt(DataValue value) {
        return value instanceof DataValueFloat number
                ? DataValueBoolean.of(number.value() != 0)
                : super.adapt(value);
    }
}
