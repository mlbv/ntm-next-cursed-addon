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

import com.hbm.packet.ControlAuthority;
import com.hbm.packet.PayloadHandlerContext;
import com.hbm.packet.PayloadHandlerThread;
import com.hbm.packet.threading.ThreadedPayload;
import com.hbm.platform.Network;
import com.leafia.inventory.container.CursedZirnoxMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class CursedZirnoxControlPayload extends ThreadedPayload {
    public static final int RODS = 0, COMPRESSION = 1, VALVE = 2;
    public static final Type<CursedZirnoxControlPayload> TYPE =
            new Type<>(Identifier.parse("leafia:zirnox_control"));
    public static final StreamCodec<ByteBuf, CursedZirnoxControlPayload> STREAM_CODEC =
            streamCodec(
                    input ->
                            new CursedZirnoxControlPayload(
                                    input.readInt(), input.readUnsignedByte(), input.readInt()));
    private final int menu, action, value;

    public CursedZirnoxControlPayload(int menu, int action, int value) {
        this.menu = menu;
        this.action = action;
        this.value = value;
    }

    public static void register() {
        Network.serverbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        CursedZirnoxControlPayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    public static void handle(CursedZirnoxControlPayload payload, PayloadHandlerContext context) {
        if (!(context.player() instanceof ServerPlayer player)
                || player.isSpectator()
                || !(ControlAuthority.openMenu(player, payload.menu)
                        instanceof CursedZirnoxMenu menu)) return;
        var reactor = menu.blockEntity();
        switch (payload.action) {
            case RODS ->
                    ((com.leafia.blockentity.machine.CursedZirnox) (reactor))
                            .cursed$rodsTarget(payload.value);
            case COMPRESSION ->
                    ((com.leafia.blockentity.machine.CursedZirnox) (reactor))
                            .cursed$compression(payload.value);
            case VALVE -> {
                if (payload.value == 0 || payload.value == 1) menu.valve(payload.value == 1);
            }
            default -> {}
        }
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(menu);
        output.writeByte(action);
        output.writeInt(value);
    }

    @Override
    public Type<CursedZirnoxControlPayload> type() {
        return TYPE;
    }
}
