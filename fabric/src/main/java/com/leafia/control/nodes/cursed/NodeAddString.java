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

import com.leafia.control.InputPort;
import com.leafia.control.OutputPort;
import com.leafia.control.ValueType;
import com.leafia.control.nodes.Node;
import com.leafia.control.types.DataValueString;

public class NodeAddString extends Node {
    public final OutputPort<DataValueString> outOutput;
    public final InputPort<DataValueString> inInput1;
    public final InputPort<DataValueString> inInput2;

    public NodeAddString(float x, float y) {
        super(x, y);
        outOutput = output("Output", ValueType.STRING, new DataValueString(""));
        inInput1 = input("Input 1", ValueType.STRING, new DataValueString(""));
        inInput2 = input("Input 2", ValueType.STRING, new DataValueString(""));

        recalcSize();
    }

    @Override
    public String type() {
        return "addString";
    }

    @Override
    protected void compute() {
        outOutput.publish(new DataValueString(inInput1.read().value() + inInput2.read().value()));
    }
}
