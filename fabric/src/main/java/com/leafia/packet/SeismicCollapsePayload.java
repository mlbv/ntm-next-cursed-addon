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
import com.leafia.client.SeismicDust;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class SeismicCollapsePayload extends ThreadedPayload {
    public static final Type<SeismicCollapsePayload> TYPE =
            new Type<>(Identifier.parse("leafia:seismic_collapse"));
    public static final StreamCodec<ByteBuf, SeismicCollapsePayload> STREAM_CODEC =
            streamCodec(
                    input ->
                            new SeismicCollapsePayload(
                                    Identifier.parse(ByteBufCodecs.STRING_UTF8.decode(input)),
                                    input.readInt(),
                                    input.readInt(),
                                    input.readInt(),
                                    input.readInt()));
    public final Identifier dimension;
    public final int x, y0, y1, z;

    public SeismicCollapsePayload(Identifier dimension, int x, int y0, int y1, int z) {
        this.dimension = dimension;
        this.x = x;
        this.y0 = y0;
        this.y1 = y1;
        this.z = z;
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        SeismicCollapsePayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    private static void handle(SeismicCollapsePayload payload, PayloadHandlerContext context) {
        SeismicDust.receive(payload);
    }

    @Override
    public void toBytes(ByteBuf output) {
        ByteBufCodecs.STRING_UTF8.encode(output, dimension.toString());
        output.writeInt(x);
        output.writeInt(y0);
        output.writeInt(y1);
        output.writeInt(z);
    }

    @Override
    public Type<SeismicCollapsePayload> type() {
        return TYPE;
    }
}
