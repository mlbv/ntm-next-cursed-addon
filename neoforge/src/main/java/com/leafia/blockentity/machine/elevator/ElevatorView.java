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

import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import org.jspecify.annotations.Nullable;

public record ElevatorView(
        float innerDoor,
        float outerDoor,
        int arrow,
        String displayFloor,
        int music,
        boolean hasPower,
        @Nullable BlockPos pulleyPosition,
        int exteriorMask,
        @Nullable ElevatorStyle floor,
        @Nullable ElevatorStyle ceiling,
        @Nullable ElevatorStyle front,
        @Nullable ElevatorStyle left,
        @Nullable ElevatorStyle back,
        @Nullable ElevatorStyle right,
        List<ElevatorButton> buttons,
        Set<Integer> requested,
        Map<Long, Integer> presses) {
    public static final ElevatorView EMPTY =
            new ElevatorView(
                    0, 0, 1, "1", -1, false, null, 0, null, null, null, null, null, null, List.of(),
                    Set.of(), Map.of());

    public ElevatorView {
        buttons = List.copyOf(buttons);
        requested = Set.copyOf(requested);
        presses = Map.copyOf(presses);
    }

    public @Nullable ElevatorStyle style(int index) {
        return switch (index) {
            case 0 -> floor;
            case 1 -> ceiling;
            case 2 -> front;
            case 3 -> left;
            case 4 -> back;
            case 5 -> right;
            default -> throw new IllegalArgumentException("Invalid elevator style slot " + index);
        };
    }

    public boolean hasExteriorDoor(int side) {
        if (side < 0 || side >= 4)
            throw new IllegalArgumentException("Invalid elevator wall " + side);
        return (exteriorMask & (1 << side)) != 0;
    }

    private static long key(ElevatorButton button) {
        return (long) button.kind().ordinal() << 32
                | (button.kind() == ElevatorButton.Kind.FLOOR
                        ? Integer.toUnsignedLong(button.floor())
                        : 0);
    }

    public boolean buttonEnabled(ElevatorButton button) {
        return button.kind() == ElevatorButton.Kind.FLOOR && requested.contains(button.floor());
    }

    public int pressedTicks(ElevatorButton button) {
        return presses.getOrDefault(key(button), -1);
    }
}
