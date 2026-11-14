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

package com.leafia.items.tool;

import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.dfc.DfcAiming;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;

public final class CursedDiscordTrace {
    private CursedDiscordTrace() {}

    public static @Nullable BlockHitResult creative(Level level, Player player) {
        var from = player.position();
        var direction = player.getViewVector(1F);
        var to = from.add(direction.scale(500));
        var hit =
                DfcAiming.segment(
                        level, from, to, null, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE);
        if (ChunkUtil.chunkIfLoaded(level, hit.getBlockPos()) == null) return null;
        if (hit.getType() != HitResult.Type.MISS) return hit;
        var last = CursedItemAiming.lastAir(from, to);
        return ChunkUtil.chunkIfLoaded(level, last.getBlockPos()) == null ? null : last;
    }
}
