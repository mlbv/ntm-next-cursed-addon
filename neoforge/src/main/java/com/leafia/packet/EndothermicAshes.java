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
import com.leafia.client.EndothermicAshesClient;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

public final class EndothermicAshes extends ThreadedPayload {
    public static final Type<EndothermicAshes> TYPE =
            new Type<>(Identifier.parse("leafia:endothermic_ashes"));
    public static final StreamCodec<ByteBuf, EndothermicAshes> STREAM_CODEC =
            streamCodec(EndothermicAshes::decode);
    public final int entityId, count;
    public final float scale;

    public EndothermicAshes(int entityId, int count, float scale) {
        if (count < 5 || count > 50 || !Float.isFinite(scale) || scale <= 0)
            throw new IllegalArgumentException("Invalid endothermic ashes");
        this.entityId = entityId;
        this.count = count;
        this.scale = scale;
    }

    private static EndothermicAshes decode(ByteBuf input) {
        return new EndothermicAshes(input.readInt(), input.readUnsignedByte(), input.readFloat());
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE, STREAM_CODEC, EndothermicAshes::handle, PayloadHandlerThread.MAIN));
    }

    public static void pulverize(ServerLevel level, Entity entity, int count, float scale) {
        PacketWire.sendToAllAround(
                new EndothermicAshes(entity.getId(), count, scale),
                new TargetPoint(level, entity.getX(), entity.getY(), entity.getZ(), 100));
    }

    public static void handle(EndothermicAshes payload, PayloadHandlerContext context) {
        EndothermicAshesClient.accept(payload);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(entityId);
        output.writeByte(count);
        output.writeFloat(scale);
    }

    @Override
    public Type<EndothermicAshes> type() {
        return TYPE;
    }
}
