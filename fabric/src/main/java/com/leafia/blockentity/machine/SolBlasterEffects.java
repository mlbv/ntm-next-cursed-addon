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

import com.hbm.handler.threading.TargetPoint;
import com.hbm.packet.PacketWire;
import com.hbm.packet.PayloadHandlerThread;
import com.hbm.platform.Network;
import com.leafia.packet.SolBlasterEffectPayload;
import com.leafia.sound.CursedSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class SolBlasterEffects {

    private SolBlasterEffects() {}

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        SolBlasterEffectPayload.TYPE,
                        SolBlasterEffectPayload.STREAM_CODEC,
                        SolBlasterEffectPayload::handleClient,
                        PayloadHandlerThread.MAIN));
    }

    public static void open(ServerLevel level, BlockPos core) {
        level.playSound(null, core, CursedSounds.OPEN.get(), SoundSource.BLOCKS, .75F, 1);
    }

    public static void close(ServerLevel level, BlockPos core) {
        level.playSound(null, core, CursedSounds.CLOSE.get(), SoundSource.BLOCKS, .75F, 1);
    }

    public static void closed(ServerLevel level, BlockPos core) {
        PacketWire.sendToAllAround(
                new SolBlasterEffectPayload(SolBlasterEffectPayload.CLOSED, core),
                new TargetPoint(level, core.getX() + .5, core.getY() + .5, core.getZ() + .5, 10));
    }

    public static void blast(ServerLevel level, BlockPos core) {
        level.playSound(
                null, core.above(3), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 4, 1);
        level.playSound(
                null, core.above(3), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.BLOCKS, 20, 1);
        PacketWire.sendToAllAround(
                new SolBlasterEffectPayload(SolBlasterEffectPayload.BLAST, core),
                new TargetPoint(level, core.getX() + .5, core.getY() + 3, core.getZ() + .5, 512));
    }
}
