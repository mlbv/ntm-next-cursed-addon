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

package com.leafia.blockentity.machine;

import com.leafia.items.machine.LeafiaFuelItem;
import net.minecraft.world.Container;

public final class ZirnoxFuelLayout {
    public static final int FUEL_SLOTS = 24;

    private ZirnoxFuelLayout() {}

    private static void check(int slot) {
        if (slot < 0 || slot >= FUEL_SLOTS) throw new IndexOutOfBoundsException(slot);
    }

    public static int slotX(int slot) {
        check(slot);
        int column = slot % 7;
        return 67 + (column * 2 - (column >= 3 ? 7 : 0)) * 16;
    }

    public static int slotY(int slot) {
        check(slot);
        return 20 + (slot / 7 * 2 + (slot % 7 >= 3 ? 1 : 0)) * 16;
    }

    public static double incoming(Container inventory, int slot, LeafiaFuelItem receiver) {
        check(slot);
        double detected = 0;
        for (int offset = 1; slot - offset * 7 >= 0; offset++)
            detected +=
                    receiver.flux(inventory.getItem(slot - offset * 7), true)
                            / Math.pow(2, offset - 1);
        for (int offset = 1; slot + offset * 7 < FUEL_SLOTS; offset++)
            detected +=
                    receiver.flux(inventory.getItem(slot + offset * 7), true)
                            / Math.pow(2, offset - 1);
        int column = slot % 7, base = slot / 7 * 7;
        int first = base + (column <= 2 ? 0 : 3),
                last = Math.min(FUEL_SLOTS - 1, base + (column <= 2 ? 2 : 6));
        for (int offset = 1; slot - offset >= first; offset++)
            detected +=
                    receiver.flux(inventory.getItem(slot - offset), true) / Math.pow(2, offset - 1);
        for (int offset = 1; slot + offset <= last; offset++)
            detected +=
                    receiver.flux(inventory.getItem(slot + offset), true) / Math.pow(2, offset - 1);
        if (column != 3) {
            if (slot - 4 >= 0) detected += receiver.flux(inventory.getItem(slot - 4), true) / 2;
            if (slot + 3 < FUEL_SLOTS)
                detected += receiver.flux(inventory.getItem(slot + 3), true) / 2;
        }
        if (column != 6) {
            if (slot - 3 >= 0) detected += receiver.flux(inventory.getItem(slot - 3), true) / 2;
            if (slot + 4 < FUEL_SLOTS)
                detected += receiver.flux(inventory.getItem(slot + 4), true) / 2;
        }
        return detected;
    }
}
