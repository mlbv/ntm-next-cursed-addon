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
import com.leafia.client.render.TurbineHighlights;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class TurbineHighlightPayload extends ThreadedPayload {
    public static final Type<TurbineHighlightPayload> TYPE =
            new Type<>(Identifier.parse("leafia:modular_turbine_error"));
    public static final StreamCodec<ByteBuf, TurbineHighlightPayload> STREAM_CODEC =
            streamCodec(
                    in ->
                            new TurbineHighlightPayload(
                                    BlockPos.of(in.readLong()), BlockPos.of(in.readLong())));
    public final BlockPos first, second;

    public TurbineHighlightPayload(BlockPos first, BlockPos second) {
        this.first = first.immutable();
        this.second = second.immutable();
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        TurbineHighlightPayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    public static void handle(TurbineHighlightPayload payload, PayloadHandlerContext context) {
        TurbineHighlights.show(payload.first, payload.second);
    }

    @Override
    public void toBytes(ByteBuf out) {
        out.writeLong(first.asLong()).writeLong(second.asLong());
    }

    @Override
    public Type<TurbineHighlightPayload> type() {
        return TYPE;
    }
}
