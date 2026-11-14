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
import com.leafia.blockentity.machine.rbmk.CursedRBMKAcknowledgement;
import com.leafia.inventory.container.CursedRBMKAutoMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class CursedRBMKAcknowledgePayload extends ThreadedPayload {
    public static final Type<CursedRBMKAcknowledgePayload> TYPE =
            new Type<>(Identifier.parse("leafia:rbmk_acknowledge"));
    public static final StreamCodec<ByteBuf, CursedRBMKAcknowledgePayload> STREAM_CODEC =
            streamCodec(
                    input ->
                            new CursedRBMKAcknowledgePayload(input.readInt(), input.readBoolean()));
    private final int menu;
    private final boolean all;

    public CursedRBMKAcknowledgePayload(int menu, boolean all) {
        this.menu = menu;
        this.all = all;
    }

    public static void register() {
        Network.serverbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        CursedRBMKAcknowledgePayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    public static void handle(CursedRBMKAcknowledgePayload payload, PayloadHandlerContext context) {
        if (context.player() instanceof ServerPlayer player
                && !player.isSpectator()
                && ControlAuthority.openMenu(player, payload.menu)
                        instanceof CursedRBMKAutoMenu menu)
            CursedRBMKAcknowledgement.acknowledge(menu.blockEntity(), payload.all);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(menu);
        output.writeBoolean(all);
    }

    @Override
    public Type<CursedRBMKAcknowledgePayload> type() {
        return TYPE;
    }
}
