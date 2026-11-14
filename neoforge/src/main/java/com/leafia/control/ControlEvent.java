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

import com.leafia.control.types.*;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueEnum;
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueString;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;

public final class ControlEvent {
    public final String name;
    public final Map<String, DataValue> vars;
    private final ControlEvents.Definition definition;
    private final Map<String, DataValue> values = new LinkedHashMap<>();

    private ControlEvent(ControlEvents.Definition definition) {
        this.definition = definition;
        name = definition.name();
        for (var field : definition.fields()) values.put(field.name(), field.initial());
        vars = Collections.unmodifiableMap(values);
    }

    public <T extends DataValue> T get(EventKey<T> key) {
        var field = definition.field(key.name());
        if (!field.type().accepts(key.type()) || !key.type().accepts(field.type()))
            throw new IllegalArgumentException("Wrong event key: " + key.name());
        return key.type().check(values.get(key.name()));
    }

    public <T extends DataValue> ControlEvent set(EventKey<T> key, T value) {
        var field = definition.field(key.name());
        if (!field.type().accepts(key.type()))
            throw new IllegalArgumentException("Wrong event key: " + key.name());
        values.put(key.name(), key.type().check(value));
        return this;
    }

    public ControlEvent set(EventKey<DataValueFloat> key, float value) {
        return set(key, new DataValueFloat(value));
    }

    public ControlEvent set(EventKey<DataValueBoolean> key, boolean value) {
        return set(key, new DataValueBoolean(value));
    }

    public ControlEvent set(EventKey<DataValueString> key, String value) {
        return set(key, new DataValueString(value));
    }

    public <E extends Enum<E>> ControlEvent set(EventKey<DataValueEnum<E>> key, E value) {
        return set(key, new DataValueEnum<>(value));
    }

    public ControlEvent setDynamic(String name, DataValue value) {
        values.put(name, definition.field(name).type().check(value));
        return this;
    }

    public ControlEvent copy() {
        var copy = new ControlEvent(definition);
        copy.values.clear();
        copy.values.putAll(values);
        return copy;
    }

    public CompoundTag writeToNBT(CompoundTag tag) {
        tag.putString("name", name);
        var entries = new CompoundTag();
        values.forEach((key, value) -> entries.put(key, value.writeToNBT()));
        tag.put("vars", entries);
        return tag;
    }

    public static ControlEvent readFromNBT(CompoundTag tag) {
        var event =
                newEvent(
                        tag.getString("name")
                                .orElseThrow(() -> new PanelFormatException("Missing event name")));
        var entries =
                tag.getCompound("vars")
                        .orElseThrow(() -> new PanelFormatException("Missing event payload"));
        if (entries.size() > event.definition.fields().size() + 3)
            throw new PanelFormatException("Unexpected event fields: " + event.name);
        for (var field : event.definition.fields())
            if (!entries.contains(field.name()))
                throw new PanelFormatException("Missing event field: " + field.name());
        for (String key : entries.keySet())
            event.setDynamic(key, DataValue.newFromNBT(entries.get(key)));
        return event;
    }

    public static ControlEvent newEvent(String name) {
        var event = new ControlEvent(ControlEvents.definition(name));
        return event;
    }

    public static ControlEvent getRegisteredEvent(String name) {
        return newEvent(name);
    }

    public static void init() {
        ControlEvents.names();
    }
}
