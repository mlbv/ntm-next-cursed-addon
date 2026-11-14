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
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.leafia.inventory.container.DfcCreativeEmitterMenu;
import com.leafia.inventory.container.DfcEmitterMenu;
import com.leafia.inventory.container.DfcExchangerMenu;
import com.leafia.inventory.container.DfcPulserMenu;
import com.leafia.inventory.container.DfcReceiverMenu;
import com.leafia.inventory.container.DfcStabilizerMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.Utf8String;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class DfcSettingsPayload extends ThreadedPayload {
    public static final Type<DfcSettingsPayload> TYPE =
            new Type<>(Identifier.parse("leafia:dfc_settings"));
    public static final StreamCodec<ByteBuf, DfcSettingsPayload> STREAM_CODEC =
            streamCodec(
                    in ->
                            new DfcSettingsPayload(
                                    in.readInt(),
                                    in.readUnsignedByte(),
                                    in.readLong(),
                                    in.readDouble(),
                                    Utf8String.read(in, 128)));
    public final int menu, action;
    public final long integer;
    public final double decimal;
    public final String text;

    public DfcSettingsPayload(int menu, int action, long integer, double decimal, String text) {
        this.menu = menu;
        this.action = action;
        this.integer = integer;
        this.decimal = decimal;
        this.text = text;
    }

    public static void register() {
        Network.serverbound.add(
                new Network.Registration<>(
                        TYPE, STREAM_CODEC, DfcSettingsPayload::handle, PayloadHandlerThread.MAIN));
    }

    public static void handle(DfcSettingsPayload message, PayloadHandlerContext context) {
        if (!DfcRuntimeData.enabled()
                || !(context.player() instanceof ServerPlayer player)
                || player.isSpectator()
                || player.containerMenu.containerId != message.menu
                || !player.containerMenu.stillValid(player)) return;
        var menu = player.containerMenu;
        if (menu instanceof DfcEmitterMenu emitter) {
            var machine = emitter.blockEntity();
            if (message.action == 0
                    && message.integer >= 1
                    && message.integer <= 100
                    && machine.watts != (int) message.integer) {
                machine.hbm$syncSet$DfcEmitterBlockEntity$watts((int) message.integer);
                machine.markChanged();
                machine.syncUnitsChanged(1, 1L << 1);
            } else if (message.action == 1) {
                machine.hbm$syncSet$DfcEmitterBlockEntity$isOn(!machine.isOn);
                machine.markChanged();
                machine.syncUnitsChanged(1, 1L << 4);
            }
        } else if (menu instanceof DfcCreativeEmitterMenu emitter) {
            var machine = emitter.blockEntity();
            if (message.action == 0 && message.integer >= 0 && message.integer < 4)
                machine.select((int) message.integer);
            else if (message.action >= 1 && message.action <= 4 && message.integer >= 0)
                machine.pulse(message.action - 1, message.integer);
            else if (message.action == 5) {
                machine.hbm$syncSet$DfcEmitterBlockEntity$isOn(!machine.isOn);
                machine.markChanged();
                machine.syncUnitsChanged(1, 1L << 4);
            }
        } else if (menu instanceof DfcReceiverMenu receiver) {
            if (message.action == 0
                    && Double.isFinite(message.decimal)
                    && message.decimal >= 0
                    && message.decimal <= 1)
                ((com.leafia.blockentity.machine.dfc.DfcAbsorber) (receiver.blockEntity()))
                        .dfc$level(message.decimal);
        } else if (menu instanceof DfcStabilizerMenu stabilizer) {
            if (message.action == 0
                    && message.integer >= 1
                    && message.integer <= 100
                    && stabilizer.blockEntity().watts != (int) message.integer) {
                stabilizer
                        .blockEntity()
                        .hbm$syncSet$DfcStabilizerBlockEntity$watts((int) message.integer);
                stabilizer.blockEntity().markChanged();
                stabilizer.blockEntity().syncUnitsChanged(1, 1L << 1);
            }
        } else if (menu instanceof DfcExchangerMenu exchanger) {
            var machine = exchanger.blockEntity();
            if (message.integer < 1 || message.integer > Integer.MAX_VALUE) return;
            switch (message.action) {
                case 0 -> machine.amount((int) message.integer);
                case 1 -> machine.delay((int) message.integer);
                case 2 -> machine.setInput(machine.input.getTankType(), (int) message.integer);
            }
        } else if (menu instanceof DfcPulserMenu pulser) {
            if (message.action == 30) {
                pulser.authenticate(player, message.text, true);
                return;
            }
            if (message.action == 0) {
                pulser.authenticate(player, message.text, false);
                return;
            }
            if (!pulser.authorized(player)) return;
            if (message.action == 1) pulser.blockEntity().active(message.integer != 0);
            else if (message.action == 2) pulser.blockEntity().toggleDetonation();
        }
    }

    @Override
    public void toBytes(ByteBuf out) {
        out.writeInt(menu);
        out.writeByte(action);
        out.writeLong(integer);
        out.writeDouble(decimal);
        Utf8String.write(out, text, 128);
    }

    @Override
    public Type<DfcSettingsPayload> type() {
        return TYPE;
    }
}
