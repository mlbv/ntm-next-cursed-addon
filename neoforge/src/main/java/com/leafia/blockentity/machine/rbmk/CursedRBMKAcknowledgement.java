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

import com.hbm.blockentity.machine.rbmk.RBMKBaseBlockEntity;
import com.hbm.blockentity.machine.rbmk.RBMKConsoleBlockEntity;
import com.hbm.blockentity.machine.rbmk.RBMKControlAutoBlockEntity;
import com.hbm.util.ChunkUtil;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public final class CursedRBMKAcknowledgement {
    private CursedRBMKAcknowledgement() {}

    public static void family(ServerLevel level, BlockPos origin) {
        family(level, origin, 50_000);
    }

    public static void acknowledge(RBMKControlAutoBlockEntity column, boolean all) {
        ((com.leafia.blockentity.machine.rbmk.CursedRBMKAutoControl) (column))
                .cursed$scrammed(false);
        if (all) family((ServerLevel) column.getLevel(), column.getBlockPos());
    }

    public static void latch(RBMKConsoleBlockEntity console) {
        for (int x = -7; x <= 7; x++)
            for (int z = -7; z <= 7; z++) {
                var at =
                        new BlockPos(
                                console.targetX() + x, console.targetY(), console.targetZ() + z);
                if (ChunkUtil.blockEntityIfLoaded(console.getLevel(), at)
                        instanceof CursedRBMKAutoControl automatic) automatic.cursed$scrammed(true);
            }
    }

    private static void family(ServerLevel level, BlockPos origin, int visitBudget) {
        var columns = new ReferenceOpenHashSet<RBMKBaseBlockEntity>();
        var pending = new LongArrayFIFOQueue();
        pending.enqueue(origin.asLong());
        int remaining = visitBudget;
        while (!pending.isEmpty()) {
            if (remaining-- == 0) break;
            BlockPos at = BlockPos.of(pending.dequeueLong());
            if (ChunkUtil.blockEntityIfLoaded(level, at) instanceof RBMKBaseBlockEntity column
                    && columns.add(column)) {
                pending.enqueue(at.east().asLong());
                pending.enqueue(at.west().asLong());
                pending.enqueue(at.south().asLong());
                pending.enqueue(at.north().asLong());
            }
        }
        for (var column : columns)
            if (column instanceof CursedRBMKAutoControl automatic) automatic.cursed$scrammed(false);
    }
}
