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
import com.leafia.client.CursedDoorShakeClient;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;

public final class CursedDoorShakePayload extends ThreadedPayload {
    public static final Type<CursedDoorShakePayload> TYPE =
            new Type<>(Identifier.parse("leafia:door_shake"));
    public static final StreamCodec<ByteBuf, CursedDoorShakePayload> STREAM_CODEC =
            streamCodec(CursedDoorShakePayload::decode);
    public final BlockPos position;
    public final float intensity, range, speed, duration;

    public CursedDoorShakePayload(
            BlockPos position, float intensity, float range, float speed, float duration) {
        this.position = position.immutable();
        this.intensity = intensity;
        this.range = range;
        this.speed = speed;
        this.duration = duration;
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        CursedDoorShakePayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    public static void send(
            ServerLevel level,
            BlockPos position,
            float intensity,
            float range,
            float speed,
            float duration) {
        PacketWire.sendToAllTracking(
                new CursedDoorShakePayload(position, intensity, range, speed, duration),
                new TargetPoint(
                        level,
                        position.getX() + .5,
                        position.getY() + .5,
                        position.getZ() + .5,
                        10));
    }

    private static CursedDoorShakePayload decode(ByteBuf input) {
        return new CursedDoorShakePayload(
                BlockPos.of(input.readLong()),
                input.readFloat(),
                input.readFloat(),
                input.readFloat(),
                input.readFloat());
    }

    private static void handle(CursedDoorShakePayload payload, PayloadHandlerContext context) {
        CursedDoorShakeClient.receive(payload);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeLong(position.asLong());
        output.writeFloat(intensity);
        output.writeFloat(range);
        output.writeFloat(speed);
        output.writeFloat(duration);
    }

    @Override
    public Type<CursedDoorShakePayload> type() {
        return TYPE;
    }
}
