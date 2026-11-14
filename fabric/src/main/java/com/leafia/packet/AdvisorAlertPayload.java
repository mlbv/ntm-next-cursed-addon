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
import java.util.function.BiConsumer;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class AdvisorAlertPayload extends ThreadedPayload {
    public static final Type<AdvisorAlertPayload> TYPE =
            new Type<>(Identifier.parse("leafia:advisor_alert"));
    public static final StreamCodec<ByteBuf, AdvisorAlertPayload> STREAM_CODEC =
            streamCodec(input -> new AdvisorAlertPayload(input.readInt(), input.readInt()));
    public static BiConsumer<Integer, Integer> CLIENT =
            (alerts, logged) -> {
                throw new IllegalStateException("Advisor client handler is not initialized");
            };
    public final int alerts, logged;

    public AdvisorAlertPayload(int alerts, int logged) {
        if ((alerts & ~511) != 0 || (logged & ~alerts) != 0)
            throw new IllegalArgumentException("Invalid Advisor alert masks");
        this.alerts = alerts;
        this.logged = logged;
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        AdvisorAlertPayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    private static void handle(AdvisorAlertPayload payload, PayloadHandlerContext context) {
        CLIENT.accept(payload.alerts, payload.logged);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(alerts);
        output.writeInt(logged);
    }

    @Override
    public Type<AdvisorAlertPayload> type() {
        return TYPE;
    }
}
