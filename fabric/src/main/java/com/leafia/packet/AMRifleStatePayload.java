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
import com.leafia.items.weapon.AMRifleLock;
import com.leafia.items.weapon.AMRifleState;
import io.netty.buffer.ByteBuf;
import java.util.function.Consumer;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;

public final class AMRifleStatePayload extends ThreadedPayload {
    public static final Type<AMRifleStatePayload> TYPE =
            new Type<>(Identifier.parse("leafia:am_rifle_state"));
    public static final StreamCodec<ByteBuf, AMRifleStatePayload> STREAM_CODEC =
            streamCodec(
                    buffer ->
                            new AMRifleStatePayload(
                                    buffer.readInt(),
                                    buffer.readInt(),
                                    buffer.readByte(),
                                    AMRifleState.STREAM_CODEC.decode(buffer),
                                    AMRifleLock.STREAM_CODEC.decode(buffer)));
    public static Consumer<AMRifleStatePayload> CLIENT =
            message -> {
                throw new IllegalStateException("AM rifle visual state handler is not initialized");
            };
    public final int entityId, inventorySlot, equipmentSlot;
    public final AMRifleState state;
    public final AMRifleLock lock;

    public AMRifleStatePayload(
            int entityId,
            int inventorySlot,
            int equipmentSlot,
            AMRifleState state,
            AMRifleLock lock) {
        if (inventorySlot < -1
                || equipmentSlot < -1
                || equipmentSlot >= EquipmentSlot.values().length
                || inventorySlot == -1 && equipmentSlot == -1
                || !state.hasSoundId())
            throw new IllegalArgumentException("Invalid AM rifle visual binding");
        this.entityId = entityId;
        this.inventorySlot = inventorySlot;
        this.equipmentSlot = equipmentSlot;
        this.state = state;
        this.lock = lock;
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        AMRifleStatePayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    private static void handle(AMRifleStatePayload message, PayloadHandlerContext context) {
        CLIENT.accept(message);
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(entityId);
        buffer.writeInt(inventorySlot);
        buffer.writeByte(equipmentSlot);
        AMRifleState.STREAM_CODEC.encode(buffer, state);
        AMRifleLock.STREAM_CODEC.encode(buffer, lock);
    }

    @Override
    public Type<AMRifleStatePayload> type() {
        return TYPE;
    }
}
