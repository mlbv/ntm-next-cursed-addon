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

import com.hbm.sound.EntitySounds;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.TickPhase;
import com.leafia.sound.CursedSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;

public final class CursedGeigerAudio {
    private CursedGeigerAudio() {}

    public static int pick(double rate, RandomSource random) {
        if (!(rate > 1e-5)) return 0;
        int buckets = 0;
        if (rate < 1) buckets |= 1;
        if (rate < 5) buckets |= 2;
        if (rate < 10) buckets |= 4;
        if (rate >= 10 && rate < 40) buckets |= 8;
        if (rate >= 20 && rate < 60) buckets |= 16;
        if (rate >= 40 && rate < 90) buckets |= 32;
        if (rate >= 70 && rate < 130) buckets |= 64;
        if (rate >= 100 && rate <= 350) buckets |= 128;
        if (rate >= 300 && rate <= 800) buckets |= 256;
        if (rate >= 700 && rate <= 1600) buckets |= 512;
        if (rate >= 1300) buckets |= 1024;
        int chosen = random.nextInt(Integer.bitCount(buckets));
        while (chosen-- > 0) buckets &= buckets - 1;
        return Math.max(0, Integer.numberOfTrailingZeros(buckets) - 1);
    }

    public static float pitch(double rate) {
        return rate > 50 ? Math.min(1F + (float) ((rate - 200) / 35000), 1.1F) : 1F;
    }

    public static void tick(ServerLevel level, Player player) {
        if (!TickPhase.every(player, 5)) return;
        double rate = ContaminationUtil.getPlayerRads(player);
        int index =
                rate > 1e-5
                        ? pick(rate, level.getRandom())
                        : (level.getRandom().nextInt(100) == 0 ? 1 : 0);
        if (index > 0)
            EntitySounds.play(
                    player,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    CursedSounds.GEIGER[index - 1].get(),
                    SoundSource.PLAYERS,
                    1,
                    rate > 1e-5 ? pitch(rate) : 1);
    }
}
