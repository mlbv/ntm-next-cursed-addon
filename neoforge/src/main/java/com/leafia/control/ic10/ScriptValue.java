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

import com.leafia.control.PanelLimits;
import com.leafia.control.ValueWireCost;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueComposite;
import com.leafia.control.types.DataValueEnum;
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueFormatException;
import com.leafia.control.types.DataValueString;

public sealed interface ScriptValue
        permits ScriptValue.Integral, ScriptValue.Decimal, ScriptValue.Text, ScriptValue.Panel {
    record Integral(long value) implements ScriptValue {}

    record Decimal(double value) implements ScriptValue {
        public Decimal {
            if (!Double.isFinite(value))
                throw new DataValueFormatException("IC10 numbers must be finite");
        }
    }

    final class Text implements ScriptValue {
        private final String value;
        private volatile long heapBytes = -1;
        private long payloadBytes;

        public Text(String value) {
            if (value.length() > PanelLimits.MAX_TEXT_LENGTH)
                throw new DataValueFormatException("IC10 text exceeds its limit");
            this.value = value;
        }

        public String value() {
            return value;
        }

        public long wireHeapBytes() {
            if (heapBytes < 0) initializeCost();
            return heapBytes;
        }

        public long wirePayloadBytes() {
            if (heapBytes < 0) initializeCost();
            return payloadBytes;
        }

        private synchronized void initializeCost() {
            if (heapBytes >= 0) return;
            var cost = ValueWireCost.textCost(value);
            payloadBytes = cost.wireBytes();
            heapBytes = cost.heapBytes();
        }

        @Override
        public boolean equals(Object other) {
            return this == other || other instanceof Text text && value.equals(text.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }

        @Override
        public String toString() {
            return value;
        }
    }

    record Panel(DataValue value) implements ScriptValue {
        public Panel {
            switch (value) {
                case DataValueBoolean _,
                        DataValueEnum<?> _,
                        DataValueComposite _ -> {}
                case DataValueFloat _,
                        DataValueString _ ->
                        throw new IllegalArgumentException(
                                "Scalar panel values use IC10 numeric or text storage");
            }
        }
    }

    static ScriptValue integral(long value) {
        return new Integral(value);
    }

    static ScriptValue decimal(double value) {
        return new Decimal(value);
    }

    static ScriptValue text(String value) {
        return new Text(value);
    }

    static ScriptValue fromPanel(DataValue value) {
        return switch (value) {
            case DataValueFloat number -> decimal(number.value());
            case DataValueString text -> text(text.value());
            case DataValueBoolean _,
                    DataValueEnum<?> _,
                    DataValueComposite _ ->
                    new Panel(value);
        };
    }

    default DataValue toPanel() {
        return switch (this) {
            case Integral number -> new DataValueFloat((float) number.value());
            case Decimal number -> new DataValueFloat((float) number.value());
            case Text text -> new DataValueString(text.value());
            case Panel panel -> panel.value();
        };
    }
}
