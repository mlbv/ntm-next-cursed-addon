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

package com.leafia.blockentity.machine.elevator;

import com.hbm.packet.PayloadHandlerThread;
import com.hbm.platform.Network;
import com.hbm.platform.ServerEvents;
import com.leafia.entity.logic.ElevatorCabinEntity;
import com.leafia.packet.ElevatorButtonFeedbackPayload;
import com.leafia.packet.ElevatorCabinActionPayload;
import com.leafia.packet.ElevatorFloorActionPayload;
import com.leafia.packet.ElevatorRadioActionPayload;
import com.leafia.packet.ElevatorStatePayload;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public final class ElevatorPackets {
    private ElevatorPackets() {}

    public static void register() {
        Network.serverbound.add(
                new Network.Registration<>(
                        ElevatorCabinActionPayload.TYPE,
                        ElevatorCabinActionPayload.STREAM_CODEC,
                        ElevatorCabinActionPayload::handle,
                        PayloadHandlerThread.MAIN));
        Network.serverbound.add(
                new Network.Registration<>(
                        ElevatorFloorActionPayload.TYPE,
                        ElevatorFloorActionPayload.STREAM_CODEC,
                        ElevatorFloorActionPayload::handle,
                        PayloadHandlerThread.MAIN));
        Network.serverbound.add(
                new Network.Registration<>(
                        ElevatorRadioActionPayload.TYPE,
                        ElevatorRadioActionPayload.STREAM_CODEC,
                        ElevatorRadioActionPayload::handle,
                        PayloadHandlerThread.MAIN));
        Network.clientbound.add(
                new Network.Registration<>(
                        ElevatorStatePayload.TYPE,
                        ElevatorStatePayload.STREAM_CODEC,
                        ElevatorStatePayload::handle,
                        PayloadHandlerThread.MAIN));
        Network.clientbound.add(
                new Network.Registration<>(
                        ElevatorButtonFeedbackPayload.TYPE,
                        ElevatorButtonFeedbackPayload.STREAM_CODEC,
                        ElevatorButtonFeedbackPayload::handle,
                        PayloadHandlerThread.MAIN));
        final BiConsumer<Entity, ServerPlayer> callback =
                (entity, player) -> {
                    if (entity instanceof ElevatorCabinEntity cabin)
                        ElevatorStatePayload.send(cabin, player);
                };
        NeoForge.EVENT_BUS.addListener(
                (PlayerEvent.StartTracking event) ->
                        callback.accept(event.getTarget(), (ServerPlayer) event.getEntity()));
        final Consumer<MinecraftServer> callback2 = server -> ElevatorPulleyIndex.clear();
        ServerEvents.STOPPING.add(callback2);
    }
}
