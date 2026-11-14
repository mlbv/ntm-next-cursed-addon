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
import com.leafia.client.RBMKJumpEffects;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class RBMKJumpPayload extends ThreadedPayload {
    public static final Type<RBMKJumpPayload> TYPE =
            new Type<>(Identifier.parse("leafia:rbmk_jump_body"));
    public static final StreamCodec<ByteBuf, RBMKJumpPayload> STREAM_CODEC =
            streamCodec(
                    input ->
                            new RBMKJumpPayload(
                                    Identifier.STREAM_CODEC.decode(input),
                                    BlockPos.STREAM_CODEC.decode(input)));
    public final Identifier dimension;
    public final BlockPos core;

    public RBMKJumpPayload(Identifier dimension, BlockPos core) {
        this.dimension = dimension;
        this.core = core;
    }

    public static void handle(RBMKJumpPayload payload, PayloadHandlerContext context) {
        RBMKJumpEffects.body(payload);
    }

    @Override
    public void toBytes(ByteBuf output) {
        Identifier.STREAM_CODEC.encode(output, dimension);
        BlockPos.STREAM_CODEC.encode(output, core);
    }

    @Override
    public Type<RBMKJumpPayload> type() {
        return TYPE;
    }
}
