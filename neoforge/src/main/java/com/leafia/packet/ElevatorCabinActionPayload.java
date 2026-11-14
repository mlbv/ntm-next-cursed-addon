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
import com.leafia.blockentity.machine.elevator.ElevatorButton;
import com.leafia.entity.logic.ElevatorCabinEntity;
import com.leafia.inventory.container.ElevatorCabinMenu;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class ElevatorCabinActionPayload extends ThreadedPayload {
    public sealed interface Action permits Move, Add, Remove, Floor, Display, Label {}

    public record Move(int index, int x, int y) implements Action {}

    public record Add(ElevatorButton.Kind kind) implements Action {}

    public record Remove(int index) implements Action {}

    public record Floor(int index, int floor) implements Action {}

    public record Display(int index, String text) implements Action {}

    public record Label(int index, String text) implements Action {}

    public static final Type<ElevatorCabinActionPayload> TYPE =
            new Type<>(Identifier.parse("leafia:elevator_cabin_action"));
    public static final StreamCodec<ByteBuf, ElevatorCabinActionPayload> STREAM_CODEC =
            streamCodec(ElevatorCabinActionPayload::decode);
    private final int menu;
    private final UUID owner;
    private final long revision;
    private final Action action;

    public ElevatorCabinActionPayload(int menu, UUID owner, long revision, Action action) {
        this.menu = menu;
        this.owner = owner;
        this.revision = revision;
        this.action = action;
    }

    private static ElevatorCabinActionPayload decode(ByteBuf input) {
        int menu = input.readInt();
        UUID owner = new UUID(input.readLong(), input.readLong());
        long revision = input.readLong();
        Action action =
                switch (input.readUnsignedByte()) {
                    case 0 -> new Move(input.readInt(), input.readByte(), input.readByte());
                    case 1 -> {
                        int kind = input.readUnsignedByte();
                        if (kind >= ElevatorButton.Kind.values().length)
                            throw new IllegalArgumentException("Invalid elevator button kind");
                        yield new Add(ElevatorButton.Kind.values()[kind]);
                    }
                    case 2 -> new Remove(input.readInt());
                    case 3 -> new Floor(input.readInt(), input.readInt());
                    case 4 -> new Display(input.readInt(), ByteBufCodecs.STRING_UTF8.decode(input));
                    case 5 -> new Label(input.readInt(), ByteBufCodecs.STRING_UTF8.decode(input));
                    default -> throw new IllegalArgumentException("Invalid elevator cabin action");
                };
        return new ElevatorCabinActionPayload(menu, owner, revision, action);
    }

    public static void handle(ElevatorCabinActionPayload payload, PayloadHandlerContext context) {
        if (!(context.player() instanceof ServerPlayer player)
                || player.isSpectator()
                || !(player.containerMenu instanceof ElevatorCabinMenu menu)
                || menu.containerId != payload.menu
                || !menu.stillValid(player)) return;
        var cabin = menu.cabin();
        if (!cabin.getUUID().equals(payload.owner)
                || cabin.configurationRevision() != payload.revision) return;
        apply(cabin, payload.action);
    }

    public static boolean apply(ElevatorCabinEntity cabin, Action action) {
        var buttons = cabin.buttons();
        if (action instanceof Add add) {
            buttons.add(ElevatorButton.added(add.kind()));
            cabin.buttonsChanged();
            return true;
        }
        int index =
                switch (action) {
                    case Move move -> move.index();
                    case Remove remove -> remove.index();
                    case Floor floor -> floor.index();
                    case Display display -> display.index();
                    case Label label -> label.index();
                    case Add ignored -> throw new AssertionError();
                };
        if (index < 0 || index >= buttons.size()) return false;
        var button = buttons.get(index);
        switch (action) {
            case Move move -> {
                if (move.x() < Byte.MIN_VALUE
                        || move.x() > Byte.MAX_VALUE
                        || move.y() < Byte.MIN_VALUE
                        || move.y() > Byte.MAX_VALUE) return false;
                buttons.set(index, button.moved(move.x(), move.y()));
            }
            case Remove ignored -> buttons.remove(index);
            case Floor floor -> {
                if (button.kind() != ElevatorButton.Kind.FLOOR) return false;
                buttons.set(index, button.withFloor(floor.floor()));
            }
            case Display display -> {
                if (button.kind() != ElevatorButton.Kind.FLOOR) return false;
                cabin.display(button.floor(), display.text());
                return true;
            }
            case Label label -> {
                if (button.kind() != ElevatorButton.Kind.FLOOR) return false;
                buttons.set(index, button.withLabel(label.text()));
            }
            case Add ignored -> throw new AssertionError();
        }
        cabin.buttonsChanged();
        return true;
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(menu);
        output.writeLong(owner.getMostSignificantBits());
        output.writeLong(owner.getLeastSignificantBits());
        output.writeLong(revision);
        switch (action) {
            case Move move -> {
                output.writeByte(0);
                output.writeInt(move.index());
                output.writeByte(move.x());
                output.writeByte(move.y());
            }
            case Add add -> {
                output.writeByte(1);
                output.writeByte(add.kind().ordinal());
            }
            case Remove remove -> {
                output.writeByte(2);
                output.writeInt(remove.index());
            }
            case Floor floor -> {
                output.writeByte(3);
                output.writeInt(floor.index());
                output.writeInt(floor.floor());
            }
            case Display display -> {
                output.writeByte(4);
                output.writeInt(display.index());
                ByteBufCodecs.STRING_UTF8.encode(output, display.text());
            }
            case Label label -> {
                output.writeByte(5);
                output.writeInt(label.index());
                ByteBufCodecs.STRING_UTF8.encode(output, label.text());
            }
        }
    }

    @Override
    public Type<ElevatorCabinActionPayload> type() {
        return TYPE;
    }
}
