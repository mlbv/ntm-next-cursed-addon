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

import com.leafia.control.ControlProvider;
import com.leafia.control.NodeSystem;
import com.leafia.control.TruthInputPort;
import java.util.Map;
import net.minecraft.core.BlockPos;

public class NodeCancelEvent extends NodeOutput {
    public final TruthInputPort inDoCancel;

    public NodeCancelEvent(float x, float y) {
        super(x, y);
        inDoCancel = inputTruth("do cancel", false);
        recalcSize();
    }

    @Override
    public String type() {
        return "cancelEvent";
    }

    @Override
    public boolean doOutput(
            ControlProvider from,
            Map<String, NodeSystem> sendNodeMap,
            Map<String, BlockPos> links) {
        return !inDoCancel.read().value();
    }
}
