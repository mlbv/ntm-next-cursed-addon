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
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueString;

public class NodeParseFloat extends Node {
    public final OutputPort<DataValueFloat> outOutput;
    public final OutputPort<DataValueBoolean> outIsError;
    public final InputPort<DataValueString> inInput;

    public NodeParseFloat(float x, float y) {
        super(x, y);
        outOutput = output("Output", ValueType.NUMBER, new DataValueFloat(0));
        outIsError = output("Is Error", ValueType.BOOLEAN, new DataValueBoolean(false));
        inInput = input("Input", ValueType.STRING, new DataValueString("0"));

        recalcSize();
    }

    @Override
    public String type() {
        return "leafia_parse_float";
    }

    @Override
    protected void compute() {
        String source = inInput.read().value();
        try {
            float value = Float.parseFloat(source);
            if (!Float.isFinite(value)) throw new NumberFormatException("Non-finite number");
            outOutput.publish(new DataValueFloat(value));
            outIsError.publish(new DataValueBoolean(false));
        } catch (NumberFormatException failure) {
            outOutput.publish(new DataValueFloat(0));
            outIsError.publish(new DataValueBoolean(true));
        }
    }
}
