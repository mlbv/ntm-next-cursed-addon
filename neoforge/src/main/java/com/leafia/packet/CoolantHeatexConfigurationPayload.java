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
import com.leafia.inventory.container.CoolantHeatexMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class CoolantHeatexConfigurationPayload extends ThreadedPayload {
    public static final Type<CoolantHeatexConfigurationPayload> TYPE =
            new Type<>(Identifier.parse("leafia:coolant_heatex_configuration"));
    public static final StreamCodec<ByteBuf, CoolantHeatexConfigurationPayload> STREAM_CODEC =
            streamCodec(
                    input ->
                            new CoolantHeatexConfigurationPayload(
                                    input.readInt(), input.readInt(), input.readInt()));
    private final int menu, amount, delay;

    public CoolantHeatexConfigurationPayload(int menu, int amount, int delay) {
        this.menu = menu;
        this.amount = amount;
        this.delay = delay;
    }

    public static void register() {
        Network.serverbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        CoolantHeatexConfigurationPayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    public static void handle(
            CoolantHeatexConfigurationPayload payload, PayloadHandlerContext context) {
        if (!(context.player() instanceof ServerPlayer player)
                || player.isSpectator()
                || !(player.containerMenu instanceof CoolantHeatexMenu menu)
                || menu.containerId != payload.menu
                || !menu.stillValid(player)) return;
        menu.blockEntity().configureCycle(payload.amount, payload.delay);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(menu);
        output.writeInt(amount);
        output.writeInt(delay);
    }

    @Override
    public Type<CoolantHeatexConfigurationPayload> type() {
        return TYPE;
    }
}
