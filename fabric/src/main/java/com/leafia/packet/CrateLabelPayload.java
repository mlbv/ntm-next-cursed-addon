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
import com.leafia.blockentity.machine.storage.CrateLabels;
import com.leafia.inventory.container.CrateLabelMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.Utf8String;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class CrateLabelPayload extends ThreadedPayload {
    public static final Type<CrateLabelPayload> TYPE =
            new Type<>(Identifier.parse("leafia:crate_label"));
    public static final StreamCodec<ByteBuf, CrateLabelPayload> STREAM_CODEC =
            streamCodec(CrateLabelPayload::decode);
    private final int menu;
    private final int index;
    private final String text;

    public CrateLabelPayload(int menu, int index, String text) {
        this.menu = menu;
        this.index = index;
        this.text = text;
    }

    public static void register() {
        Network.serverbound.add(
                new Network.Registration<>(
                        TYPE, STREAM_CODEC, CrateLabelPayload::handle, PayloadHandlerThread.MAIN));
    }

    private static CrateLabelPayload decode(ByteBuf buffer) {
        return new CrateLabelPayload(
                buffer.readInt(), buffer.readUnsignedByte(), Utf8String.read(buffer, 32));
    }

    public static void handle(CrateLabelPayload payload, PayloadHandlerContext context) {
        if (!(context.player() instanceof ServerPlayer player)
                || player.isSpectator()
                || !(player.containerMenu instanceof CrateLabelMenu menu)
                || menu.containerId != payload.menu
                || !menu.stillValid(player)) return;
        if (payload.index == 255 && payload.text.isEmpty()) {
            player.closeContainer();
            return;
        }
        if (!CrateLabels.validLabel(payload.index, payload.text)
                || payload.index < 4 && payload.index != menu.sideIndex) return;
        ((com.leafia.blockentity.machine.storage.CrateLabels) (menu.blockEntity()))
                .label(payload.index, payload.text);
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(menu);
        buffer.writeByte(index);
        Utf8String.write(buffer, text, 32);
    }

    @Override
    public Type<CrateLabelPayload> type() {
        return TYPE;
    }
}
