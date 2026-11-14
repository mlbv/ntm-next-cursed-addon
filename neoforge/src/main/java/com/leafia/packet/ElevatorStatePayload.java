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
import com.leafia.blockentity.machine.elevator.ElevatorCabinData;
import com.leafia.entity.logic.ElevatorCabinEntity;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class ElevatorStatePayload extends ThreadedPayload {
    public static final Type<ElevatorStatePayload> TYPE =
            new Type<>(Identifier.parse("leafia:elevator_state"));
    public static final StreamCodec<ByteBuf, ElevatorStatePayload> STREAM_CODEC =
            streamCodec(ElevatorStatePayload::decode);
    public static BiConsumer<ElevatorStatePayload, PayloadHandlerContext> CLIENT =
            (payload, context) -> {
                throw new IllegalStateException("Elevator state client handler is not installed");
            };
    public final int entity;
    public final UUID owner;
    public final long revision;
    public final List<ElevatorButton> buttons;
    public final List<ElevatorCabinData.FloorDisplay> displays;
    public final List<Integer> requested;

    public ElevatorStatePayload(ElevatorCabinEntity cabin) {
        entity = cabin.getId();
        owner = cabin.getUUID();
        revision = cabin.configurationRevision();
        buttons = List.copyOf(cabin.buttons());
        displays = cabin.displayEntries();
        requested = List.copyOf(cabin.controller.requests);
    }

    private ElevatorStatePayload(
            int entity,
            UUID owner,
            long revision,
            List<ElevatorButton> buttons,
            List<ElevatorCabinData.FloorDisplay> displays,
            List<Integer> requested) {
        this.entity = entity;
        this.owner = owner;
        this.revision = revision;
        this.buttons = List.copyOf(buttons);
        this.displays = List.copyOf(displays);
        this.requested = List.copyOf(requested);
    }

    public static void send(ElevatorCabinEntity cabin) {
        PacketWire.sendToAllTracking(new ElevatorStatePayload(cabin), cabin);
    }

    public static void send(ElevatorCabinEntity cabin, ServerPlayer player) {
        PacketWire.sendTo(new ElevatorStatePayload(cabin), player);
    }

    private static int count(ByteBuf input, int minimumBytes) {
        int count = input.readInt();
        if (count < 0 || count > input.readableBytes() / minimumBytes)
            throw new IllegalArgumentException("Invalid elevator state count " + count);
        return count;
    }

    private static ElevatorStatePayload decode(ByteBuf input) {
        int entity = input.readInt();
        UUID owner = new UUID(input.readLong(), input.readLong());
        long revision = input.readLong();
        int count = count(input, 8);
        var buttons = new ArrayList<ElevatorButton>(count);
        for (int index = 0; index < count; index++) {
            int kind = input.readUnsignedByte();
            if (kind >= ElevatorButton.Kind.values().length)
                throw new IllegalArgumentException("Invalid elevator button kind");
            int floor = input.readInt(), x = input.readByte(), y = input.readByte();
            buttons.add(
                    new ElevatorButton(
                            ElevatorButton.Kind.values()[kind],
                            floor,
                            ByteBufCodecs.STRING_UTF8.decode(input),
                            x,
                            y));
        }
        count = count(input, 5);
        var displays = new ArrayList<ElevatorCabinData.FloorDisplay>(count);
        for (int index = 0; index < count; index++)
            displays.add(
                    new ElevatorCabinData.FloorDisplay(
                            input.readInt(), ByteBufCodecs.STRING_UTF8.decode(input)));
        count = count(input, 4);
        var requested = new ArrayList<Integer>(count);
        for (int index = 0; index < count; index++) requested.add(input.readInt());
        return new ElevatorStatePayload(entity, owner, revision, buttons, displays, requested);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(entity);
        output.writeLong(owner.getMostSignificantBits());
        output.writeLong(owner.getLeastSignificantBits());
        output.writeLong(revision);
        output.writeInt(buttons.size());
        for (var button : buttons) {
            output.writeByte(button.kind().ordinal());
            output.writeInt(button.floor());
            output.writeByte(button.x());
            output.writeByte(button.y());
            ByteBufCodecs.STRING_UTF8.encode(output, button.label());
        }
        output.writeInt(displays.size());
        for (var display : displays) {
            output.writeInt(display.floor());
            ByteBufCodecs.STRING_UTF8.encode(output, display.value());
        }
        output.writeInt(requested.size());
        for (int floor : requested) output.writeInt(floor);
    }

    public static void handle(ElevatorStatePayload payload, PayloadHandlerContext context) {
        CLIENT.accept(payload, context);
    }

    @Override
    public Type<ElevatorStatePayload> type() {
        return TYPE;
    }
}
