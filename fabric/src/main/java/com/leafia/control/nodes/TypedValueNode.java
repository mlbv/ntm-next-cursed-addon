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

import com.leafia.control.NodeConnection;
import com.leafia.control.NodeSystem;
import com.leafia.control.PanelTagRead;
import com.leafia.control.PortEdits;
import com.leafia.control.types.DataValue;
import java.util.function.Function;
import net.minecraft.nbt.CompoundTag;

public abstract class TypedValueNode extends BudgetedNode {
    private ValuePrototype<?> prototype;
    private boolean initialized;

    protected TypedValueNode(float x, float y, DataValue initial) {
        super(x, y);
        prototype = ValuePrototype.of(initial);
    }

    public final DataValue valuePrototype() {
        return prototype.initial();
    }

    public final TypedValueNode setValuePrototype(DataValue initial) {
        requireDetachedDefinition();
        ValuePrototype<?> next = ValuePrototype.of(initial);
        if (!initialized || !prototype.initial().equals(initial)) rebuildSelectedValue(next);
        return this;
    }

    protected final void initializeValuePorts() {
        rebuildSelectedValue(prototype);
    }

    protected final <T extends DataValue, R> R bindValuePrototype(
            ValuePrototype<T> selected, Function<ValuePrototype<T>, R> builder) {
        boolean changed = !prototype.initial().equals(selected.initial());
        beforeValuePrototypeChange(selected.initial());
        for (NodeConnection<?> port : inputs) PortEdits.disconnect(port);
        resetInputs();
        resetOutputs();
        prototype = selected;
        R result = builder.apply(selected);
        initialized = true;
        recalcSize();
        resetEvaluation();
        if (changed) savedStateChanged();
        return result;
    }

    protected void beforeValuePrototypeChange(DataValue initial) {}

    private <T extends DataValue> void rebuildSelectedValue(ValuePrototype<T> selected) {
        bindValuePrototype(
                selected,
                value -> {
                    rebuildValuePorts(value);
                    return null;
                });
    }

    protected abstract <T extends DataValue> void rebuildValuePorts(ValuePrototype<T> selected);

    @Override
    public CompoundTag writeToNBT(CompoundTag tag, NodeSystem system) {
        tag.put("valuePrototype", prototype.initial().writeToNBT());
        return super.writeToNBT(tag, system);
    }

    @Override
    public void readFromNBT(CompoundTag tag, NodeSystem system) {
        requireDetachedDefinition();
        restoreStateField(
                "valuePrototype",
                () ->
                        setValuePrototype(
                                DataValue.newFromNBT(
                                        PanelTagRead.compound(tag, "valuePrototype"))));
        super.readFromNBT(tag, system);
    }
}
