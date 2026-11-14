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

import com.hbm.inventory.container.RBMKConsoleMenu;
import com.hbm.packet.ControlAuthority;
import com.hbm.packet.PayloadHandlerContext;
import com.hbm.packet.PayloadHandlerThread;
import com.hbm.packet.threading.ThreadedPayload;
import com.hbm.platform.Network;
import com.leafia.blockentity.machine.rbmk.CursedRBMKAcknowledgement;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class CursedRBMKScramPayload extends ThreadedPayload {
    public static final Type<CursedRBMKScramPayload> TYPE =
            new Type<>(Identifier.parse("leafia:rbmk_scram"));
    public static final StreamCodec<ByteBuf, CursedRBMKScramPayload> STREAM_CODEC =
            streamCodec(input -> new CursedRBMKScramPayload(input.readInt()));
    private final int menu;

    public CursedRBMKScramPayload(int menu) {
        this.menu = menu;
    }

    public static void register() {
        Network.serverbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        CursedRBMKScramPayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    public static void handle(CursedRBMKScramPayload payload, PayloadHandlerContext context) {
        if (context.player() instanceof ServerPlayer player
                && !player.isSpectator()
                && ControlAuthority.openMenu(player, payload.menu) instanceof RBMKConsoleMenu menu)
            CursedRBMKAcknowledgement.latch(menu.blockEntity());
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(menu);
    }

    @Override
    public Type<CursedRBMKScramPayload> type() {
        return TYPE;
    }
}
