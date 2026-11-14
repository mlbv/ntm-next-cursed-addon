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

import com.hbm.blockentity.machine.rbmk.RbmkParams;
import com.hbm.handler.threading.TargetPoint;
import com.hbm.packet.PacketWire;
import com.hbm.packet.PayloadHandlerThread;
import com.hbm.platform.Network;
import com.leafia.packet.RBMKJetPayload;
import com.leafia.packet.RBMKJumpPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public final class CursedRBMKEffects {
    private CursedRBMKEffects() {}

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        RBMKJetPayload.TYPE,
                        RBMKJetPayload.STREAM_CODEC,
                        RBMKJetPayload::handle,
                        PayloadHandlerThread.MAIN));
        Network.clientbound.add(
                new Network.Registration<>(
                        RBMKJumpPayload.TYPE,
                        RBMKJumpPayload.STREAM_CODEC,
                        RBMKJumpPayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    public static void jump(ServerLevel level, BlockPos core, int jetLifetime) {
        double x = core.getX() + .5,
                y = core.getY() + RbmkParams.heightAboveCore() - 1,
                z = core.getZ() + .5;
        var dimension = level.dimension().identifier();
        PacketWire.sendToAllAround(
                new RBMKJetPayload(dimension, x, y, z, jetLifetime),
                new TargetPoint(level, x, y, z, 1000));
        PacketWire.sendToAllAround(
                new RBMKJumpPayload(dimension, core),
                new TargetPoint(level, x, core.getY(), z, 128));
    }
}
