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

import com.leafia.control.types.DataValueComposite;
import com.leafia.control.types.DataValueConversions;
import com.leafia.control.types.DataValueEnum;
import com.leafia.control.types.DataValueFormatException;
import org.jspecify.annotations.Nullable;

public final class ScriptValueConversions {
    private ScriptValueConversions() {}

    public static double numberOperand(ScriptValue value) {
        if (value instanceof ScriptValue.Text text && text.value().isEmpty()) return 0;
        Double number = numericOrNull(value);
        if (number == null) throw new DataValueFormatException("IC10 operand is not numeric");
        return number;
    }

    public static @Nullable Double numericOrNull(ScriptValue value) {
        double number;
        switch (value) {
            case ScriptValue.Integral integral -> number = integral.value();
            case ScriptValue.Decimal decimal -> number = decimal.value();
            case ScriptValue.Text text -> {
                try {
                    number = Double.parseDouble(text.value());
                } catch (NumberFormatException invalid) {
                    return null;
                }
            }
            case ScriptValue.Panel _ -> {
                return null;
            }
        }
        return Double.isFinite(number) ? number : null;
    }

    public static @Nullable Double explicitNumberOrNull(ScriptValue value) {
        if (value instanceof ScriptValue.Panel panel) {
            if (panel.value() instanceof DataValueEnum<?> enumeration)
                return (double) enumeration.value().ordinal();
            try {
                return (double) DataValueConversions.number(panel.value());
            } catch (DataValueFormatException invalid) {
                return null;
            }
        }
        return numericOrNull(value);
    }

    public static String textOperand(ScriptValue value) {
        return switch (value) {
            case ScriptValue.Integral number -> Long.toString(number.value());
            case ScriptValue.Decimal number -> Double.toString(number.value());
            case ScriptValue.Text text -> text.value();
            case ScriptValue.Panel panel -> DataValueConversions.text(panel.value());
        };
    }

    public static String printedValue(ScriptValue value) {
        if (value instanceof ScriptValue.Panel panel && panel.value() instanceof DataValueComposite)
            return "< PACKED >";
        return textOperand(value);
    }

    public static boolean equal(ScriptValue first, ScriptValue second) {
        if (first instanceof ScriptValue.Integral a && second instanceof ScriptValue.Integral b)
            return a.value() == b.value();
        if (first instanceof ScriptValue.Integral integral
                && second instanceof ScriptValue.Decimal decimal)
            return equalIntegralDecimal(integral.value(), decimal.value());
        if (first instanceof ScriptValue.Decimal decimal
                && second instanceof ScriptValue.Integral integral)
            return equalIntegralDecimal(integral.value(), decimal.value());
        boolean firstNumber =
                first instanceof ScriptValue.Integral || first instanceof ScriptValue.Decimal;
        boolean secondNumber =
                second instanceof ScriptValue.Integral || second instanceof ScriptValue.Decimal;
        if (firstNumber && (secondNumber || second instanceof ScriptValue.Text)
                || secondNumber && first instanceof ScriptValue.Text) {
            Double a = numericOrNull(first);
            Double b = numericOrNull(second);
            if (a != null && b != null && a.doubleValue() == b.doubleValue()) return true;
        }
        return first.equals(second);
    }

    private static boolean equalIntegralDecimal(long integral, double decimal) {
        return decimal >= Long.MIN_VALUE
                && decimal < 0x1.0p63
                && decimal == Math.rint(decimal)
                && integral == (long) decimal;
    }
}
