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
import com.leafia.client.render.DfcCameraEffects;
import com.leafia.command.OperatorShakeSettings;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public final class OperatorShakePayload extends ThreadedPayload {
    public static final Type<OperatorShakePayload> TYPE =
            new Type<>(Identifier.parse("leafia:operator_shake"));
    public static final StreamCodec<ByteBuf, OperatorShakePayload> STREAM_CODEC =
            streamCodec(
                    input -> {
                        BlockPos position =
                                input.readBoolean()
                                        ? new BlockPos(
                                                input.readInt(), input.readInt(), input.readInt())
                                        : null;
                        return new OperatorShakePayload(
                                position,
                                new OperatorShakeSettings(
                                        input.readBoolean(),
                                        input.readFloat(),
                                        input.readFloat(),
                                        input.readFloat(),
                                        input.readFloat(),
                                        input.readFloat(),
                                        input.readDouble(),
                                        input.readDouble(),
                                        input.readDouble(),
                                        input.readDouble(),
                                        input.readInt()));
                    });
    public final BlockPos position;
    public final OperatorShakeSettings settings;

    public OperatorShakePayload(BlockPos position, OperatorShakeSettings settings) {
        this.position = position == null ? null : position.immutable();
        this.settings = settings;
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        OperatorShakePayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    private static void handle(OperatorShakePayload payload, PayloadHandlerContext context) {
        DfcCameraEffects.operatorShake(
                payload.position == null ? null : Vec3.atCenterOf(payload.position),
                payload.settings);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeBoolean(position != null);
        if (position != null) {
            output.writeInt(position.getX());
            output.writeInt(position.getY());
            output.writeInt(position.getZ());
        }
        output.writeBoolean(settings.smooth());
        output.writeFloat(settings.range());
        output.writeFloat(settings.intensity());
        output.writeFloat(settings.curve());
        output.writeFloat(settings.speed());
        output.writeFloat(settings.duration());
        output.writeDouble(settings.blurDulling());
        output.writeDouble(settings.blurExponent());
        output.writeDouble(settings.bloomDulling());
        output.writeDouble(settings.bloomExponent());
        output.writeInt(settings.ease());
    }

    @Override
    public Type<OperatorShakePayload> type() {
        return TYPE;
    }
}
