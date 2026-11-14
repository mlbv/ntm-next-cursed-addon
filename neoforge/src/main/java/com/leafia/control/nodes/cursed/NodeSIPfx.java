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
import com.leafia.control.PanelFormatException;
import com.leafia.control.TruthInputPort;
import com.leafia.control.ValueType;
import com.leafia.control.nodes.Node;
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueString;

public class NodeSIPfx extends Node {
    public final OutputPort<DataValueString> outShortened;
    public final InputPort<DataValueFloat> inInput;
    public final TruthInputPort inShowFull;

    private static final String[] PREFIX = {"k", "M", "G", "T", "P", "E", "Z", "Y", "R", "Q"};
    private static final String[] FULL = {
        "Kilo", "Mega", "Giga", "Terra", "Peta", "Exa", "Zetta", "Yotta", "Ronna", "Quetta"
    };

    public NodeSIPfx(float x, float y) {
        super(x, y);
        outShortened = output("Shortened", ValueType.STRING, new DataValueString(""));
        inInput = input("Input", ValueType.NUMBER, new DataValueFloat(0));
        inShowFull = inputTruth("Show Full", false);

        recalcSize();
    }

    @Override
    public String type() {
        return "sipfx";
    }

    @Override
    protected void compute() {
        outShortened.publish(
                new DataValueString(format(inInput.read().value(), inShowFull.read().value())));
    }

    public static String format(double number, boolean full) {
        if (!Double.isFinite(number)) throw new PanelFormatException("SI value must be finite");
        int exponent = (int) Math.min(Math.floor(Math.log(number) / Math.log(1000)), 9);
        double scaled =
                exponent <= 0
                        ? number
                        : Math.floor(number / Math.pow(1000, exponent) * 100 + 0.5) / 100;
        return scaled + " " + (exponent <= 0 ? "" : (full ? FULL : PREFIX)[exponent - 1]);
    }
}
