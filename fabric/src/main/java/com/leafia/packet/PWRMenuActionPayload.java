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
import com.leafia.inventory.container.PWRTerminalMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class PWRMenuActionPayload extends ThreadedPayload {
    public enum Action {
        MASTER,
        DEMAND,
        COMPRESSION,
        DRAIN,
        REMOVE_DEMAND,
        PAGE
    }

    public static final Type<PWRMenuActionPayload> TYPE =
            new Type<>(Identifier.parse("leafia:pwr_menu_action"));
    public static final StreamCodec<ByteBuf, PWRMenuActionPayload> STREAM_CODEC =
            streamCodec(
                    in ->
                            new PWRMenuActionPayload(
                                    in.readInt(),
                                    Action.values()[in.readUnsignedByte()],
                                    in.readInt(),
                                    in.readDouble(),
                                    ByteBufCodecs.STRING_UTF8.decode(in)));
    public final int menu, index;
    public final Action action;
    public final double number;
    public final String name;

    public PWRMenuActionPayload(int menu, Action action, int index, double number, String name) {
        this.menu = menu;
        this.action = action;
        this.index = index;
        this.number = number;
        this.name = name;
    }

    public static void register() {
        Network.serverbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        PWRMenuActionPayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    static void handle(PWRMenuActionPayload message, PayloadHandlerContext context) {
        if (!(context.player() instanceof ServerPlayer player)
                || player.isSpectator()
                || !(player.containerMenu instanceof PWRTerminalMenu menu)
                || menu.containerId != message.menu
                || !menu.stillValid(player)) return;
        if (!Double.isFinite(message.number) || message.number < 0 || message.number > 1) return;
        if (message.action == Action.COMPRESSION && (message.index < 0 || message.index > 2)
                || message.action == Action.DRAIN && (message.index < 0 || message.index >= 8)
                || message.action == Action.PAGE
                        && (message.index < 0 || message.index >= menu.view().pages())) return;
        menu.action(message.action, message.index, message.number, message.name, player);
    }

    @Override
    public void toBytes(ByteBuf out) {
        out.writeInt(menu);
        out.writeByte(action.ordinal());
        out.writeInt(index);
        out.writeDouble(number);
        ByteBufCodecs.STRING_UTF8.encode(out, name);
    }

    @Override
    public Type<PWRMenuActionPayload> type() {
        return TYPE;
    }
}
