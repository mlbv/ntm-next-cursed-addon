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

package com.leafia.blockentity.machine.turbine;

import com.hbm.packet.PacketWire;
import com.leafia.packet.TurbineHighlightPayload;
import com.leafia.particle.TurbineSteamOptions;
import com.leafia.sound.CursedSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;

public final class TurbineEffects {
    private TurbineEffects() {}

    public static void register() {
        TurbineSteamOptions.register();
        TurbineHighlightPayload.register();
    }

    public static void highlight(ServerPlayer player, BlockPos first, BlockPos second) {
        PacketWire.sendTo(new TurbineHighlightPayload(first, second), player);
    }

    public static void stress(
            ServerLevel level, BlockPos position, Direction direction, int length, double rps) {
        float volume = (float) (Math.pow(Math.max(rps - 65, 0) / 35, 3) * .4D);
        if (volume > 0)
            for (int i = 0; i < length; i += 5)
                level.playSound(
                        null,
                        position.relative(direction, i + 1),
                        CursedSounds.PIPE_STRESS.get(),
                        SoundSource.BLOCKS,
                        volume,
                        .65F);
    }
}
