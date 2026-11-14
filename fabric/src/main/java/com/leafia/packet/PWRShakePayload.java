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
import com.leafia.client.PWRShakeClient;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class PWRShakePayload extends ThreadedPayload {
    public static final Type<PWRShakePayload> TYPE =
            new Type<>(Identifier.parse("leafia:pwr_shake"));
    public static final StreamCodec<ByteBuf, PWRShakePayload> STREAM_CODEC =
            streamCodec(PWRShakePayload::decode);
    public final BlockPos position;
    public final double size;
    public final int toughness;
    public final boolean far;

    public PWRShakePayload(BlockPos position, double size, int toughness, boolean far) {
        if (!Double.isFinite(size) || size <= 0 || toughness < 0)
            throw new IllegalArgumentException("Invalid PWR source shake dimensions");
        this.position = position.immutable();
        this.size = size;
        this.toughness = toughness;
        this.far = far;
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE, STREAM_CODEC, PWRShakePayload::handle, PayloadHandlerThread.MAIN));
    }

    private static PWRShakePayload decode(ByteBuf input) {
        return new PWRShakePayload(
                BlockPos.of(input.readLong()),
                input.readDouble(),
                input.readInt(),
                input.readBoolean());
    }

    private static void handle(PWRShakePayload payload, PayloadHandlerContext context) {
        PWRShakeClient.receive(payload);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeLong(position.asLong());
        output.writeDouble(size);
        output.writeInt(toughness);
        output.writeBoolean(far);
    }

    @Override
    public Type<PWRShakePayload> type() {
        return TYPE;
    }
}
