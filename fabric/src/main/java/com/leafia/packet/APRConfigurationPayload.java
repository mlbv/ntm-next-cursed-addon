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

import com.hbm.packet.PacketWire;
import com.hbm.packet.PayloadHandlerContext;
import com.hbm.packet.PayloadHandlerThread;
import com.hbm.packet.threading.ThreadedPayload;
import com.hbm.platform.Network;
import com.leafia.blockentity.machine.apr.APRStructureActions;
import com.leafia.inventory.container.APRConfigurationMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class APRConfigurationPayload extends ThreadedPayload {
    public static final Type<APRConfigurationPayload> TYPE =
            new Type<>(Identifier.parse("leafia:apr_configuration"));
    public static final StreamCodec<ByteBuf, APRConfigurationPayload> STREAM_CODEC =
            streamCodec(APRConfigurationPayload::decode);
    private final int menu;
    private final int[] radii;
    private final boolean highlight;

    public APRConfigurationPayload(int menu, int[] radii, boolean highlight) {
        this.menu = menu;
        this.radii = radii.clone();
        this.highlight = highlight;
    }

    private static APRConfigurationPayload decode(ByteBuf input) {
        int menu = input.readInt(), count = input.readUnsignedByte();
        if (count > 7) throw new IllegalArgumentException("Too many APR chambers");
        int[] radii = new int[count];
        for (int index = 0; index < count; index++) radii[index] = input.readInt();
        return new APRConfigurationPayload(menu, radii, input.readBoolean());
    }

    public static void register() {
        Network.serverbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        APRConfigurationPayload::handle,
                        PayloadHandlerThread.MAIN));
        Network.clientbound.add(
                new Network.Registration<>(
                        APRConfigurationResultPayload.TYPE,
                        APRConfigurationResultPayload.STREAM_CODEC,
                        APRConfigurationResultPayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    public static void handle(APRConfigurationPayload payload, PayloadHandlerContext context) {
        if (!(context.player() instanceof ServerPlayer player)
                || player.isSpectator()
                || !(player.containerMenu instanceof APRConfigurationMenu menu)
                || menu.containerId != payload.menu
                || !menu.stillValid(player)
                || menu.blockEntity().assembled()) return;
        boolean accepted;
        try {
            accepted = menu.blockEntity().configure(payload.radii);
        } catch (IllegalArgumentException invalid) {
            accepted = false;
        }
        if (accepted && payload.highlight)
            accepted = APRStructureActions.showOrBuild(menu.blockEntity(), player);
        if (payload.highlight)
            PacketWire.sendTo(
                    new APRConfigurationResultPayload(menu.containerId, accepted), player);
    }

    @Override
    public void toBytes(ByteBuf output) {
        if (radii.length > 7) throw new IllegalArgumentException("Too many APR chambers");
        output.writeInt(menu);
        output.writeByte(radii.length);
        for (int radius : radii) output.writeInt(radius);
        output.writeBoolean(highlight);
    }

    @Override
    public Type<APRConfigurationPayload> type() {
        return TYPE;
    }
}
