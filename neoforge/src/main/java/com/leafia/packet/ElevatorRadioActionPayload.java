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
import com.hbm.packet.threading.ThreadedPayload;
import com.leafia.blockentity.machine.elevator.ElevatorRadioData;
import com.leafia.inventory.container.ElevatorRadioMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class ElevatorRadioActionPayload extends ThreadedPayload {
    public static final Type<ElevatorRadioActionPayload> TYPE =
            new Type<>(Identifier.parse("leafia:elevator_radio_action"));
    public static final StreamCodec<ByteBuf, ElevatorRadioActionPayload> STREAM_CODEC =
            streamCodec(ElevatorRadioActionPayload::decode);
    private final int menu;
    private final ElevatorRadioData selection;

    public ElevatorRadioActionPayload(int menu, ElevatorRadioData selection) {
        this.menu = menu;
        this.selection = selection;
    }

    private static ElevatorRadioActionPayload decode(ByteBuf input) {
        return new ElevatorRadioActionPayload(
                input.readInt(), ElevatorRadioData.STREAM_CODEC.decode(input));
    }

    public static void handle(ElevatorRadioActionPayload payload, PayloadHandlerContext context) {
        if (context.player() instanceof ServerPlayer player
                && !player.isSpectator()
                && player.containerMenu instanceof ElevatorRadioMenu menu
                && menu.containerId == payload.menu
                && menu.stillValid(player)) menu.selection(player, payload.selection);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(menu);
        ElevatorRadioData.STREAM_CODEC.encode(output, selection);
    }

    @Override
    public Type<ElevatorRadioActionPayload> type() {
        return TYPE;
    }
}
