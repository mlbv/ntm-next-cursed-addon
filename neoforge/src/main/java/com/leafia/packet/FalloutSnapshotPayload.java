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
import com.leafia.handler.fallout.FalloutField;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class FalloutSnapshotPayload extends ThreadedPayload {
    public static final Type<FalloutSnapshotPayload> TYPE =
            new Type<>(Identifier.parse("leafia:fallout_fields"));
    public static final StreamCodec<ByteBuf, FalloutSnapshotPayload> STREAM_CODEC =
            streamCodec(FalloutSnapshotPayload::decode);
    public static Consumer<FalloutSnapshotPayload> CLIENT;
    public final Identifier dimension;
    public final long gameTime;
    public final List<FalloutField> fields;

    public FalloutSnapshotPayload(Identifier dimension, long gameTime, List<FalloutField> fields) {
        this.dimension = dimension;
        this.gameTime = gameTime;
        this.fields = List.copyOf(fields);
    }

    private static FalloutSnapshotPayload decode(ByteBuf input) {
        var dimension = Identifier.parse(ByteBufCodecs.STRING_UTF8.decode(input));
        long time = input.readLong();
        int count = input.readInt();
        if (count < 0 || count > input.readableBytes() / 32)
            throw new DecoderException("Invalid fallout field snapshot count");
        var fields = new ArrayList<FalloutField>(count);
        for (int i = 0; i < count; i++)
            fields.add(
                    new FalloutField(
                            input.readDouble(),
                            input.readDouble(),
                            input.readDouble(),
                            input.readLong()));
        return new FalloutSnapshotPayload(dimension, time, fields);
    }

    public static void handle(FalloutSnapshotPayload payload, PayloadHandlerContext context) {
        CLIENT.accept(payload);
    }

    @Override
    protected int bodyCapacity() {
        return 64 + fields.size() * 32;
    }

    @Override
    public void toBytes(ByteBuf output) {
        ByteBufCodecs.STRING_UTF8.encode(output, dimension.toString());
        output.writeLong(gameTime).writeInt(fields.size());
        for (var field : fields)
            output.writeDouble(field.x())
                    .writeDouble(field.z())
                    .writeDouble(field.radius())
                    .writeLong(field.elapsed());
    }

    @Override
    public Type<FalloutSnapshotPayload> type() {
        return TYPE;
    }
}
