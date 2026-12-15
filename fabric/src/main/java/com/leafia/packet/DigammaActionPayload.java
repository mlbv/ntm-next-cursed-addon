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

import com.hbm.lib.ModDamageTypes;
import com.hbm.packet.PacketWire;
import com.hbm.packet.PayloadHandlerContext;
import com.hbm.packet.PayloadHandlerThread;
import com.hbm.packet.threading.ThreadedPayload;
import com.hbm.platform.Network;
import com.hbm.util.ContaminationUtil;
import com.leafia.extprop.DigammaPlayerState;
import com.leafia.world.biome.CursedBiomes;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public final class DigammaActionPayload extends ThreadedPayload {
    public static final int BACKSTAB = 0, PANEL_ACK = 1;
    public static final Type<DigammaActionPayload> TYPE =
            new Type<>(Identifier.parse("leafia:digamma_action"));
    public static final StreamCodec<ByteBuf, DigammaActionPayload> STREAM_CODEC =
            streamCodec(
                    input ->
                            new DigammaActionPayload(
                                    input.readUnsignedByte(),
                                    input.readInt(),
                                    input.readBoolean()));
    private final int kind, token;
    private final boolean forced;

    public DigammaActionPayload(int kind, int token, boolean forced) {
        if (kind < BACKSTAB || kind > PANEL_ACK || kind == BACKSTAB && token != 0)
            throw new IllegalArgumentException("Invalid Digamma action");
        this.kind = kind;
        this.token = token;
        this.forced = forced;
    }

    public static void register() {
        Network.serverbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        DigammaActionPayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    private static void handle(DigammaActionPayload payload, PayloadHandlerContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        var state = (DigammaPlayerState) ((java.lang.Object) (player));
        if (payload.kind == PANEL_ACK) {
            if (state.leafia$consumePanelGrant(payload.token) && payload.forced)
                ContaminationUtil.applyDigammaData(player, .2F);
        } else {
            if (player.isCreative() || player.isSpectator() || player.getHealth() <= 6) return;
            if (!payload.forced
                    && !player.level()
                            .getBiome(player.blockPosition())
                            .is(CursedBiomes.DIGAMMA_CRATER)) return;
            if (!state.leafia$allowBackstab(player.level().getGameTime())) return;
            if (!player.hurtServer(
                    player.level(), player.damageSources().source(ModDamageTypes.BLOOD_LOSS), 4F))
                return;
            ((Entity) player).syncVelocity = false;
            PacketWire.sendTo(new DigammaEffectPayload(DigammaEffectPayload.BACKSTAB, 0), player);
        }
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeByte(kind);
        output.writeInt(token);
        output.writeBoolean(forced);
    }

    @Override
    public Type<DigammaActionPayload> type() {
        return TYPE;
    }
}
