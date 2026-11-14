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
import com.leafia.control.NodeSystem;
import com.leafia.control.OutputPort;
import com.leafia.control.PanelTagRead;
import com.leafia.control.ValueWireCost;
import com.leafia.control.nodes.TypedValueNode;
import com.leafia.control.nodes.ValuePrototype;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import net.minecraft.nbt.CompoundTag;

public class NodeCache extends TypedValueNode {
    private static final ValueWireCost PREVIOUS_HEADER_COST = stateEntryHeaderCost("previous");

    private static final class Ports<T extends DataValue> {
        final InputPort<T> input;
        final OutputPort<T> output;
        T previous;

        Ports(InputPort<T> input, OutputPort<T> output, T previous) {
            this.input = input;
            this.output = output;
            this.previous = previous;
            output.withFeedback(() -> this.previous);
        }
    }

    private Ports<?> ports;

    public NodeCache(float x, float y) {
        super(x, y, new DataValueFloat(0));
        editorElements = 1;
        initializeValuePorts();
    }

    @Override
    protected void beforeValuePrototypeChange(DataValue initial) {
        replaceRuntimeStateCost(PREVIOUS_HEADER_COST.plus(initial.wireCost()));
    }

    @Override
    protected <T extends DataValue> void rebuildValuePorts(ValuePrototype<T> selected) {
        ports =
                new Ports<>(
                        selected.input(this, "Input"),
                        selected.output(this, "Output"),
                        selected.initial());
    }

    @Override
    public String type() {
        return "leafia_cache";
    }

    @Override
    protected boolean tracksDependencyChanges() {
        return false;
    }

    @Override
    protected void compute() {
        advance(ports);
    }

    private <T extends DataValue> void advance(Ports<T> state) {
        T value = state.input.read();
        if (!state.previous.equals(value)) {
            replaceRuntimeStateCost(PREVIOUS_HEADER_COST.plus(value.wireCost()));
            state.previous = value;
            savedStateChanged();
        }
        state.output.publish(value);
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag, NodeSystem system) {
        tag.put("previous", ports.previous.writeToNBT());
        return super.writeToNBT(tag, system);
    }

    @Override
    public void readFromNBT(CompoundTag tag, NodeSystem system) {
        requireDetachedDefinition();
        super.readFromNBT(tag, system);
        restorePrevious(ports, DataValue.newFromNBT(PanelTagRead.compound(tag, "previous")));
    }

    private <T extends DataValue> void restorePrevious(Ports<T> state, DataValue value) {
        T checked = state.output.valueType.check(value);
        restoreStateField(
                "previous",
                () -> replaceRuntimeStateCost(PREVIOUS_HEADER_COST.plus(checked.wireCost())));
        state.previous = checked;
    }
}
