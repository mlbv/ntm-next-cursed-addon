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
import com.leafia.client.gui.APRConfigurationScreen;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class APRConfigurationResultPayload extends ThreadedPayload {
    public static final Type<APRConfigurationResultPayload> TYPE =
            new Type<>(Identifier.parse("leafia:apr_configuration_result"));
    public static final StreamCodec<ByteBuf, APRConfigurationResultPayload> STREAM_CODEC =
            streamCodec(
                    input ->
                            new APRConfigurationResultPayload(
                                    input.readInt(), input.readBoolean()));
    private final int menu;
    private final boolean accepted;

    public APRConfigurationResultPayload(int menu, boolean accepted) {
        this.menu = menu;
        this.accepted = accepted;
    }

    public static void handle(
            APRConfigurationResultPayload payload, PayloadHandlerContext context) {
        APRConfigurationScreen.result(payload.menu, payload.accepted);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(menu);
        output.writeBoolean(accepted);
    }

    @Override
    public Type<APRConfigurationResultPayload> type() {
        return TYPE;
    }
}
