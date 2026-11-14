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
import com.leafia.inventory.container.APRMainMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class APRControlPayload extends ThreadedPayload {
    public static final Type<APRControlPayload> TYPE =
            new Type<>(Identifier.parse("leafia:apr_control"));
    public static final StreamCodec<ByteBuf, APRControlPayload> STREAM_CODEC =
            streamCodec(input -> new APRControlPayload(input.readInt(), input.readDouble()));
    private final int menu;
    private final double control;

    public APRControlPayload(int menu, double control) {
        this.menu = menu;
        this.control = control;
    }

    public static void register() {
        Network.serverbound.add(
                new Network.Registration<>(
                        TYPE, STREAM_CODEC, APRControlPayload::handle, PayloadHandlerThread.MAIN));
    }

    public static void handle(APRControlPayload payload, PayloadHandlerContext context) {
        if (context.player() instanceof ServerPlayer player
                && !player.isSpectator()
                && player.containerMenu instanceof APRMainMenu menu
                && menu.containerId == payload.menu
                && menu.stillValid(player)
                && Double.isFinite(payload.control)
                && payload.control >= 10
                && payload.control <= 100) menu.blockEntity().targetControl(payload.control);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(menu);
        output.writeDouble(control);
    }

    @Override
    public Type<APRControlPayload> type() {
        return TYPE;
    }
}
