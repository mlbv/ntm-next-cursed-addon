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
import com.leafia.client.CursedCraterAuraClient;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class CraterAuraPayload extends ThreadedPayload {
    public static final Type<CraterAuraPayload> TYPE =
            new Type<>(Identifier.parse("leafia:crater_aura"));
    public static final StreamCodec<ByteBuf, CraterAuraPayload> STREAM_CODEC =
            streamCodec(
                    input ->
                            new CraterAuraPayload(
                                    Identifier.parse(ByteBufCodecs.STRING_UTF8.decode(input)),
                                    input.readBoolean()));
    public final Identifier dimension;
    public final boolean allowed;

    public CraterAuraPayload(Identifier dimension, boolean allowed) {
        this.dimension = dimension;
        this.allowed = allowed;
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE, STREAM_CODEC, CraterAuraPayload::handle, PayloadHandlerThread.MAIN));
    }

    private static void handle(CraterAuraPayload payload, PayloadHandlerContext context) {
        CursedCraterAuraClient.receive(payload);
    }

    @Override
    public void toBytes(ByteBuf output) {
        ByteBufCodecs.STRING_UTF8.encode(output, dimension.toString());
        output.writeBoolean(allowed);
    }

    @Override
    public Type<CraterAuraPayload> type() {
        return TYPE;
    }
}
