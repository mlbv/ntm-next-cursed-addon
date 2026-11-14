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

import com.hbm.handler.radio.RadioSystem;
import com.leafia.control.ControlProvider;
import com.leafia.control.InputPort;
import com.leafia.control.NodeSystem;
import com.leafia.control.ValueType;
import com.leafia.control.nodes.NodeOutput;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueComposite;
import com.leafia.control.types.DataValueEnum;
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueString;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public class NodeRoRSender extends NodeOutput {
    public final InputPort<DataValueString> inFrequency;
    public final InputPort<DataValue> inSignal;

    private final @Nullable Level level;

    public NodeRoRSender(float x, float y, @Nullable Level level) {
        super(x, y);
        this.level = level;
        inFrequency = input("Frequency", ValueType.STRING, new DataValueString(""));
        inSignal = input("Signal", ValueType.ANY, new DataValueString(""));

        recalcSize();
    }

    @Override
    public String type() {
        return "leafia_ror_sender";
    }

    @Override
    public boolean doOutput(
            ControlProvider from,
            Map<String, NodeSystem> sendNodeMap,
            Map<String, BlockPos> links) {
        String frequency = inFrequency.read().value();
        String signal =
                switch (inSignal.read()) {
                    case DataValueFloat number -> Integer.toString((int) number.value());
                    case DataValueString text -> text.value();
                    case DataValueBoolean value -> value.value() ? "1" : "0";
                    case DataValueEnum<?> value -> value.value().toString();
                    case DataValueComposite _ -> "< PACKED >";
                };
        if (level != null) RadioSystem.send(level, frequency, signal);
        return true;
    }
}
