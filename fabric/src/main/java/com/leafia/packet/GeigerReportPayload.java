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
import com.leafia.client.GeigerReportClient;
import com.leafia.items.tool.CursedGeigerReport;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class GeigerReportPayload extends ThreadedPayload {
    public static final Type<GeigerReportPayload> TYPE =
            new Type<>(Identifier.parse("leafia:geiger_report"));
    public static final StreamCodec<ByteBuf, GeigerReportPayload> STREAM_CODEC =
            streamCodec(
                    input ->
                            new GeigerReportPayload(
                                    new CursedGeigerReport.Readings(
                                            input.readDouble(),
                                            input.readDouble(),
                                            input.readDouble(),
                                            input.readDouble(),
                                            input.readDouble(),
                                            input.readDouble(),
                                            input.readBoolean(),
                                            input.readDouble())));
    public final CursedGeigerReport.Readings readings;

    public GeigerReportPayload(CursedGeigerReport.Readings readings) {
        this.readings = readings;
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        GeigerReportPayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    private static void handle(GeigerReportPayload payload, PayloadHandlerContext context) {
        GeigerReportClient.receive(payload);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeDouble(readings.chunk());
        output.writeDouble(readings.environment());
        output.writeDouble(readings.received());
        output.writeDouble(readings.accumulated());
        output.writeDouble(readings.resistance());
        output.writeDouble(readings.coefficient());
        output.writeBoolean(readings.classification());
        output.writeDouble(readings.activation());
    }

    @Override
    public Type<GeigerReportPayload> type() {
        return TYPE;
    }
}
