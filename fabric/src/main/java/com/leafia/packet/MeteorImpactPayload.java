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
import com.leafia.client.MeteorImpactClient;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;

public final class MeteorImpactPayload extends ThreadedPayload {
    public static final Type<MeteorImpactPayload> TYPE =
            new Type<>(Identifier.parse("leafia:meteor_impact"));
    public static final StreamCodec<ByteBuf, MeteorImpactPayload> STREAM_CODEC =
            streamCodec(MeteorImpactPayload::decode);
    public final Identifier dimension;
    public final double x, y, z;
    public final boolean ring;

    public MeteorImpactPayload(Identifier dimension, double x, double y, double z, boolean ring) {
        this.dimension = dimension;
        this.x = x;
        this.y = y;
        this.z = z;
        this.ring = ring;
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        MeteorImpactPayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    public static void send(ServerLevel level, double x, double y, double z) {
        var dimension = level.dimension().identifier();
        PacketWire.sendToAllTracking(
                new MeteorImpactPayload(dimension, x, y, z, true),
                new TargetPoint(level, x, y, z, 500));
        PacketWire.sendToAllAround(
                new MeteorImpactPayload(dimension, x, y, z, false),
                new TargetPoint(level, x, y, z, 300));
    }

    private static MeteorImpactPayload decode(ByteBuf input) {
        return new MeteorImpactPayload(
                Identifier.parse(ByteBufCodecs.STRING_UTF8.decode(input)),
                input.readDouble(),
                input.readDouble(),
                input.readDouble(),
                input.readBoolean());
    }

    @Override
    public void toBytes(ByteBuf output) {
        ByteBufCodecs.STRING_UTF8.encode(output, dimension.toString());
        output.writeDouble(x);
        output.writeDouble(y);
        output.writeDouble(z);
        output.writeBoolean(ring);
    }

    private static void handle(MeteorImpactPayload payload, PayloadHandlerContext context) {
        MeteorImpactClient.receive(payload);
    }

    @Override
    public Type<MeteorImpactPayload> type() {
        return TYPE;
    }
}
