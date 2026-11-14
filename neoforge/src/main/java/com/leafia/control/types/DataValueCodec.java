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
import java.util.Set;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

public final class DataValueCodec {
    public static final int VERSION = 1;

    private DataValueCodec() {}

    public static CompoundTag encode(DataValue value) {
        validate(value);
        return write(value);
    }

    public static DataValue decode(Tag tag) {
        return read(tag, new Budget(), 0, "$");
    }

    public static CompoundTag encodeMap(Map<String, ? extends DataValue> values) {
        if (values.size() > PanelLimits.MAX_VARIABLES)
            throw new DataValueFormatException("Too many panel values");
        var budget = new Budget();
        values.forEach(
                (key, value) -> {
                    checkKey(key);
                    budget.text(key.length(), "$");
                    inspect(value, budget, 0, "$." + key);
                });
        var tag = new CompoundTag();
        values.forEach((key, value) -> tag.put(key, write(value)));
        return tag;
    }

    public static Map<String, DataValue> decodeMap(CompoundTag tag) {
        if (tag.size() > PanelLimits.MAX_VARIABLES) throw malformed("$", "too many panel values");
        var budget = new Budget();
        var values = new LinkedHashMap<String, DataValue>();
        for (var key : tag.keySet()) {
            readKey(key, budget, "$");
            values.put(key, read(tag.get(key), budget, 0, "$." + key));
        }
        return Collections.unmodifiableMap(values);
    }

    static void checkText(String value, String subject, int maximum) {
        if (value.length() > maximum)
            throw new DataValueFormatException(subject + " exceeds " + maximum + " characters");
    }

    public static void checkKey(String key) {
        checkText(key, "Panel key", PanelLimits.MAX_KEY_LENGTH);
        if (key.isBlank()) throw new DataValueFormatException("Panel keys must not be blank");
    }

    public static void validate(DataValue value) {
        inspect(value, new Budget(), 0, "$");
    }

    private static void inspect(DataValue value, Budget budget, int depth, String path) {
        budget.value(depth, path);
        switch (value) {
            case DataValueString string -> budget.text(string.value().length(), path);
            case DataValueComposite composite -> {
                for (var entry : composite.entries().entrySet()) {
                    budget.text(entry.getKey().length(), path);
                    inspect(entry.getValue(), budget, depth + 1, path + "." + entry.getKey());
                }
            }
            case DataValueEnum<?> enumeration ->
                    budget.text(
                            enumeration.domain().length() + enumeration.value().name().length(),
                            path);
            case DataValueFloat _,
                    DataValueBoolean _ -> {}
        }
    }

    private static CompoundTag write(DataValue value) {
        var tag = new CompoundTag();
        tag.putInt("version", VERSION);
        tag.putString("type", value.getType().id());
        switch (value) {
            case DataValueFloat number -> tag.putFloat("value", number.value());
            case DataValueBoolean bool -> tag.putBoolean("value", bool.value());
            case DataValueString string -> tag.putString("value", string.value());
            case DataValueEnum<?> enumeration -> {
                tag.putString("domain", enumeration.domain());
                tag.putString("value", enumeration.value().name());
            }
            case DataValueComposite composite -> {
                var members = new CompoundTag();
                composite.entries().forEach((key, member) -> members.put(key, write(member)));
                tag.put("value", members);
            }
        }
        return tag;
    }

    private static DataValue read(Tag source, Budget budget, int depth, String path) {
        budget.value(depth, path);
        if (!(source instanceof CompoundTag tag))
            throw malformed(path, "expected a tagged value compound");
        if (!(tag.get("version") instanceof IntTag version) || version.value() != VERSION) {
            throw malformed(path, "unsupported or missing value format version");
        }
        var type = string(tag, "type", path);
        if (type.length() > 16) throw malformed(path, "value type identifier is too long");
        shape(
                tag,
                path,
                type.equals("enum")
                        ? Set.of("version", "type", "domain", "value")
                        : Set.of("version", "type", "value"));
        return switch (type) {
            case "number" -> {
                if (!(tag.get("value") instanceof FloatTag number)
                        || !Float.isFinite(number.value())) {
                    throw malformed(path, "expected a finite float");
                }
                yield new DataValueFloat(number.value());
            }
            case "boolean" -> {
                if (!(tag.get("value") instanceof ByteTag bool)
                        || bool.value() != 0 && bool.value() != 1) {
                    throw malformed(path, "expected a boolean byte equal to zero or one");
                }
                yield DataValueBoolean.of(bool.value() == 1);
            }
            case "string" -> {
                var value = string(tag, "value", path);
                if (value.length() > PanelLimits.MAX_TEXT_LENGTH)
                    throw malformed(path, "string is too long");
                budget.text(value.length(), path);
                yield new DataValueString(value);
            }
            case "enum" -> {
                var domain = string(tag, "domain", path);
                var name = string(tag, "value", path);
                if (domain.length() > PanelLimits.MAX_KEY_LENGTH
                        || name.length() > PanelLimits.MAX_KEY_LENGTH) {
                    throw malformed(path, "enum identifier is too long");
                }
                budget.text(domain.length() + name.length(), path);
                try {
                    yield DataEnumDomains.decode(domain, name);
                } catch (IllegalArgumentException exception) {
                    throw new DataValueFormatException(
                            path + ": " + exception.getMessage(), exception);
                }
            }
            case "composite" -> {
                if (!(tag.get("value") instanceof CompoundTag members))
                    throw malformed(path, "expected composite members");
                if (members.size() > PanelLimits.MAX_COMPOSITE_MEMBERS)
                    throw malformed(path, "too many composite members");
                var values = new LinkedHashMap<String, DataValue>();
                for (var key : members.keySet()) {
                    readKey(key, budget, path);
                    values.put(key, read(members.get(key), budget, depth + 1, path + "." + key));
                }
                yield new DataValueComposite(values);
            }
            default -> throw malformed(path, "unknown value type: " + type);
        };
    }

    private static void readKey(String key, Budget budget, String path) {
        if (key.isBlank() || key.length() > PanelLimits.MAX_KEY_LENGTH)
            throw malformed(path, "invalid member key");
        budget.text(key.length(), path);
    }

    private static String string(CompoundTag tag, String key, String path) {
        if (!(tag.get(key) instanceof StringTag string))
            throw malformed(path, "expected string field " + key);
        return string.value();
    }

    private static void shape(CompoundTag tag, String path, Set<String> fields) {
        if (!tag.keySet().equals(fields))
            throw malformed(path, "unexpected or missing value fields");
    }

    private static DataValueFormatException malformed(String path, String message) {
        return new DataValueFormatException(path + ": " + message);
    }

    private static final class Budget {
        private int values;
        private int characters;

        void value(int depth, String path) {
            if (depth > PanelLimits.MAX_VALUE_DEPTH)
                throw malformed(path, "value nesting is too deep");
            if (++values > PanelLimits.MAX_VALUE_NODES) throw malformed(path, "too many values");
        }

        void text(int length, String path) {
            if (length > PanelLimits.MAX_VALUE_TEXT_CHARACTERS - characters)
                throw malformed(path, "total value text is too long");
            characters += length;
        }
    }
}
