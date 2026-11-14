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
import com.leafia.blockentity.machine.CursedWind;
import com.leafia.saveddata.CursedWindData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class CursedWindPayload extends ThreadedPayload {
    public static final Type<CursedWindPayload> TYPE = new Type<>(Identifier.parse("leafia:wind"));
    public static final StreamCodec<ByteBuf, CursedWindPayload> STREAM_CODEC =
            streamCodec(
                    input ->
                            new CursedWindPayload(
                                    input.readDouble(), input.readDouble(), input.readDouble()));
    private final double power, angle, lastAngle;

    public CursedWindPayload(CursedWindData wind) {
        this(wind.power, wind.angle, wind.lastAngle);
    }

    public CursedWindPayload(double power, double angle, double lastAngle) {
        this.power = power;
        this.angle = angle;
        this.lastAngle = lastAngle;
    }

    public static void handle(CursedWindPayload payload, PayloadHandlerContext context) {
        CursedWind.receive(payload.power, payload.angle, payload.lastAngle);
    }

    @Override
    protected int bodyCapacity() {
        return 24;
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeDouble(power).writeDouble(angle).writeDouble(lastAngle);
    }

    @Override
    public Type<CursedWindPayload> type() {
        return TYPE;
    }
}
