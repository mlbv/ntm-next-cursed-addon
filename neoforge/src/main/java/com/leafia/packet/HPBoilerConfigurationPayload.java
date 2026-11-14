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

import com.hbm.packet.PacketWire;
import com.hbm.packet.PayloadHandlerContext;
import com.hbm.packet.PayloadHandlerThread;
import com.hbm.packet.threading.ThreadedPayload;
import com.hbm.platform.Network;
import com.leafia.inventory.container.HPBoilerMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class HPBoilerConfigurationPayload extends ThreadedPayload {
    public static final Type<HPBoilerConfigurationPayload> TYPE =
            new Type<>(Identifier.parse("leafia:hp_boiler_configuration"));
    public static final StreamCodec<ByteBuf, HPBoilerConfigurationPayload> STREAM_CODEC =
            streamCodec(
                    input -> new HPBoilerConfigurationPayload(input.readInt(), input.readInt()));
    private final int menu, compression;

    public HPBoilerConfigurationPayload(int menu, int compression) {
        this.menu = menu;
        this.compression = compression;
    }

    public static void register() {
        Network.serverbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        HPBoilerConfigurationPayload::handle,
                        PayloadHandlerThread.MAIN));
        Network.clientbound.add(
                new Network.Registration<>(
                        HPBoilerConfigurationResultPayload.TYPE,
                        HPBoilerConfigurationResultPayload.STREAM_CODEC,
                        HPBoilerConfigurationResultPayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    public static void handle(HPBoilerConfigurationPayload payload, PayloadHandlerContext context) {
        if (!(context.player() instanceof ServerPlayer player)
                || player.isSpectator()
                || !(player.containerMenu instanceof HPBoilerMenu menu)
                || menu.containerId != payload.menu
                || !menu.stillValid(player)) return;
        var boiler = menu.blockEntity();
        boolean accepted =
                boiler.configure(
                        boiler.input.getDeclaredFluid(),
                        payload.compression,
                        boiler.input.isStrict());
        PacketWire.sendTo(
                new HPBoilerConfigurationResultPayload(
                        menu.containerId, accepted, boiler.compression()),
                player);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(menu);
        output.writeInt(compression);
    }

    @Override
    public Type<HPBoilerConfigurationPayload> type() {
        return TYPE;
    }
}
