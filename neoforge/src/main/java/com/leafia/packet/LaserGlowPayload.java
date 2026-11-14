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

import com.hbm.packet.PayloadHandlerContext;
import com.hbm.packet.PayloadHandlerThread;
import com.hbm.packet.threading.ThreadedPayload;
import com.hbm.platform.Network;
import com.leafia.client.render.LaserClient;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public final class LaserGlowPayload extends ThreadedPayload {
    public static final Type<LaserGlowPayload> TYPE =
            new Type<>(Identifier.parse("leafia:laser_glow"));
    public static final StreamCodec<ByteBuf, LaserGlowPayload> STREAM_CODEC =
            streamCodec(
                    input ->
                            new LaserGlowPayload(
                                    Identifier.parse(ByteBufCodecs.STRING_UTF8.decode(input)),
                                    new Vec3(
                                            input.readDouble(),
                                            input.readDouble(),
                                            input.readDouble()),
                                    new Vec3(
                                            input.readDouble(),
                                            input.readDouble(),
                                            input.readDouble())));
    public final Identifier dimension;
    public final Vec3 origin, direction;

    public LaserGlowPayload(Identifier dimension, Vec3 origin, Vec3 direction) {
        this.dimension = dimension;
        this.origin = origin;
        this.direction = direction;
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE, STREAM_CODEC, LaserGlowPayload::handle, PayloadHandlerThread.MAIN));
    }

    private static void handle(LaserGlowPayload payload, PayloadHandlerContext context) {
        LaserClient.receive(payload);
    }

    @Override
    public void toBytes(ByteBuf output) {
        ByteBufCodecs.STRING_UTF8.encode(output, dimension.toString());
        output.writeDouble(origin.x);
        output.writeDouble(origin.y);
        output.writeDouble(origin.z);
        output.writeDouble(direction.x);
        output.writeDouble(direction.y);
        output.writeDouble(direction.z);
    }

    @Override
    public Type<LaserGlowPayload> type() {
        return TYPE;
    }
}
