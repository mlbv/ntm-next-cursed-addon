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

import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueCodec;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;

public record RuntimeVariableSnapshot(
        Map<String, DataValue> globals, Map<UUID, Map<String, DataValue>> controls) {
    public RuntimeVariableSnapshot {
        globals = values(globals);
        if (controls.size() > PanelLimits.MAX_CONTROLS)
            throw limit("Runtime variable view has too many controls");
        var copy = new LinkedHashMap<UUID, Map<String, DataValue>>();
        var cost = PanelWireBudget.valueEntries(globals);
        for (var entry : controls.entrySet()) {
            var variables = values(entry.getValue());
            copy.put(entry.getKey(), variables);
            cost = cost.plus(PanelWireBudget.valueEntries(variables));
        }
        PanelWireBudget.requireVariables(cost, EditPath.of(EditPath.Field.VARIABLES));
        controls = Collections.unmodifiableMap(copy);
    }

    private static Map<String, DataValue> values(Map<String, DataValue> values) {
        if (values.size() > PanelLimits.MAX_VARIABLES)
            throw limit("Runtime variable view has too many values");
        values.keySet().forEach(DataValueCodec::checkKey);
        return Collections.unmodifiableMap(new LinkedHashMap<>(values));
    }

    public static RuntimeVariableSnapshot capture(ControlPanel panel) {
        var controls = new LinkedHashMap<UUID, Map<String, DataValue>>();
        for (var control : panel.controls) {
            if (controls.putIfAbsent(control.id(), control.vars) != null)
                throw new IllegalStateException(
                        "Duplicate control identity in runtime variable view");
        }
        return new RuntimeVariableSnapshot(panel.globalVars, controls);
    }

    public CompoundTag encode() {
        var tag = new CompoundTag();
        tag.put("globals", Control.writeDataMap(globals));
        var controls = new CompoundTag();
        this.controls.forEach(
                (id, variables) -> controls.put(id.toString(), Control.writeDataMap(variables)));
        tag.put("controls", controls);
        return tag;
    }

    public static RuntimeVariableSnapshot decode(CompoundTag tag) {
        if (!tag.keySet().equals(Set.of("globals", "controls")))
            throw invalid("Invalid runtime variable view fields");
        var globals = readValues(tag.getCompound("globals").orElseThrow());
        var encodedControls = tag.getCompound("controls").orElseThrow();
        if (encodedControls.size() > PanelLimits.MAX_CONTROLS)
            throw limit("Runtime variable view has too many controls");
        var controls = new LinkedHashMap<UUID, Map<String, DataValue>>();
        for (var name : encodedControls.keySet()) {
            UUID id;
            try {
                id = UUID.fromString(name);
            } catch (IllegalArgumentException invalid) {
                throw invalid("Invalid runtime variable control identity");
            }
            if (!id.toString().equals(name))
                throw invalid("Non-canonical runtime variable control identity");
            controls.put(id, readValues(encodedControls.getCompound(name).orElseThrow()));
        }
        return new RuntimeVariableSnapshot(globals, controls);
    }

    private static Map<String, DataValue> readValues(CompoundTag tag) {
        if (tag.size() > PanelLimits.MAX_VARIABLES)
            throw limit("Runtime variable view has too many values");
        var values = new LinkedHashMap<String, DataValue>();
        for (var key : tag.keySet()) {
            DataValueCodec.checkKey(key);
            values.put(key, DataValueCodec.decode(tag.get(key)));
        }
        return values;
    }

    private static PanelFormatException limit(String message) {
        return new PanelFormatException(
                EditError.LIMIT_EXCEEDED, EditPath.of(EditPath.Field.VARIABLES), message);
    }

    private static PanelFormatException invalid(String message) {
        return new PanelFormatException(
                EditError.INVALID_VALUE, EditPath.of(EditPath.Field.VARIABLES), message);
    }
}
