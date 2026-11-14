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
import com.leafia.inventory.container.DuctGaugeMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class DuctGaugeMaximumPayload extends ThreadedPayload {
    public static final Type<DuctGaugeMaximumPayload> TYPE =
            new Type<>(Identifier.parse("leafia:fluid_gauge_maximum"));
    public static final StreamCodec<ByteBuf, DuctGaugeMaximumPayload> STREAM_CODEC =
            streamCodec(input -> new DuctGaugeMaximumPayload(input.readInt(), input.readLong()));
    private final int menu;
    private final long maximum;

    public DuctGaugeMaximumPayload(int menu, long maximum) {
        this.menu = menu;
        this.maximum = maximum;
    }

    public static void register() {
        Network.serverbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        DuctGaugeMaximumPayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    public static void handle(DuctGaugeMaximumPayload message, PayloadHandlerContext context) {
        if (!(context.player() instanceof ServerPlayer player)
                || player.isSpectator()
                || !(player.containerMenu instanceof DuctGaugeMenu menu)
                || menu.containerId != message.menu
                || !menu.stillValid(player)) return;
        menu.blockEntity().maximum(message.maximum);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(menu).writeLong(maximum);
    }

    @Override
    public Type<DuctGaugeMaximumPayload> type() {
        return TYPE;
    }
}
