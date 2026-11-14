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

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UTFDataFormatException;
import java.io.UncheckedIOException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

public record ValueWireCost(long heapBytes, long wireBytes) {
    private static final long COMPOUND_BASE_HEAP = 48;
    public static final ValueWireCost ZERO = new ValueWireCost(0, 0);
    public static final ValueWireCost EMPTY_COMPOUND = measure(new CompoundTag());

    public ValueWireCost {
        if (heapBytes < 0 || wireBytes < 0)
            throw new IllegalArgumentException("Negative panel wire cost");
    }

    public ValueWireCost plus(ValueWireCost other) {
        return new ValueWireCost(
                Math.addExact(heapBytes, other.heapBytes),
                Math.addExact(wireBytes, other.wireBytes));
    }

    public ValueWireCost minus(ValueWireCost other) {
        return new ValueWireCost(
                Math.subtractExact(heapBytes, other.heapBytes),
                Math.subtractExact(wireBytes, other.wireBytes));
    }

    public ValueWireCost namedEntry(String key) {
        return namedEntry(key, heapBytes, wireBytes);
    }

    public static ValueWireCost namedEntry(String key, long heapBytes, long wireBytes) {
        var utfBytes = modifiedUtfBytes(key);
        return new ValueWireCost(
                Math.addExact(heapBytes, entryHeapBytes(key, utfBytes)),
                Math.addExact(wireBytes, 3L + utfBytes));
    }

    private static long entryHeapBytes(String key, long utfBytes) {
        return 64L + 2L * key.length();
    }

    public ValueWireCost networkRoot() {
        return new ValueWireCost(heapBytes, Math.addExact(wireBytes, 1));
    }

    public boolean fits(ValueWireCost limit) {
        return heapBytes <= limit.heapBytes && wireBytes <= limit.wireBytes;
    }

    public static ValueWireCost measure(Tag tag) {
        long heap = accountedHeap(tag, 0);
        try (var output = new DataOutputStream(OutputStream.nullOutputStream())) {
            tag.write(output);
            if (output.size() == Integer.MAX_VALUE)
                throw limit("Panel NBT wire cost exceeds the counting range");
            return new ValueWireCost(heap, output.size());
        } catch (UTFDataFormatException tooLong) {
            throw limit("Panel NBT string exceeds the modified UTF-8 wire limit");
        } catch (IOException failure) {
            throw new UncheckedIOException("Cannot measure panel NBT payload", failure);
        }
    }

    public static ValueWireCost textCost(String value) {
        var utfBytes = modifiedUtfBytes(value);
        return new ValueWireCost(textHeapBytes(value, utfBytes), 2L + utfBytes);
    }

    private static long textHeapBytes(String value, long utfBytes) {
        return 36L + 2L * value.length();
    }

    private static long accountedHeap(Tag tag, int depth) {
        return switch (tag) {
            case CompoundTag compound -> {
                requireDepth(depth);
                long size = COMPOUND_BASE_HEAP;
                for (var entry : compound.entrySet())
                    size =
                            Math.addExact(
                                    size,
                                    Math.addExact(
                                            entryHeapBytes(
                                                    entry.getKey(),
                                                    modifiedUtfBytes(entry.getKey())),
                                            accountedHeap(entry.getValue(), depth + 1)));
                yield size;
            }
            case ListTag list -> {
                requireDepth(depth);
                byte rawType = 0;
                for (var child : list) {
                    if (rawType == 0) rawType = child.getId();
                    else if (rawType != child.getId()) {
                        rawType = Tag.TAG_COMPOUND;
                        break;
                    }
                }
                long size = 36L + 4L * list.size();
                for (var child : list) {
                    boolean wrapped =
                            rawType == Tag.TAG_COMPOUND
                                    && (!(child instanceof CompoundTag compound)
                                            || compound.size() == 1 && compound.contains(""));
                    if (wrapped) requireDepth(depth + 1);
                    long childCost = accountedHeap(child, depth + (wrapped ? 2 : 1));
                    long wrapperCost = wrapped ? COMPOUND_BASE_HEAP + entryHeapBytes("", 0) : 0;
                    size = Math.addExact(size, Math.addExact(childCost, wrapperCost));
                }
                yield size;
            }
            case StringTag string ->
                    textHeapBytes(string.value(), modifiedUtfBytes(string.value()));
            default -> {
                long size = tag.sizeInBytes();
                if (size < 0) throw limit("Panel NBT heap cost overflow");
                yield size;
            }
        };
    }

    private static void requireDepth(int depth) {
        if (depth >= Tag.MAX_DEPTH) throw limit("Panel NBT exceeds the decoder depth limit");
    }

    private static int modifiedUtfBytes(String value) {
        long size = 0;
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            size += character >= 1 && character <= 0x7F ? 1 : character <= 0x7FF ? 2 : 3;
            if (size > 65535) throw limit("Panel NBT key exceeds the modified UTF-8 wire limit");
        }
        return (int) size;
    }

    private static PanelFormatException limit(String detail) {
        return new PanelFormatException(
                EditError.LIMIT_EXCEEDED, EditPath.of(EditPath.Field.DOCUMENT), detail);
    }
}
