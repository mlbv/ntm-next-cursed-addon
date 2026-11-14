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

public record ElevatorButton(Kind kind, int floor, String label, int x, int y) {
    public enum Kind {
        FLOOR,
        FIRE,
        OPEN,
        CLOSE,
        BELL
    }

    public ElevatorButton {
        if (x < Byte.MIN_VALUE || x > Byte.MAX_VALUE || y < Byte.MIN_VALUE || y > Byte.MAX_VALUE)
            throw new IllegalArgumentException(
                    "Elevator button position exceeds its authored signed-byte panel coordinates");
    }

    public static ElevatorButton added(Kind kind) {
        return new ElevatorButton(kind, 1, kind == Kind.FLOOR ? "1" : "", 0, 3);
    }

    public ElevatorButton moved(int x, int y) {
        return new ElevatorButton(kind, floor, label, x, y);
    }

    public ElevatorButton withFloor(int floor) {
        if (kind != Kind.FLOOR)
            throw new IllegalStateException("Only a floor button carries a floor");
        return new ElevatorButton(kind, floor, label, x, y);
    }

    public ElevatorButton withLabel(String label) {
        if (kind != Kind.FLOOR)
            throw new IllegalStateException("Only a floor button carries a label");
        return new ElevatorButton(kind, floor, label, x, y);
    }
}
