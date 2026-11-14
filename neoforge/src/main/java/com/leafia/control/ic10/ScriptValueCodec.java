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

package com.leafia.control.ic10;

import com.leafia.control.PanelFormatException;
import com.leafia.control.ValueWireCost;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFormatException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

public final class ScriptValueCodec {
    private static final ValueWireCost INTEGRAL_COST = ValueWireCost.measure(LongTag.valueOf(0));
    private static final ValueWireCost DECIMAL_COST = ValueWireCost.measure(DoubleTag.valueOf(0));

    private ScriptValueCodec() {}

    public static Tag encode(ScriptValue value) {
        return switch (value) {
            case ScriptValue.Integral integer -> LongTag.valueOf(integer.value());
            case ScriptValue.Decimal decimal -> DoubleTag.valueOf(decimal.value());
            case ScriptValue.Text text -> StringTag.valueOf(text.value());
            case ScriptValue.Panel panel -> panel.value().writeToNBT();
        };
    }

    public static ScriptValue decode(Tag tag) {
        try {
            return switch (tag) {
                case LongTag integer -> ScriptValue.integral(integer.value());
                case DoubleTag decimal -> ScriptValue.decimal(decimal.value());
                case StringTag text -> ScriptValue.text(text.value());
                case CompoundTag panel -> {
                    var value = DataValue.newFromNBT(panel);
                    if (value.getType() == DataValue.DataType.NUMBER
                            || value.getType() == DataValue.DataType.STRING)
                        throw new PanelFormatException(
                                "IC10 scalar values require their canonical numeric or text tag");
                    yield new ScriptValue.Panel(value);
                }
                default ->
                        throw new PanelFormatException(
                                "Invalid IC10 state value tag kind: " + tag.getId());
            };
        } catch (DataValueFormatException invalid) {
            throw new PanelFormatException("Invalid saved IC10 value", invalid);
        }
    }

    public static ValueWireCost cost(ScriptValue value) {
        return switch (value) {
            case ScriptValue.Integral _ -> INTEGRAL_COST;
            case ScriptValue.Decimal _ -> DECIMAL_COST;
            case ScriptValue.Text text ->
                    new ValueWireCost(text.wireHeapBytes(), text.wirePayloadBytes());
            case ScriptValue.Panel panel ->
                    new ValueWireCost(
                            panel.value().wireHeapBytes(), panel.value().wirePayloadBytes());
        };
    }

    public static ValueWireCost entryCost(String name, ScriptValue value) {
        return cost(value).namedEntry(name);
    }
}
