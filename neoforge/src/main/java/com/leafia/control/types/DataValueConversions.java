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
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DataValueConversions {
    private DataValueConversions() {}

    public static boolean truth(DataValue value) {
        return switch (value) {
            case DataValueBoolean bool -> bool.value();
            case DataValueFloat number -> number.value() != 0;
            default ->
                    throw new DataValueFormatException(
                            "Cannot convert panel " + value.getType().id() + " to boolean");
        };
    }

    public static float number(DataValue value) {
        return switch (value) {
            case DataValueFloat number -> number.value();
            case DataValueBoolean bool -> bool.value() ? 1 : 0;
            case DataValueString string -> parseNumber(string.value());
            default ->
                    throw new DataValueFormatException(
                            "Cannot convert panel " + value.getType().id() + " to number");
        };
    }

    public static String text(DataValue value) {
        return switch (value) {
            case DataValueString string -> string.value();
            case DataValueFloat number -> Float.toString(number.value());
            case DataValueBoolean bool -> Boolean.toString(bool.value());
            case DataValueEnum<?> enumeration -> enumeration.value().toString();
            case DataValueComposite _ ->
                    throw new DataValueFormatException(
                            "A composite needs an explicit member to convert to text");
        };
    }

    public static <E extends Enum<E>> E enumeration(Class<E> domain, String name) {
        return DataEnumDomains.named(domain, name);
    }

    public static float parseNumber(String text) {
        try {
            var value = Float.parseFloat(text);
            if (!Float.isFinite(value))
                throw new DataValueFormatException("Panel numbers must be finite");
            return value;
        } catch (NumberFormatException exception) {
            throw new DataValueFormatException("Invalid panel number: " + text, exception);
        }
    }

    public static DataValueComposite fromLuaTable(Map<?, ?> table) {
        return luaTable(table, new IdentityHashMap<>(), new LuaBudget(), 0);
    }

    public static Map<String, Object> toLuaTable(DataValueComposite value) {
        var result = new LinkedHashMap<String, Object>();
        value.entries().forEach((key, member) -> result.put(key, luaValue(member)));
        return result;
    }

    private static Object luaValue(DataValue value) {
        return switch (value) {
            case DataValueFloat number -> (double) number.value();
            case DataValueBoolean bool -> bool.value();
            case DataValueString string -> string.value();
            case DataValueEnum<?> enumeration -> enumeration.value().name();
            case DataValueComposite composite -> toLuaTable(composite);
        };
    }

    private static DataValueComposite luaTable(
            Map<?, ?> table,
            IdentityHashMap<Map<?, ?>, Boolean> active,
            LuaBudget budget,
            int depth) {
        budget.value(depth);
        if (table.size() > PanelLimits.MAX_COMPOSITE_MEMBERS) {
            throw new DataValueFormatException("Too many Lua panel table entries");
        }
        if (active.put(table, Boolean.TRUE) != null)
            throw new DataValueFormatException("Cyclic Lua panel table");
        try {
            var values = new LinkedHashMap<String, DataValue>();
            for (var entry : table.entrySet()) {
                if (!(entry.getKey() instanceof String key))
                    throw new DataValueFormatException("Lua panel table keys must be strings");
                DataValueCodec.checkKey(key);
                budget.text(key.length());
                values.put(key, luaValue(entry.getValue(), active, budget, depth + 1));
            }
            return new DataValueComposite(values);
        } finally {
            active.remove(table);
        }
    }

    private static DataValue luaValue(
            Object source,
            IdentityHashMap<Map<?, ?>, Boolean> active,
            LuaBudget budget,
            int depth) {
        if (source instanceof Map<?, ?> table) return luaTable(table, active, budget, depth);
        budget.value(depth);
        return switch (source) {
            case String string -> {
                budget.text(string.length());
                yield new DataValueString(string);
            }
            case Boolean bool -> DataValueBoolean.of(bool);
            case Number number -> {
                var value = number.doubleValue();
                if (!Double.isFinite(value) || Math.abs(value) > Float.MAX_VALUE) {
                    throw new DataValueFormatException("Lua panel numbers must fit a finite float");
                }
                var narrowed = (float) value;
                if (value != 0 && narrowed == 0)
                    throw new DataValueFormatException("Lua panel number underflows a float");
                yield new DataValueFloat(narrowed);
            }
            default -> throw new DataValueFormatException("Unsupported Lua panel table value");
        };
    }

    private static final class LuaBudget {
        private int values;
        private int characters;

        void value(int depth) {
            if (depth > PanelLimits.MAX_VALUE_DEPTH || ++values > PanelLimits.MAX_VALUE_NODES) {
                throw new DataValueFormatException("Lua panel table exceeds the value budget");
            }
        }

        void text(int length) {
            if (length > PanelLimits.MAX_VALUE_TEXT_CHARACTERS - characters) {
                throw new DataValueFormatException("Lua panel table exceeds the text budget");
            }
            characters += length;
        }
    }
}
