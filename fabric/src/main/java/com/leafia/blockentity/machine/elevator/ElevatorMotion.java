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

import java.util.OptionalDouble;
import java.util.OptionalInt;

public final class ElevatorMotion {
    public static final double GRAVITY = 9.8 / 400;
    public static final double CRASH_SPEED = 15 / 20D;

    private ElevatorMotion() {}

    public static double ratio(
            double position,
            OptionalDouble targetHeight,
            OptionalInt nextFloor,
            int currentFloor,
            int ticksSinceStart,
            double accelerationSeconds,
            int brakeDistance) {
        if (nextFloor.isEmpty()) return 0;
        double limit =
                targetHeight.isPresent()
                        ? Math.min(
                                1, Math.abs(targetHeight.getAsDouble() - position) / brakeDistance)
                        : 1;
        double result = Math.min(limit, ticksSinceStart / (accelerationSeconds * 20));
        if (targetHeight.isPresent()
                ? targetHeight.getAsDouble() < position
                : nextFloor.getAsInt() < currentFloor) result = -result;
        if (limit < .05) {
            double offset = targetHeight.orElseThrow() - position;
            result = .05 * Math.signum(offset);
            if (Math.abs(offset) < .1) result = .02 * Math.signum(offset);
            if (Math.abs(offset) < .01) result = 0;
        }
        return result;
    }

    public static double bufferedVelocity(double velocity, double position, double bufferTop) {
        return velocity < 0
                ? velocity * Math.pow(Math.clamp((position - bufferTop) / 3, 0, 1), .5)
                : velocity;
    }

    public static double counterweightHeight(
            double pulleyY,
            double initialCabinDistance,
            double initialWeightDistance,
            double cabinY) {
        return pulleyY - initialWeightDistance + (pulleyY - cabinY - initialCabinDistance);
    }

    public static float openingS6(float level) {
        double reversed = 1 - (double) level;
        return (float) (1 - (reversed <= 0 ? 0 : Math.pow(2, (reversed - 1) * 10)));
    }

    public static float symmetricDoor(float level) {
        return (float) (-(Math.cos(Math.PI * level) - 1) / 2);
    }

    public static float s6Level(float opening) {
        return opening >= 1
                ? 1
                : Math.clamp((float) (-Math.log1p(-opening) / (10 * Math.log(2))), 0, 1);
    }

    public static float symmetricLevel(float opening) {
        return (float) (Math.acos(1 - 2 * (double) Math.clamp(opening, 0, 1)) / Math.PI);
    }
}
