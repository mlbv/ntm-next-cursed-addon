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

package com.leafia.control;

import com.leafia.control.nodes.Node;
import com.leafia.control.types.DataValue;
import net.minecraft.nbt.CompoundTag;

public abstract sealed class NodeConnection<T extends DataValue> permits InputPort, OutputPort {
    public final String name;
    public final Node parent;
    public final int index;
    public final boolean isInput;
    public final DataValue.DataType type;
    public final ValueType<T> valueType;
    private T defaultValue;

    protected NodeConnection(
            String name, Node parent, int index, boolean input, ValueType<T> type, T initial) {
        this.name = name;
        this.parent = parent;
        this.index = index;
        isInput = input;
        valueType = type;
        this.type = type.kind();
        defaultValue = type.check(initial);
    }

    public final T defaultValue() {
        return defaultValue;
    }

    protected final void updateDefault(T checked) {
        parent.requireDetachedDefinition();
        if (checked.equals(defaultValue)) return;
        defaultValue = checked;
        parent.connectionChanged();
    }

    public Node sourceNode() {
        return null;
    }

    public int sourceIndex() {
        return -1;
    }

    public boolean drawsLine() {
        return false;
    }

    public final CompoundTag writeToNBT(CompoundTag tag, NodeSystem system) {
        int node = sourceNode() == null ? -1 : system.nodes.indexOf(sourceNode());
        if (sourceNode() != null && node < 0)
            throw new IllegalStateException("Connection leaves its graph: " + name);
        tag.putString("name", name);
        tag.putInt("idx", index);
        tag.putBoolean("in", isInput);
        tag.putString("T", type.id());
        tag.put("D", defaultValue.writeToNBT());
        tag.putInt("Ni", node);
        tag.putInt("Ci", sourceIndex());
        tag.putBoolean("DL", drawsLine());
        return tag;
    }

    public final void readFromNBT(CompoundTag tag, NodeSystem system) {
        parent.requireDetachedDefinition();
        if (!name.equals(PanelTagRead.text(tag, "name", PanelLimits.MAX_KEY_LENGTH))
                || index != PanelTagRead.integer(tag, "idx")
                || isInput != PanelTagRead.bool(tag, "in")
                || !type.id().equals(PanelTagRead.text(tag, "T", PanelLimits.MAX_KEY_LENGTH))) {
            throw malformed("schema");
        }
        DataValue value = DataValue.newFromNBT(PanelTagRead.compound(tag, "D"));
        if (isInput) PortEdits.setDefault(this, value);
        else valueType.check(value);
        int node = PanelTagRead.integer(tag, "Ni");
        int output = PanelTagRead.integer(tag, "Ci");
        boolean line = PanelTagRead.bool(tag, "DL");
        if (node == -1) {
            if (output != -1 || line) throw malformed("unconnected edge");
            return;
        }
        if (!isInput || node < 0 || node >= system.nodes.size()) throw malformed("source node");
        system.connectAfterLoad(this, node, output, line);
    }

    private PanelFormatException malformed(String field) {
        return new PanelFormatException(
                "Invalid " + field + " on node " + parent.id() + " port " + name);
    }
}
