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

package com.leafia.inventory.fluid;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

public final class TaggedFluidTanks {
    private TaggedFluidTanks() {}

    public static ListTag save(TaggedFluidTank[] tanks) {
        ListTag saved = new ListTag();
        for (int i = 0; i < tanks.length; i++) {
            if (tanks[i] == null) continue;
            CompoundTag tank = tanks[i].save();
            tank.putInt("tank", i);
            saved.add(tank);
        }
        return saved;
    }

    public static void load(ListTag saved, TaggedFluidTank[] tanks) {
        boolean[] restored = new boolean[tanks.length];
        for (Tag tag : saved) {
            if (!(tag instanceof CompoundTag tank))
                throw new IllegalArgumentException(
                        "Tagged-fluid tank array entry must be a compound");
            int index = tank.getInt("tank").orElseThrow();
            if (index < 0 || index >= tanks.length || tanks[index] == null || restored[index])
                throw new IllegalArgumentException(
                        "Invalid or duplicate tagged-fluid tank index " + index);
            tanks[index].load(tank);
            restored[index] = true;
        }
    }
}
