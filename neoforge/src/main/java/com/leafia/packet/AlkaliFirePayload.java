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
import com.hbm.packet.threading.ThreadedPayload;
import com.leafia.client.CursedParticlePayloadHandlers;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class AlkaliFirePayload extends ThreadedPayload {
    public static final Type<AlkaliFirePayload> TYPE =
            new Type<>(Identifier.parse("leafia:alkali_fire"));
    public static final StreamCodec<ByteBuf, AlkaliFirePayload> STREAM_CODEC =
            streamCodec(AlkaliFirePayload::decode);
    public final double x, y, z;
    public final int period;

    public AlkaliFirePayload(double x, double y, double z, int period) {
        if (!Double.isFinite(x)
                || !Double.isFinite(y)
                || !Double.isFinite(z)
                || period < 1
                || period > 6)
            throw new IllegalArgumentException("Invalid alkali fire location or period");
        this.x = x;
        this.y = y;
        this.z = z;
        this.period = period;
    }

    private static AlkaliFirePayload decode(ByteBuf input) {
        return new AlkaliFirePayload(
                input.readDouble(),
                input.readDouble(),
                input.readDouble(),
                input.readUnsignedByte());
    }

    public static void handleClient(AlkaliFirePayload payload, PayloadHandlerContext context) {
        CursedParticlePayloadHandlers.alkaliFire(payload);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeDouble(x);
        output.writeDouble(y);
        output.writeDouble(z);
        output.writeByte(period);
    }

    @Override
    public Type<AlkaliFirePayload> type() {
        return TYPE;
    }
}
