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
import com.hbm.packet.threading.ThreadedPayload;
import com.leafia.blockentity.machine.elevator.ElevatorButton;
import com.leafia.entity.logic.ElevatorCabinEntity;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class ElevatorButtonFeedbackPayload extends ThreadedPayload {
    public static final Type<ElevatorButtonFeedbackPayload> TYPE =
            new Type<>(Identifier.parse("leafia:elevator_button_feedback"));
    public static final StreamCodec<ByteBuf, ElevatorButtonFeedbackPayload> STREAM_CODEC =
            streamCodec(ElevatorButtonFeedbackPayload::decode);
    public static BiConsumer<ElevatorButtonFeedbackPayload, PayloadHandlerContext> CLIENT =
            (payload, context) -> {
                throw new IllegalStateException(
                        "Elevator button feedback client handler is not installed");
            };
    public final int entity, floor;
    public final UUID owner;
    public final ElevatorButton.Kind kind;

    private ElevatorButtonFeedbackPayload(
            int entity, UUID owner, ElevatorButton.Kind kind, int floor) {
        this.entity = entity;
        this.owner = owner;
        this.kind = kind;
        this.floor = floor;
    }

    private static ElevatorButtonFeedbackPayload decode(ByteBuf input) {
        int entity = input.readInt();
        UUID owner = new UUID(input.readLong(), input.readLong());
        int kind = input.readUnsignedByte();
        if (kind >= ElevatorButton.Kind.values().length)
            throw new IllegalArgumentException("Invalid elevator feedback kind");
        return new ElevatorButtonFeedbackPayload(
                entity, owner, ElevatorButton.Kind.values()[kind], input.readInt());
    }

    public static void send(ElevatorCabinEntity cabin, ElevatorButton button) {
        PacketWire.sendToAllTracking(
                new ElevatorButtonFeedbackPayload(
                        cabin.getId(), cabin.getUUID(), button.kind(), button.floor()),
                cabin);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(entity);
        output.writeLong(owner.getMostSignificantBits());
        output.writeLong(owner.getLeastSignificantBits());
        output.writeByte(kind.ordinal());
        output.writeInt(floor);
    }

    public static void handle(
            ElevatorButtonFeedbackPayload payload, PayloadHandlerContext context) {
        CLIENT.accept(payload, context);
    }

    @Override
    public Type<ElevatorButtonFeedbackPayload> type() {
        return TYPE;
    }
}
