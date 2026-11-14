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

import com.leafia.control.Control;
import com.leafia.control.ControlProvider;
import com.leafia.control.InputPort;
import com.leafia.control.NodeSystem;
import com.leafia.control.ValueType;
import com.leafia.control.graph.GraphControl;
import com.leafia.control.nodes.NodeOutput;
import com.leafia.control.types.DataValueFloat;
import java.util.Map;
import net.minecraft.core.BlockPos;

public class NodeGraphAdd extends NodeOutput {
    public final InputPort<DataValueFloat> inValue;

    private final Control ctrl;

    public NodeGraphAdd(float x, float y, Control ctrl) {
        super(x, y);
        this.ctrl = ctrl;
        inValue = input("Value", ValueType.NUMBER, new DataValueFloat(0));
        recalcSize();
    }

    @Override
    public String type() {
        return "leafia_graph";
    }

    @Override
    public boolean doOutput(
            ControlProvider from,
            Map<String, NodeSystem> sendNodeMap,
            Map<String, BlockPos> links) {
        if (!(ctrl instanceof GraphControl graph)) return true;
        graph.pushValue(inValue.read().value());
        return true;
    }
}
