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
import com.leafia.hazard.CursedAdvisorWarnings;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class CursedAdvisorWarningPayload extends ThreadedPayload {
    public static final Type<CursedAdvisorWarningPayload> TYPE =
            new Type<>(Identifier.parse("leafia:advisor_warning"));
    public static final StreamCodec<ByteBuf, CursedAdvisorWarningPayload> STREAM_CODEC =
            streamCodec(input -> new CursedAdvisorWarningPayload(input.readInt()));
    private final int warning;

    public CursedAdvisorWarningPayload(int warning) {
        if (warning < 0 || warning > 4)
            throw new IllegalArgumentException("Unknown advisor warning ID " + warning);
        this.warning = warning;
    }

    public int warning() {
        return warning;
    }

    public static void handle(CursedAdvisorWarningPayload payload, PayloadHandlerContext context) {
        CursedAdvisorWarnings.receive(payload.warning);
    }

    @Override
    protected int bodyCapacity() {
        return 4;
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(warning);
    }

    @Override
    public Type<CursedAdvisorWarningPayload> type() {
        return TYPE;
    }
}
