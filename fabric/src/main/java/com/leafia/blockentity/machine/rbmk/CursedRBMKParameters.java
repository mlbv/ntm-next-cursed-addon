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

package com.leafia.blockentity.machine.rbmk;

import com.hbm.blockentity.machine.ControlCurve;
import com.hbm.blockentity.machine.rbmk.RBMKControlAutoBlockEntity;
import net.minecraft.nbt.CompoundTag;

public final class CursedRBMKParameters {
    private CursedRBMKParameters() {}

    private static double number(CompoundTag data, String key, double previous) {
        return data.contains(key) ? data.getDouble(key).orElse(Double.NaN) : previous;
    }

    public static boolean apply(RBMKControlAutoBlockEntity column, CompoundTag data) {
        return apply(
                column,
                data.contains("function")
                        ? data.getInt("function").orElse(-1)
                        : column.function.ordinal(),
                number(data, "levelLower", column.levelLower),
                number(data, "levelUpper", column.levelUpper),
                number(data, "heatLower", column.heatLower),
                number(data, "heatUpper", column.heatUpper));
    }

    public static boolean apply(
            RBMKControlAutoBlockEntity column,
            int function,
            double lower,
            double upper,
            double cold,
            double hot) {
        var functions = ControlCurve.VALUES;
        if (function < 0
                || function >= functions.length
                || !Double.isFinite(lower)
                || !Double.isFinite(upper)
                || !Double.isFinite(cold)
                || !Double.isFinite(hot)
                || lower < 0
                || lower > 100
                || upper < 0
                || upper > 100
                || cold < 0
                || cold > 9999
                || hot < 0
                || hot > 9999) return false;
        long changed = 0;
        if (lower != column.levelLower) changed |= 1L << 8;
        if (upper != column.levelUpper) changed |= 1L << 9;
        if (cold != column.heatLower) changed |= 1L << 10;
        if (hot != column.heatUpper) changed |= 1L << 11;
        if (changed != 0 && hot <= cold) return false;
        if (function != column.function.ordinal()) changed |= 1L << 12;
        if (changed == 0) return true;
        column.hbm$syncSet$RBMKControlAutoBlockEntity$levelLower(lower);
        column.hbm$syncSet$RBMKControlAutoBlockEntity$levelUpper(upper);
        column.hbm$syncSet$RBMKControlAutoBlockEntity$heatLower(cold);
        column.hbm$syncSet$RBMKControlAutoBlockEntity$heatUpper(hot);
        column.hbm$syncSet$RBMKControlAutoBlockEntity$function(functions[function]);
        column.markChanged();
        column.syncUnitsChanged(-1, changed);
        column.networkPackNTTracking();
        return true;
    }
}
