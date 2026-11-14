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

package com.leafia.control.nodes;

import com.leafia.control.InputPort;
import com.leafia.control.OutputPort;
import com.leafia.control.TruthInputPort;
import com.leafia.control.ValueType;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueComposite;
import com.leafia.control.types.DataValueString;

public class NodeCompositeWrite extends Node {
    public final OutputPort<DataValueComposite> outModifiedSignal;
    public final TruthInputPort inEnable;
    public final InputPort<DataValueString> inKey;
    public final InputPort<DataValue> inValue;
    public final InputPort<DataValueComposite> inBaseSignal;

    public NodeCompositeWrite(float x, float y) {
        super(x, y);
        outModifiedSignal =
                output("Modified Signal", ValueType.COMPOSITE, new DataValueComposite());
        inEnable = inputTruth("Enable", true);
        inKey = input("Key", ValueType.STRING, new DataValueString(""));
        inValue = input("Value", ValueType.ANY, new DataValueString(""));
        inBaseSignal = input("Base Signal", ValueType.COMPOSITE, new DataValueComposite());
        recalcSize();
    }

    @Override
    public String type() {
        return "composite_write";
    }

    @Override
    protected void compute() {
        boolean enabled = inEnable.read().value();
        DataValueComposite base = inBaseSignal.read();
        outModifiedSignal.publish(
                enabled ? base.withValue(inKey.read().value(), inValue.read()) : base);
    }
}
