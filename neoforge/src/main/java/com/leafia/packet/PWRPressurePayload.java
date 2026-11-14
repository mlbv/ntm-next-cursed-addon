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
import com.leafia.client.PWRPressureClient;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public final class PWRPressurePayload extends ThreadedPayload {
    public static final int LIMIT = 256;
    public static final Type<PWRPressurePayload> TYPE =
            new Type<>(Identifier.parse("leafia:pwr_pressure_particles"));
    public static final StreamCodec<ByteBuf, PWRPressurePayload> STREAM_CODEC =
            streamCodec(PWRPressurePayload::decode);

    public record Sample(Vec3 position, Vec3 velocity, int mask) {
        public Sample {
            if (mask < 1 || mask > 3)
                throw new IllegalArgumentException("Invalid pressure particle mask " + mask);
        }
    }

    public final Vec3 center;
    public final float strength;
    public final boolean burst;
    public final List<Sample> samples;

    public PWRPressurePayload(Vec3 center, float strength, boolean burst, List<Sample> samples) {
        if (samples.size() > LIMIT || !Float.isFinite(strength) || strength < 0)
            throw new IllegalArgumentException("Invalid pressure particle envelope");
        this.center = center;
        this.strength = strength;
        this.burst = burst;
        this.samples = List.copyOf(samples);
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE, STREAM_CODEC, PWRPressurePayload::handle, PayloadHandlerThread.MAIN));
    }

    private static Vec3 vec(ByteBuf input) {
        return new Vec3(input.readDouble(), input.readDouble(), input.readDouble());
    }

    private static void vec(ByteBuf output, Vec3 value) {
        output.writeDouble(value.x);
        output.writeDouble(value.y);
        output.writeDouble(value.z);
    }

    private static PWRPressurePayload decode(ByteBuf input) {
        Vec3 center = vec(input);
        float strength = input.readFloat();
        boolean burst = input.readBoolean();
        int count = input.readUnsignedShort();
        if (count > LIMIT)
            throw new IllegalArgumentException("Pressure particle batch exceeds " + LIMIT);
        var samples = new ArrayList<Sample>(count);
        for (int i = 0; i < count; i++) {
            int mask = input.readUnsignedByte();
            samples.add(new Sample(vec(input), vec(input), mask));
        }
        return new PWRPressurePayload(center, strength, burst, samples);
    }

    private static void handle(PWRPressurePayload payload, PayloadHandlerContext context) {
        PWRPressureClient.particles(payload);
    }

    @Override
    public void toBytes(ByteBuf output) {
        vec(output, center);
        output.writeFloat(strength);
        output.writeBoolean(burst);
        output.writeShort(samples.size());
        for (var sample : samples) {
            output.writeByte(sample.mask());
            vec(output, sample.position());
            vec(output, sample.velocity());
        }
    }

    @Override
    public Type<PWRPressurePayload> type() {
        return TYPE;
    }
}
