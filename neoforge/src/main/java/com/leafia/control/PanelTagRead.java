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

import java.util.UUID;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.StringTag;

public final class PanelTagRead {
    private PanelTagRead() {}

    public static CompoundTag compound(CompoundTag source, String field) {
        if (source.get(field) instanceof CompoundTag value) return value;
        throw new PanelFormatException(
                EditError.INVALID_DOCUMENT, path(field), "Missing or invalid panel compound");
    }

    public static String text(CompoundTag source, String field) {
        if (source.get(field) instanceof StringTag value) return value.value();
        throw invalid(field, "text");
    }

    public static String text(CompoundTag source, String field, int maximumLength) {
        String value = text(source, field);
        if (value.length() > maximumLength)
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED, path(field), "Panel text exceeds its limit");
        return value;
    }

    public static ListTag list(CompoundTag source, String field) {
        if (source.get(field) instanceof ListTag value) return value;
        throw invalid(field, "list");
    }

    public static float number(ListTag source, int index, String field) {
        if (source.get(index) instanceof FloatTag value && Float.isFinite(value.value()))
            return value.value();
        throw new PanelFormatException(
                EditError.INVALID_VALUE,
                path(field).element(index),
                "Missing or invalid panel finite float");
    }

    public static float number(CompoundTag source, String field) {
        if (source.get(field) instanceof FloatTag value && Float.isFinite(value.value()))
            return value.value();
        throw invalid(field, "finite float");
    }

    public static int integer(CompoundTag source, String field) {
        if (source.get(field) instanceof IntTag value) return value.value();
        throw invalid(field, "integer");
    }

    public static long longValue(CompoundTag source, String field) {
        if (source.get(field) instanceof LongTag value) return value.value();
        throw invalid(field, "long");
    }

    public static boolean bool(CompoundTag source, String field) {
        if (source.get(field) instanceof ByteTag value
                && (value.value() == 0 || value.value() == 1)) return value.value() == 1;
        throw invalid(field, "boolean byte");
    }

    public static int[] integers(CompoundTag source, String field) {
        if (source.get(field) instanceof IntArrayTag value) return value.getAsIntArray();
        throw invalid(field, "integer array");
    }

    public static UUID uuid(CompoundTag source, String field) {
        return uuid(text(source, field), path(field));
    }

    public static UUID uuid(String text, EditPath path) {
        final UUID parsed;
        try {
            parsed = UUID.fromString(text);
        } catch (IllegalArgumentException malformed) {
            throw new PanelFormatException(
                    EditError.INVALID_IDENTITY, path, "Invalid panel identity", malformed);
        }
        if (!parsed.toString().equals(text))
            throw new PanelFormatException(
                    EditError.INVALID_IDENTITY, path, "Noncanonical panel identity");
        return parsed;
    }

    private static PanelFormatException invalid(String field, String expected) {
        return new PanelFormatException(
                EditError.INVALID_VALUE, path(field), "Missing or invalid panel " + expected);
    }

    private static EditPath path(String field) {
        if (field.length() > PanelLimits.MAX_KEY_LENGTH)
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    EditPath.of(EditPath.Field.DOCUMENT),
                    "Panel field name exceeds its limit");
        return EditPath.ROOT.entry(field);
    }
}
