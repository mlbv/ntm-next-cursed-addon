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

import com.leafia.control.nodes.ValuePrototype;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueCodec;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;

public record PanelEndpoint(
        BlockPos position,
        boolean available,
        List<String> inEvents,
        List<String> outEvents,
        Map<String, DataValue> queryPrototypes) {
    public PanelEndpoint {
        position = position.immutable();
        inEvents = List.copyOf(inEvents);
        outEvents = List.copyOf(outEvents);
        queryPrototypes = Collections.unmodifiableMap(new LinkedHashMap<>(queryPrototypes));
    }

    public List<String> queryNames() {
        return List.copyOf(queryPrototypes.keySet());
    }

    public DataValue queryPrototype(String name) {
        DataValue value = queryPrototypes.get(name);
        if (value == null)
            throw new PanelFormatException("Missing endpoint query declaration: " + name);
        return value;
    }

    public DataValue.DataType queryType(String name) {
        return queryPrototype(name).getType();
    }

    public Map<String, DataValue.DataType> queryTypes() {
        var types = new LinkedHashMap<String, DataValue.DataType>();
        queryPrototypes.forEach((name, value) -> types.put(name, value.getType()));
        return Collections.unmodifiableMap(types);
    }

    public static PanelEndpoint capture(BlockPos position, ControlProvider endpoint) {
        if (endpoint == null)
            return new PanelEndpoint(position, false, List.of(), List.of(), Map.of());
        var prototypes = new LinkedHashMap<String, DataValue>();
        endpoint.getQueryData()
                .forEach((name, value) -> prototypes.put(name, ValuePrototype.typeDefault(value)));
        return new PanelEndpoint(
                position, true, endpoint.getInEvents(), endpoint.getOutEvents(), prototypes);
    }

    public CompoundTag write() {
        var tag = new CompoundTag();
        tag.putLong("position", position.asLong());
        tag.putBoolean("available", available);
        tag.put("in", strings(inEvents));
        tag.put("out", strings(outEvents));
        tag.put("queries", DataValueCodec.encodeMap(queryPrototypes));
        return tag;
    }

    public static PanelEndpoint read(CompoundTag tag) {
        return new PanelEndpoint(
                BlockPos.of(tag.getLong("position").orElseThrow()),
                tag.getBoolean("available").orElseThrow(),
                readStrings(tag.getList("in").orElseThrow()),
                readStrings(tag.getList("out").orElseThrow()),
                DataValueCodec.decodeMap(tag.getCompound("queries").orElseThrow()));
    }

    private static ListTag strings(List<String> values) {
        var tags = new ListTag();
        for (var value : values) tags.add(StringTag.valueOf(value));
        return tags;
    }

    private static List<String> readStrings(ListTag tags) {
        var values = new ArrayList<String>(tags.size());
        for (int i = 0; i < tags.size(); i++) values.add(tags.getString(i).orElseThrow());
        return List.copyOf(values);
    }
}
