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

package com.leafia.packet;

import com.hbm.handler.threading.TargetPoint;
import com.hbm.packet.PacketWire;
import com.hbm.packet.PayloadHandlerContext;
import com.hbm.packet.PayloadHandlerThread;
import com.hbm.packet.threading.ThreadedPayload;
import com.hbm.platform.Network;
import com.leafia.client.MeteorShakeClient;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;

public final class MeteorShakePayload extends ThreadedPayload {
    public static final Type<MeteorShakePayload> TYPE =
            new Type<>(Identifier.parse("leafia:meteor_shake"));
    public static final StreamCodec<ByteBuf, MeteorShakePayload> STREAM_CODEC =
            streamCodec(MeteorShakePayload::decode);
    public final BlockPos position;
    public final boolean impact;

    public MeteorShakePayload(BlockPos position, boolean impact) {
        this.position = position.immutable();
        this.impact = impact;
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE, STREAM_CODEC, MeteorShakePayload::handle, PayloadHandlerThread.MAIN));
    }

    public static void send(ServerLevel level, BlockPos position, boolean impact) {
        PacketWire.sendToAllTracking(
                new MeteorShakePayload(position, impact),
                new TargetPoint(
                        level,
                        position.getX(),
                        position.getY(),
                        position.getZ(),
                        impact ? 300 : 250));
    }

    private static MeteorShakePayload decode(ByteBuf input) {
        return new MeteorShakePayload(BlockPos.of(input.readLong()), input.readBoolean());
    }

    private static void handle(MeteorShakePayload payload, PayloadHandlerContext context) {
        MeteorShakeClient.receive(payload);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeLong(position.asLong());
        output.writeBoolean(impact);
    }

    @Override
    public Type<MeteorShakePayload> type() {
        return TYPE;
    }
}
