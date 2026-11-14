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

package com.leafia.blockentity.machine.elevator;

import java.util.OptionalInt;
import java.util.Set;

public final class ElevatorRouting {
    private ElevatorRouting() {}

    public static OptionalInt next(
            Set<Integer> requested,
            double y,
            boolean down,
            boolean braking,
            ElevatorController.World world) {
        OptionalInt result = OptionalInt.empty();
        double distance = Double.POSITIVE_INFINITY;
        for (int candidate : requested) {
            var target = world.destinationHeight(candidate);
            if (target.isEmpty()) continue;
            double offset = target.getAsDouble() - y;
            if (offset == 0 && !braking || (down ? offset > 0 : offset < 0)) continue;
            if (Math.abs(offset) < distance) {
                result = OptionalInt.of(candidate);
                distance = Math.abs(offset);
            }
        }
        return result;
    }

    public static boolean reverseRequested(
            Set<Integer> requested,
            double y,
            boolean down,
            boolean braking,
            ElevatorController.World world) {
        for (int candidate : requested) {
            var target = world.destinationHeight(candidate);
            if (target.isEmpty()) continue;
            double offset = target.getAsDouble() - y;
            if (offset == 0 && !braking) continue;
            if (down ? offset > 0 : offset < 0) return true;
        }
        return false;
    }

    public static boolean end(
            Iterable<ElevatorButton> buttons,
            double y,
            boolean down,
            ElevatorController.World world) {
        for (var button : buttons)
            if (button.kind() == ElevatorButton.Kind.FLOOR) {
                var height = world.destinationHeight(button.floor());
                if (height.isPresent()
                        && (down ? height.getAsDouble() < y : height.getAsDouble() > y))
                    return false;
            }
        return true;
    }
}
