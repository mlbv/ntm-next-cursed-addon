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
import com.leafia.client.OilyCoalMiningClient;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public final class MiningParticlesPayload extends ThreadedPayload {
    public static final Type<MiningParticlesPayload> TYPE =
            new Type<>(Identifier.parse("leafia:mining_particles"));
    public static final StreamCodec<ByteBuf, MiningParticlesPayload> STREAM_CODEC =
            streamCodec(MiningParticlesPayload::decode);
    public final Identifier dimension;
    public final Vec3 origin, normal;
    public final int sparks;
    public final List<Vec3> smoke;
    public final boolean lava;

    public MiningParticlesPayload(
            Identifier dimension,
            Vec3 origin,
            Vec3 normal,
            int sparks,
            List<Vec3> smoke,
            boolean lava) {
        if (sparks < 1 || sparks > 3 || smoke.size() > 4)
            throw new IllegalArgumentException("Invalid mining particle counts");
        this.dimension = dimension;
        this.origin = origin;
        this.normal = normal;
        this.sparks = sparks;
        this.smoke = List.copyOf(smoke);
        this.lava = lava;
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        MiningParticlesPayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    private static Vec3 vec(ByteBuf input) {
        return new Vec3(input.readDouble(), input.readDouble(), input.readDouble());
    }

    private static void vec(ByteBuf output, Vec3 value) {
        output.writeDouble(value.x);
        output.writeDouble(value.y);
        output.writeDouble(value.z);
    }

    private static MiningParticlesPayload decode(ByteBuf input) {
        var dimension = Identifier.parse(ByteBufCodecs.STRING_UTF8.decode(input));
        var origin = vec(input);
        var normal = vec(input);
        int sparks = input.readUnsignedByte(), count = input.readUnsignedByte();
        if (count > 4)
            throw new IllegalArgumentException("Mining smoke count exceeds source maximum");
        var smoke = new ArrayList<Vec3>(count);
        for (int i = 0; i < count; i++) smoke.add(vec(input));
        return new MiningParticlesPayload(
                dimension, origin, normal, sparks, smoke, input.readBoolean());
    }

    @Override
    public void toBytes(ByteBuf output) {
        ByteBufCodecs.STRING_UTF8.encode(output, dimension.toString());
        vec(output, origin);
        vec(output, normal);
        output.writeByte(sparks);
        output.writeByte(smoke.size());
        for (var point : smoke) vec(output, point);
        output.writeBoolean(lava);
    }

    private static void handle(MiningParticlesPayload payload, PayloadHandlerContext context) {
        OilyCoalMiningClient.receive(payload);
    }

    @Override
    public Type<MiningParticlesPayload> type() {
        return TYPE;
    }
}
