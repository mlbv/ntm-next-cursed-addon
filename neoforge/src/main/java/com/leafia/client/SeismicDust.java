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

package com.leafia.client;

import com.hbm.util.ChunkUtil;
import com.leafia.packet.SeismicCollapsePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;

public final class SeismicDust {
    private SeismicDust() {}

    public static void receive(SeismicCollapsePayload payload) {
        var level = Minecraft.getInstance().level;
        if (level == null
                || !level.dimension().identifier().equals(payload.dimension)
                || payload.y0 <= payload.y1) return;
        var pos = new BlockPos(payload.x, payload.y1, payload.z);
        var state = ChunkUtil.blockStateIfLoaded(level, pos);
        if (state == null) return;
        if (state.isAir()) {
            var original =
                    ChunkUtil.blockStateIfLoaded(
                            level, new BlockPos(payload.x, payload.y0, payload.z));
            if (original != null && !original.isAir()) state = original;
        }
        for (int i = 1; i <= payload.y0 - payload.y1; i++)
            for (int x = 0; x < 3; x++)
                for (int y = 0; y < 3; y++)
                    for (int z = 0; z < 3; z++) {
                        double dx = (x + .5) / 3, dy = (y + .5) / 3, dz = (z + .5) / 3;
                        level.addParticle(
                                new BlockParticleOption(ParticleTypes.BLOCK, state),
                                payload.x + dx,
                                payload.y1 + i + dy,
                                payload.z + dz,
                                (dx - .5) / i,
                                dy - .75,
                                (dz - .5) / i);
                    }
    }
}
