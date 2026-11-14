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
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.pwr.PWRMenuView;
import com.leafia.blockentity.machine.pwr.PWRTerminalBlockEntity;
import com.leafia.inventory.container.PWRTerminalMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class PWRMenuViewPayload extends ThreadedPayload {
    public static final Type<PWRMenuViewPayload> TYPE =
            new Type<>(Identifier.parse("leafia:pwr_menu_view"));
    public static final StreamCodec<ByteBuf, PWRMenuViewPayload> STREAM_CODEC =
            streamCodec(in -> new PWRMenuViewPayload(in.readInt(), PWRMenuView.read(in)));
    public final int menu;
    public final PWRMenuView view;

    public PWRMenuViewPayload(int menu, PWRMenuView view) {
        this.menu = menu;
        this.view = view;
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE, STREAM_CODEC, PWRMenuViewPayload::handle, PayloadHandlerThread.MAIN));
    }

    private static void handle(PWRMenuViewPayload message, PayloadHandlerContext context) {
        var player = context.player();
        if (message.menu < 0) {
            if (!(ChunkUtil.blockEntityIfLoaded(player.level(), message.view.terminal())
                    instanceof PWRTerminalBlockEntity terminal))
                throw new IllegalStateException(
                        "PWR opening terminal is not resident: " + message.view.terminal());
            terminal.receiveOpening(message.view);
        } else if (player.containerMenu instanceof PWRTerminalMenu menu
                && menu.containerId == message.menu) menu.receiveView(message.view);
    }

    @Override
    public void toBytes(ByteBuf out) {
        out.writeInt(menu);
        view.write(out);
    }

    @Override
    public Type<PWRMenuViewPayload> type() {
        return TYPE;
    }
}
