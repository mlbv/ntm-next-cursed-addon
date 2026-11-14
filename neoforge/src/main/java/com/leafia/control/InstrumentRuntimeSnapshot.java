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

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntTag;

public sealed interface InstrumentRuntimeSnapshot
        permits InstrumentRuntimeSnapshot.None,
                InstrumentRuntimeSnapshot.CurrentLevel,
                InstrumentRuntimeSnapshot.CurrentAngle,
                InstrumentRuntimeSnapshot.TextStep,
                InstrumentRuntimeSnapshot.GraphSamples {
    enum None implements InstrumentRuntimeSnapshot {
        INSTANCE
    }

    record CurrentLevel(float value) implements InstrumentRuntimeSnapshot {
        public CurrentLevel {
            requireFinite(value, "currentLevel");
        }
    }

    record CurrentAngle(float value) implements InstrumentRuntimeSnapshot {
        public CurrentAngle {
            requireFinite(value, "currentAngle");
        }
    }

    record TextStep(int value) implements InstrumentRuntimeSnapshot {}

    static CurrentLevel readLevel(CompoundTag tag) {
        return new CurrentLevel(exactFloat(tag, "currentLevel"));
    }

    static CurrentAngle readAngle(CompoundTag tag) {
        return new CurrentAngle(exactFloat(tag, "currentAngle"));
    }

    static TextStep readTextStep(CompoundTag tag, int duration) {
        if (!(tag.get("current") instanceof IntTag))
            throw malformed("current", "Missing or invalid brightness step");
        var value = tag.getInt("current").orElseThrow();
        if (value < 0 || value > duration)
            throw malformed("current", "Brightness step leaves its authored duration");
        return new TextStep(value);
    }

    final class GraphSamples implements InstrumentRuntimeSnapshot {
        private final float[] values;

        private GraphSamples(float[] ownedValues) {
            values = ownedValues;
        }

        public static GraphSamples read(CompoundTag tag, int expectedSize) {
            var samples =
                    tag.getList("graphData")
                            .orElseThrow(() -> malformed("graphData", "Missing graph samples"));
            if (samples.size() != expectedSize)
                throw malformed("graphData", "Graph sample count differs from its configuration");
            var values = new float[expectedSize];
            for (var index = 0; index < values.length; index++) {
                if (!(samples.get(index) instanceof FloatTag))
                    throw malformed("graphData", "Invalid graph sample type");
                values[index] = samples.getFloat(index).orElseThrow();
                if (!Float.isFinite(values[index]))
                    throw new PanelFormatException(
                            EditError.INVALID_VALUE,
                            EditPath.ROOT.entry("graphData").element(index),
                            "Non-finite graph sample");
            }
            return new GraphSamples(values);
        }

        public int size() {
            return values.length;
        }

        public void copyTo(double[] destination) {
            if (destination.length != values.length)
                throw new IllegalStateException("Graph snapshot shape changed before application");
            for (var index = 0; index < values.length; index++) destination[index] = values[index];
        }
    }

    private static float exactFloat(CompoundTag tag, String field) {
        if (!(tag.get(field) instanceof FloatTag))
            throw malformed(field, "Missing or invalid animation state");
        var value = tag.getFloat(field).orElseThrow();
        return value;
    }

    private static void requireFinite(float value, String field) {
        if (!Float.isFinite(value)) throw malformed(field, "Non-finite animation state");
    }

    private static PanelFormatException malformed(String field, String detail) {
        return new PanelFormatException(
                EditError.INVALID_VALUE, EditPath.ROOT.entry(field), detail);
    }
}
