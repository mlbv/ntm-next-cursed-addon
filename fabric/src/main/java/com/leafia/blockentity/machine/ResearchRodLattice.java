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

public final class ResearchRodLattice {
    private ResearchRodLattice() {}

    public static double incoming(Container inventory, int slot, LeafiaFuelItem receiver) {
        double incoming = 0;
        for (int offset = 1; slot - offset * 5 >= 0; offset++)
            incoming +=
                    receiver.flux(inventory.getItem(slot - offset * 5)) / Math.pow(2, offset - 1);
        for (int offset = 1; slot + offset * 5 < 12; offset++)
            incoming +=
                    receiver.flux(inventory.getItem(slot + offset * 5)) / Math.pow(2, offset - 1);
        switch (Math.floorMod(slot, 5)) {
            case 0 -> {
                incoming += receiver.flux(inventory.getItem(slot + 1));
                if (slot < 10) {
                    incoming += receiver.flux(inventory.getItem(slot + 2)) / 2;
                    incoming += receiver.flux(inventory.getItem(slot + 3)) / 2;
                }
                if (slot > 4) {
                    incoming += receiver.flux(inventory.getItem(slot - 2)) / 2;
                    incoming += receiver.flux(inventory.getItem(slot - 3)) / 2;
                }
            }
            case 1 -> {
                incoming += receiver.flux(inventory.getItem(slot - 1));
                if (slot < 10) {
                    incoming += receiver.flux(inventory.getItem(slot + 2)) / 2;
                    incoming += receiver.flux(inventory.getItem(slot + 3)) / 2;
                }
                if (slot > 4) {
                    incoming += receiver.flux(inventory.getItem(slot - 2)) / 2;
                    incoming += receiver.flux(inventory.getItem(slot - 3)) / 2;
                }
            }
            case 2 -> {
                incoming +=
                        receiver.flux(inventory.getItem(slot + 1))
                                + receiver.flux(inventory.getItem(slot + 2)) / 2;
                incoming += receiver.flux(inventory.getItem(slot - 2)) / 2;
                incoming += receiver.flux(inventory.getItem(slot + 3)) / 2;
            }
            case 3 -> {
                incoming +=
                        receiver.flux(inventory.getItem(slot - 1))
                                + receiver.flux(inventory.getItem(slot + 1));
                incoming += receiver.flux(inventory.getItem(slot - 2)) / 2;
                incoming += receiver.flux(inventory.getItem(slot + 2)) / 2;
                incoming += receiver.flux(inventory.getItem(slot - 3)) / 2;
                incoming += receiver.flux(inventory.getItem(slot + 3)) / 2;
            }
            case 4 -> {
                incoming +=
                        receiver.flux(inventory.getItem(slot - 1))
                                + receiver.flux(inventory.getItem(slot - 2)) / 2;
                incoming += receiver.flux(inventory.getItem(slot - 3)) / 2;
                incoming += receiver.flux(inventory.getItem(slot + 2)) / 2;
            }
        }
        return incoming;
    }
}
