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
import com.leafia.items.CursedDataComponents;
import com.leafia.items.machine.ControlUpgradeItem;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.Utf8String;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class ControlUpgradePayload extends ThreadedPayload {
    public static final Type<ControlUpgradePayload> TYPE =
            new Type<>(Identifier.parse("leafia:upgrade_control_frequency"));
    public static final StreamCodec<ByteBuf, ControlUpgradePayload> STREAM_CODEC =
            streamCodec(
                    buffer ->
                            new ControlUpgradePayload(
                                    Utf8String.read(buffer, CursedDataComponents.MAX_FREQUENCY)));
    private final String frequency;

    public ControlUpgradePayload(String frequency) {
        this.frequency = frequency;
    }

    public static void register() {
        Network.serverbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        ControlUpgradePayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    public static void handle(ControlUpgradePayload payload, PayloadHandlerContext context) {
        if (!(context.player() instanceof ServerPlayer player) || player.isSpectator()) return;
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof ControlUpgradeItem)
            stack.set(CursedDataComponents.FREQUENCY.get(), payload.frequency);
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        Utf8String.write(buffer, frequency, CursedDataComponents.MAX_FREQUENCY);
    }

    @Override
    public Type<ControlUpgradePayload> type() {
        return TYPE;
    }
}
