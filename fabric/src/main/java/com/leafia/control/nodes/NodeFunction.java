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

import com.leafia.control.TruthInputPort;

public final class NodeFunction extends Node {
    public final TruthInputPort inEnable;
    private boolean condition;

    public NodeFunction(float x, float y) {
        super(x, y);
        inEnable = inputTruth("Enable", false);
        editorElements = 1;

        recalcSize();
    }

    public TruthInputPort enable() {
        return inEnable;
    }

    public boolean enabled() {
        evaluateState();
        return condition;
    }

    @Override
    public String type() {
        return "function";
    }

    @Override
    protected Runnable preserveEventBinding() {
        boolean saved = condition;
        return () -> condition = saved;
    }

    @Override
    protected void compute() {
        condition = inEnable.read().value();
    }
}
