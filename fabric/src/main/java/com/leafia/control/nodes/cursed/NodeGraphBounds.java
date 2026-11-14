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
import com.leafia.control.ControlProblem;
import com.leafia.control.OutputPort;
import com.leafia.control.ValueType;
import com.leafia.control.graph.GraphControl;
import com.leafia.control.nodes.Node;
import com.leafia.control.types.DataValueFloat;

public class NodeGraphBounds extends Node {
    public final OutputPort<DataValueFloat> outHighest;
    public final OutputPort<DataValueFloat> outLowest;

    private final Control ctrl;

    public NodeGraphBounds(float x, float y, Control ctrl) {
        super(x, y);
        this.ctrl = ctrl;
        outHighest = output("Highest", ValueType.NUMBER, new DataValueFloat(1));
        outLowest = output("Lowest", ValueType.NUMBER, new DataValueFloat(0));
        recalcSize();
    }

    @Override
    public String type() {
        return "leafia_graph_bounds";
    }

    @Override
    protected boolean cacheResult() {
        return false;
    }

    @Override
    protected void compute() {
        if (!(ctrl instanceof GraphControl graph)) {
            outHighest.publish(new DataValueFloat(0));
            outLowest.publish(new DataValueFloat(0));
            return;
        }
        double min = 0;
        double max = 0;
        boolean first = true;
        for (int index = 0, count = graph.sampleCount(); index < count; index++) {
            double value = graph.sample(index);
            min = first ? value : Math.min(min, value);
            max = first ? value : Math.max(max, value);
            first = false;
        }
        if (!Float.isFinite((float) min) || !Float.isFinite((float) max))
            throw fault(ControlProblem.MATH_DOMAIN, min + "," + max);
        outHighest.publish(new DataValueFloat((float) max));
        outLowest.publish(new DataValueFloat((float) min));
    }
}
