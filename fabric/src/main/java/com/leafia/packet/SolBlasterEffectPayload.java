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
import com.leafia.client.SolBlasterClientEffects;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class SolBlasterEffectPayload extends ThreadedPayload {
    public static final int CLOSED = 0, BLAST = 1;
    public static final Type<SolBlasterEffectPayload> TYPE =
            new Type<>(Identifier.parse("leafia:sol_blaster_effect"));
    public static final StreamCodec<ByteBuf, SolBlasterEffectPayload> STREAM_CODEC =
            streamCodec(
                    input ->
                            new SolBlasterEffectPayload(
                                    input.readUnsignedByte(), BlockPos.of(input.readLong())));
    public final int kind;
    public final BlockPos position;

    public SolBlasterEffectPayload(int kind, BlockPos position) {
        if (kind < CLOSED || kind > BLAST)
            throw new IllegalArgumentException("Invalid Sol Blaster effect " + kind);
        this.kind = kind;
        this.position = position.immutable();
    }

    public static void handleClient(
            SolBlasterEffectPayload payload, PayloadHandlerContext context) {
        SolBlasterClientEffects.accept(payload);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeByte(kind).writeLong(position.asLong());
    }

    @Override
    public Type<SolBlasterEffectPayload> type() {
        return TYPE;
    }
}
