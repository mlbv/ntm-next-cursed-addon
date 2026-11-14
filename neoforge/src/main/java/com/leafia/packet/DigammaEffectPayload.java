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
import com.leafia.client.DigammaClientEffects;
import com.leafia.world.CursedWorldClientConfig;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class DigammaEffectPayload extends ThreadedPayload {
    public static final int PANEL = 0, BACKSTAB = 1;
    public static final Type<DigammaEffectPayload> TYPE =
            new Type<>(Identifier.parse("leafia:digamma_effect"));
    public static final StreamCodec<ByteBuf, DigammaEffectPayload> STREAM_CODEC =
            streamCodec(
                    input -> new DigammaEffectPayload(input.readUnsignedByte(), input.readInt()));
    private final int kind, token;

    public DigammaEffectPayload(int kind, int token) {
        if (kind < PANEL || kind > BACKSTAB || kind == BACKSTAB && token != 0)
            throw new IllegalArgumentException("Invalid Digamma effect");
        this.kind = kind;
        this.token = token;
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        DigammaEffectPayload::handle,
                        PayloadHandlerThread.MAIN));
        DigammaActionPayload.register();
    }

    public static void brokenPanel(ServerPlayer player) {
        int token = ((com.leafia.extprop.DigammaPlayerState) (player)).leafia$panelGrant();
        PacketWire.sendTo(new DigammaEffectPayload(PANEL, token), player);
    }

    private static void handle(DigammaEffectPayload payload, PayloadHandlerContext context) {
        if (payload.kind == BACKSTAB) DigammaClientEffects.backstab();
        else {
            boolean forced = CursedWorldClientConfig.schizoMode();
            PacketWire.sendToServer(
                    new DigammaActionPayload(
                            DigammaActionPayload.PANEL_ACK, payload.token, forced));
            if (!forced) DigammaClientEffects.force();
        }
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeByte(kind);
        output.writeInt(token);
    }

    @Override
    public Type<DigammaEffectPayload> type() {
        return TYPE;
    }
}
