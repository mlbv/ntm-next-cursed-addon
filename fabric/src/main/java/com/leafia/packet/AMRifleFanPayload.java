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
import io.netty.buffer.ByteBuf;
import java.util.function.Consumer;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class AMRifleFanPayload extends ThreadedPayload {
    public static final Type<AMRifleFanPayload> TYPE =
            new Type<>(Identifier.parse("leafia:am_rifle_fan"));
    public static final StreamCodec<ByteBuf, AMRifleFanPayload> STREAM_CODEC =
            streamCodec(
                    b ->
                            new AMRifleFanPayload(
                                    b.readInt(), b.readLong(), b.readFloat(), b.readFloat()));
    public static Consumer<AMRifleFanPayload> CLIENT =
            message -> {
                throw new IllegalStateException("AM rifle fan client handler is not initialized");
            };
    public final int entityId;
    public final long soundId;
    public final float volume, pitch;

    public AMRifleFanPayload(int entityId, long soundId, float volume, float pitch) {
        this.entityId = entityId;
        this.soundId = soundId;
        this.volume = volume;
        this.pitch = pitch;
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE, STREAM_CODEC, AMRifleFanPayload::handle, PayloadHandlerThread.MAIN));
    }

    private static void handle(AMRifleFanPayload message, PayloadHandlerContext ctx) {
        CLIENT.accept(message);
    }

    @Override
    public void toBytes(ByteBuf b) {
        b.writeInt(entityId);
        b.writeLong(soundId);
        b.writeFloat(volume);
        b.writeFloat(pitch);
    }

    @Override
    public Type<AMRifleFanPayload> type() {
        return TYPE;
    }
}
