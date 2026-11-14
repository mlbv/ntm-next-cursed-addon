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
import com.leafia.items.machine.FuzzyIdentifierItem;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class FuzzyTankLearnPayload extends ThreadedPayload {
    public static final Type<FuzzyTankLearnPayload> TYPE =
            new Type<>(Identifier.parse("leafia:fuzzy_tank_learn"));
    public static final StreamCodec<ByteBuf, FuzzyTankLearnPayload> STREAM_CODEC =
            streamCodec(
                    input ->
                            new FuzzyTankLearnPayload(
                                    input.readInt(),
                                    Identifier.parse(ByteBufCodecs.STRING_UTF8.decode(input))));
    public final int menu;
    public final Identifier fluid;

    public FuzzyTankLearnPayload(int menu, Identifier fluid) {
        this.menu = menu;
        this.fluid = fluid;
    }

    public static void register() {
        Network.serverbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        FuzzyTankLearnPayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    public static void handle(FuzzyTankLearnPayload payload, PayloadHandlerContext context) {
        if (!(context.player() instanceof ServerPlayer player) || player.isSpectator()) return;
        var menu = player.containerMenu;
        if (menu == player.inventoryMenu
                || menu.containerId != payload.menu
                || !menu.stillValid(player)
                || !BuiltInRegistries.FLUID.containsKey(payload.fluid)) return;
        FuzzyIdentifierItem.learnFromMenu(
                player, menu.getCarried(), BuiltInRegistries.FLUID.getValue(payload.fluid));
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(menu);
        ByteBufCodecs.STRING_UTF8.encode(output, fluid.toString());
    }

    @Override
    public Type<FuzzyTankLearnPayload> type() {
        return TYPE;
    }
}
