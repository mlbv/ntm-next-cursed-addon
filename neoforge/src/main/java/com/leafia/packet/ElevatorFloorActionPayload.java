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
import com.leafia.inventory.container.ElevatorFloorMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class ElevatorFloorActionPayload extends ThreadedPayload {
    public static final Type<ElevatorFloorActionPayload> TYPE =
            new Type<>(Identifier.parse("leafia:elevator_floor_action"));
    public static final StreamCodec<ByteBuf, ElevatorFloorActionPayload> STREAM_CODEC =
            streamCodec(ElevatorFloorActionPayload::decode);
    private final int menu, floor;
    private final BlockPos owner;

    public ElevatorFloorActionPayload(int menu, BlockPos owner, int floor) {
        this.menu = menu;
        this.owner = owner.immutable();
        this.floor = floor;
    }

    private static ElevatorFloorActionPayload decode(ByteBuf input) {
        return new ElevatorFloorActionPayload(
                input.readInt(), BlockPos.of(input.readLong()), input.readInt());
    }

    public static void handle(ElevatorFloorActionPayload payload, PayloadHandlerContext context) {
        if (!(context.player() instanceof ServerPlayer player)
                || player.isSpectator()
                || !(player.containerMenu instanceof ElevatorFloorMenu menu)
                || menu.containerId != payload.menu
                || !menu.stillValid(player)
                || !menu.blockEntity().getBlockPos().equals(payload.owner)) return;
        menu.blockEntity().floor(payload.floor);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(menu);
        output.writeLong(owner.asLong());
        output.writeInt(floor);
    }

    @Override
    public Type<ElevatorFloorActionPayload> type() {
        return TYPE;
    }
}
