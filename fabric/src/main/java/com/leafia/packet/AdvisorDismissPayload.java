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
import com.leafia.inventory.container.AdvisorMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class AdvisorDismissPayload extends ThreadedPayload {
    public static final Type<AdvisorDismissPayload> TYPE =
            new Type<>(Identifier.parse("leafia:advisor_dismiss"));
    public static final StreamCodec<ByteBuf, AdvisorDismissPayload> STREAM_CODEC =
            streamCodec(
                    input ->
                            new AdvisorDismissPayload(
                                    input.readInt(), input.readLong(), input.readLong()));
    public final int menu;
    public final long revision, id;

    public AdvisorDismissPayload(int menu, long revision, long id) {
        this.menu = menu;
        this.revision = revision;
        this.id = id;
    }

    public static void register() {
        Network.serverbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        AdvisorDismissPayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    public static void handle(AdvisorDismissPayload payload, PayloadHandlerContext context) {
        if (context.player() instanceof ServerPlayer player
                && player.containerMenu instanceof AdvisorMenu menu
                && menu.containerId == payload.menu)
            menu.dismiss(player, payload.revision, payload.id);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(menu);
        output.writeLong(revision);
        output.writeLong(id);
    }

    @Override
    public Type<AdvisorDismissPayload> type() {
        return TYPE;
    }
}
