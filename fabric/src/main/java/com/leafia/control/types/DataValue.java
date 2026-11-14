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

import com.leafia.control.ValueWireCost;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

public abstract sealed class DataValue
        permits DataValueFloat,
                DataValueBoolean,
                DataValueString,
                DataValueEnum,
                DataValueComposite {
    private long cachedWireBytes;
    private volatile long cachedHeapBytes = -1;

    public final ValueWireCost wireCost() {
        return new ValueWireCost(wireHeapBytes(), cachedWireBytes);
    }

    public final long wireHeapBytes() {
        if (cachedHeapBytes < 0) initializeWireCost();
        return cachedHeapBytes;
    }

    public final long wirePayloadBytes() {
        if (cachedHeapBytes < 0) initializeWireCost();
        return cachedWireBytes;
    }

    private synchronized void initializeWireCost() {
        if (cachedHeapBytes >= 0) return;
        switch (this) {
            case DataValueFloat _ -> {
                cachedWireBytes = ScalarWireCosts.NUMBER_WIRE;
                cachedHeapBytes = ScalarWireCosts.NUMBER_HEAP;
            }
            case DataValueBoolean _ -> {
                cachedWireBytes = ScalarWireCosts.BOOLEAN_WIRE;
                cachedHeapBytes = ScalarWireCosts.BOOLEAN_HEAP;
            }
            default -> {
                var measured = ValueWireCost.measure(DataValueCodec.encode(this));
                cachedWireBytes = measured.wireBytes();
                cachedHeapBytes = measured.heapBytes();
            }
        }
    }

    private static final class ScalarWireCosts {
        private static final long NUMBER_HEAP;
        private static final long NUMBER_WIRE;
        private static final long BOOLEAN_HEAP;
        private static final long BOOLEAN_WIRE;

        static {
            var number = ValueWireCost.measure(DataValueCodec.encode(new DataValueFloat(0)));
            var logical = ValueWireCost.measure(DataValueCodec.encode(DataValueBoolean.of(false)));
            NUMBER_HEAP = number.heapBytes();
            NUMBER_WIRE = number.wireBytes();
            BOOLEAN_HEAP = logical.heapBytes();
            BOOLEAN_WIRE = logical.wireBytes();
        }
    }

    public abstract DataType getType();

    public abstract DataValue copy();

    public final CompoundTag writeToNBT() {
        return DataValueCodec.encode(this);
    }

    public static DataValue newFromNBT(Tag tag) {
        return DataValueCodec.decode(tag);
    }

    public enum DataType {
        GENERIC("generic", 0.5F, 0.5F, 0.5F),
        NUMBER("number", 0.4F, 0.6F, 0),
        BOOLEAN("boolean", 0.9F, 0.7F, 0.1F),
        STRING("string", 0, 1, 1),
        ENUM("enum", 0.5F, 0.29F, 0),
        COMPOSITE("composite", 1F, 0.399F, 0.842F);

        private final String id;
        private final float red;
        private final float green;
        private final float blue;

        DataType(String id, float red, float green, float blue) {
            this.id = id;
            this.red = red;
            this.green = green;
            this.blue = blue;
        }

        public String id() {
            return id;
        }

        public float red() {
            return red;
        }

        public float green() {
            return green;
        }

        public float blue() {
            return blue;
        }

        public static DataType fromId(String id) {
            return switch (id) {
                case "generic" -> GENERIC;
                case "number" -> NUMBER;
                case "boolean" -> BOOLEAN;
                case "string" -> STRING;
                case "enum" -> ENUM;
                case "composite" -> COMPOSITE;
                default -> throw new DataValueFormatException("Unknown panel value type: " + id);
            };
        }
    }
}
