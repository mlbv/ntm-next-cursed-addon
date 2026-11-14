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

package com.leafia.control.nodes.cursed;

import com.leafia.control.ControlProblem;
import com.leafia.control.InputPort;
import com.leafia.control.OutputPort;
import com.leafia.control.ValueType;
import com.leafia.control.nodes.Node;
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueString;

public class NodeSubString extends Node {
    public final OutputPort<DataValueString> outOutput;
    public final InputPort<DataValueString> inInput;
    public final InputPort<DataValueFloat> inStart;
    public final InputPort<DataValueFloat> inEnd;

    public NodeSubString(float x, float y) {
        super(x, y);
        outOutput = output("Output", ValueType.STRING, new DataValueString(""));
        inInput = input("Input", ValueType.STRING, new DataValueString(""));
        inStart = input("Start", ValueType.NUMBER, new DataValueFloat(1));
        inEnd = input("End", ValueType.NUMBER, new DataValueFloat(-1));

        recalcSize();
    }

    @Override
    public String type() {
        return "subString";
    }

    @Override
    protected void compute() {
        String value = inInput.read().value();
        long requestedStart = (long) inStart.read().value();
        long requestedEnd = (long) inEnd.read().value();
        long start =
                requestedStart < 0
                        ? value.length() + requestedStart
                        : Math.max(0, requestedStart - 1);
        long end = requestedEnd < 0 ? value.length() + requestedEnd + 1 : requestedEnd;
        if (start < 0 || end < start || end > value.length())
            throw fault(
                    ControlProblem.INVALID_RANGE,
                    requestedStart + "," + requestedEnd + "/" + value.length());
        outOutput.publish(new DataValueString(value.substring((int) start, (int) end)));
    }
}
