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
import com.leafia.client.gui.HPBoilerScreen;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class HPBoilerConfigurationResultPayload extends ThreadedPayload {
    public static final Type<HPBoilerConfigurationResultPayload> TYPE =
            new Type<>(Identifier.parse("leafia:hp_boiler_configuration_result"));
    public static final StreamCodec<ByteBuf, HPBoilerConfigurationResultPayload> STREAM_CODEC =
            streamCodec(
                    input ->
                            new HPBoilerConfigurationResultPayload(
                                    input.readInt(),
                                    input.readBoolean(),
                                    input.readUnsignedByte()));
    private final int menu, compression;
    private final boolean accepted;

    public HPBoilerConfigurationResultPayload(int menu, boolean accepted, int compression) {
        this.menu = menu;
        this.accepted = accepted;
        this.compression = compression;
    }

    public static void handle(
            HPBoilerConfigurationResultPayload payload, PayloadHandlerContext context) {
        HPBoilerScreen.result(payload.menu, payload.accepted, payload.compression);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(menu);
        output.writeBoolean(accepted);
        output.writeByte(compression);
    }

    @Override
    public Type<HPBoilerConfigurationResultPayload> type() {
        return TYPE;
    }
}
