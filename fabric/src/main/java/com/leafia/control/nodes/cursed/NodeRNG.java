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
import com.leafia.control.PanelLimits;
import com.leafia.control.ValueType;
import com.leafia.control.nodes.Node;
import com.leafia.control.types.DataValueFloat;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class NodeRNG extends Node {
    public final OutputPort<DataValueFloat> outRandom;
    public final InputPort<DataValueFloat> inMin;
    public final InputPort<DataValueFloat> inMax;

    private final RandomSource random;

    public NodeRNG(float x, float y, Level level) {
        this(x, y, level.getRandom());
    }

    public NodeRNG(float x, float y, RandomSource random) {
        super(x, y);
        this.random = random;
        outRandom = output("Random", ValueType.NUMBER, new DataValueFloat(0));
        inMin = input("Min", ValueType.NUMBER, new DataValueFloat(0));
        inMax = input("Max", ValueType.NUMBER, new DataValueFloat(1));

        recalcSize();
    }

    @Override
    public String type() {
        return "leafia_rng";
    }

    @Override
    protected boolean tracksDependencyChanges() {
        return false;
    }

    @Override
    protected void compute() {
        float rawMin = inMin.read().value();
        float rawMax = inMax.read().value();
        int minimum = (int) rawMin;
        int maximum = (int) rawMax;
        if (minimum > maximum) throw fault(ControlProblem.INVALID_RANGE, minimum + "," + maximum);
        long width = (long) maximum - minimum + 1;
        if (width <= Integer.MAX_VALUE) {
            outRandom.publish(new DataValueFloat(random.nextInt((int) width) + minimum));
            return;
        }
        for (int attempt = 0; attempt < PanelLimits.MAX_RANDOM_ATTEMPTS; attempt++) {
            int draw = random.nextInt();
            if (draw >= minimum && draw <= maximum) {
                outRandom.publish(new DataValueFloat(draw));
                return;
            }
        }
        throw fault(
                ControlProblem.EVALUATION_BUDGET,
                Integer.toString(PanelLimits.MAX_RANDOM_ATTEMPTS));
    }
}
