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
import com.leafia.client.PinkDoorEffects;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;

public final class PinkDoorEffectsPayload extends ThreadedPayload {
    public static final Type<PinkDoorEffectsPayload> TYPE =
            new Type<>(Identifier.parse("leafia:pink_door_effects"));
    public static final StreamCodec<ByteBuf, PinkDoorEffectsPayload> STREAM_CODEC =
            streamCodec(PinkDoorEffectsPayload::decode);
    public final BlockPos position;
    public final boolean mush;

    public PinkDoorEffectsPayload(BlockPos position, boolean mush) {
        this.position = position.immutable();
        this.mush = mush;
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        PinkDoorEffectsPayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    public static void send(ServerLevel level, BlockPos position, boolean mush) {
        PacketWire.sendToAllTracking(
                new PinkDoorEffectsPayload(position, mush),
                new TargetPoint(
                        level,
                        position.getX() + .5,
                        position.getY() + (mush ? -1 : .5),
                        position.getZ() + .5,
                        mush ? 340 : 350));
    }

    private static PinkDoorEffectsPayload decode(ByteBuf input) {
        return new PinkDoorEffectsPayload(BlockPos.of(input.readLong()), input.readBoolean());
    }

    private static void handle(PinkDoorEffectsPayload payload, PayloadHandlerContext context) {
        PinkDoorEffects.receive(payload);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeLong(position.asLong());
        output.writeBoolean(mush);
    }

    @Override
    public Type<PinkDoorEffectsPayload> type() {
        return TYPE;
    }
}
