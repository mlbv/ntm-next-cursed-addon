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

package com.leafia.control.types;

import com.leafia.control.PanelLimits;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class DataValueComposite extends DataValue {
    private final Map<String, DataValue> members;

    public DataValueComposite() {
        this(Map.of());
    }

    public DataValueComposite(Map<String, ? extends DataValue> members) {
        if (members.size() > PanelLimits.MAX_COMPOSITE_MEMBERS) {
            throw new DataValueFormatException(
                    "Too many panel composite members: " + members.size());
        }
        var copy = new LinkedHashMap<String, DataValue>();
        members.forEach(
                (key, value) -> {
                    DataValueCodec.checkKey(key);
                    copy.put(key, Objects.requireNonNull(value, "Panel composite member " + key));
                });
        this.members = Collections.unmodifiableMap(copy);
        DataValueCodec.validate(this);
    }

    public DataValue get(String key) {
        return find(key)
                .orElseThrow(
                        () -> new NoSuchElementException("Missing panel composite member: " + key));
    }

    public Optional<DataValue> find(String key) {
        return Optional.ofNullable(members.get(key));
    }

    public Map<String, DataValue> entries() {
        return members;
    }

    public DataValueComposite withValue(String key, DataValue value) {
        DataValueCodec.checkKey(key);
        Objects.requireNonNull(value, "Panel composite member " + key);
        if (value.equals(members.get(key))) return this;
        var copy = new LinkedHashMap<>(members);
        copy.put(key, value);
        return new DataValueComposite(copy);
    }

    public DataValueComposite withoutValue(String key) {
        DataValueCodec.checkKey(key);
        if (!members.containsKey(key)) return this;
        var copy = new LinkedHashMap<>(members);
        copy.remove(key);
        return new DataValueComposite(copy);
    }

    public static DataValueComposite fromLuaTable(Map<?, ?> table) {
        return DataValueConversions.fromLuaTable(table);
    }

    public Set<String> values() {
        return members.keySet();
    }

    @Override
    public DataType getType() {
        return DataType.COMPOSITE;
    }

    @Override
    public DataValueComposite copy() {
        return this;
    }

    @Override
    public String toString() {
        return "< PACKED >";
    }

    @Override
    public boolean equals(Object object) {
        return this == object
                || object instanceof DataValueComposite other && members.equals(other.members);
    }

    @Override
    public int hashCode() {
        return members.hashCode();
    }
}
