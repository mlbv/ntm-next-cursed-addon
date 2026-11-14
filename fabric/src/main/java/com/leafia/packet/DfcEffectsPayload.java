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
import com.leafia.client.render.DfcClientEffects;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public final class DfcEffectsPayload extends ThreadedPayload {
    public static final Type<DfcEffectsPayload> TYPE =
            new Type<>(Identifier.parse("leafia:dfc_effect"));
    public static final StreamCodec<ByteBuf, DfcEffectsPayload> STREAM_CODEC =
            streamCodec(DfcEffectsPayload::decode);
    public static final int ACTIVATE = 0,
            BLAST = 1,
            SHOCK = 2,
            OVERLOAD = 3,
            MELTDOWN = 4,
            EXTINGUISH = 5,
            FINAL_PHASE = 6,
            PULSER_SHAKE = 7,
            DETONATION = 8,
            FOLKVANGR = 9,
            VACUUM = 10,
            SHOCK_SHAKE = 11,
            NUKE = 12,
            COLLAPSE = 13,
            CRUCIFIX = 14;
    public final int kind, color, amount;
    public final Vec3 position;
    public final double first, second, third;
    public final List<Vec3> points;

    public DfcEffectsPayload(
            int kind,
            Vec3 position,
            int color,
            int amount,
            double first,
            double second,
            double third,
            List<Vec3> points) {
        if (kind < 0 || kind > CRUCIFIX || amount < 0 || points.size() > 32)
            throw new IllegalArgumentException("Invalid DFC effect envelope");
        this.kind = kind;
        this.position = position;
        this.color = color;
        this.amount = amount;
        this.first = first;
        this.second = second;
        this.third = third;
        this.points = List.copyOf(points);
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE, STREAM_CODEC, DfcEffectsPayload::handle, PayloadHandlerThread.MAIN));
    }

    private static DfcEffectsPayload decode(ByteBuf in) {
        int kind = in.readUnsignedByte();
        Vec3 position = vec(in);
        int color = in.readInt(), amount = in.readInt();
        double first = in.readDouble(), second = in.readDouble(), third = in.readDouble();
        int size = in.readUnsignedByte();
        if (size > 32) throw new IllegalArgumentException("DFC shock path exceeds 32 points");
        var points = new ArrayList<Vec3>(size);
        for (int i = 0; i < size; i++) points.add(vec(in));
        return new DfcEffectsPayload(kind, position, color, amount, first, second, third, points);
    }

    private static Vec3 vec(ByteBuf in) {
        return new Vec3(in.readDouble(), in.readDouble(), in.readDouble());
    }

    private static void vec(ByteBuf out, Vec3 value) {
        out.writeDouble(value.x);
        out.writeDouble(value.y);
        out.writeDouble(value.z);
    }

    public static void handle(DfcEffectsPayload payload, PayloadHandlerContext context) {
        DfcClientEffects.accept(payload);
    }

    @Override
    public void toBytes(ByteBuf out) {
        out.writeByte(kind);
        vec(out, position);
        out.writeInt(color);
        out.writeInt(amount);
        out.writeDouble(first);
        out.writeDouble(second);
        out.writeDouble(third);
        out.writeByte(points.size());
        for (Vec3 point : points) vec(out, point);
    }

    @Override
    public Type<DfcEffectsPayload> type() {
        return TYPE;
    }
}
