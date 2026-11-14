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

package com.leafia.particle;

import com.hbm.handler.threading.TargetPoint;
import com.hbm.packet.PacketWire;
import com.hbm.packet.PayloadHandlerThread;
import com.hbm.packet.layout.SweatLayout;
import com.hbm.platform.Network;
import com.leafia.packet.AlkaliFirePayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class CursedParticleEmitters {
    private CursedParticleEmitters() {}

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        AlkaliFirePayload.TYPE,
                        AlkaliFirePayload.STREAM_CODEC,
                        AlkaliFirePayload::handleClient,
                        PayloadHandlerThread.MAIN));
    }

    public static void sweat(ServerLevel level, LivingEntity entity, BlockState state, int count) {
        PacketWire.sendToAllTracking(
                SweatLayout.encode(entity.getId(), Block.BLOCK_STATE_REGISTRY.getId(state), count),
                new TargetPoint(level, entity.getX(), entity.getY(), entity.getZ(), 340));
    }

    public static void alkaliFire(ServerLevel level, double x, double y, double z, int period) {
        PacketWire.sendToAllTracking(
                new AlkaliFirePayload(x, y, z, period), new TargetPoint(level, x, y, z, 340));
    }
}
