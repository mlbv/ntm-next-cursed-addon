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
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.RegexFilterBlockEntity;
import com.leafia.blockentity.machine.RegexFilterRule;
import com.leafia.inventory.container.RegexFilterMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class RegexFilterActionPayload extends ThreadedPayload {
    public enum Action {
        ADD,
        UPDATE,
        TOGGLE,
        DELETE
    }

    public static final Type<RegexFilterActionPayload> TYPE =
            new Type<>(Identifier.parse("leafia:regex_filter_action"));
    public static final StreamCodec<ByteBuf, RegexFilterActionPayload> STREAM_CODEC =
            streamCodec(RegexFilterActionPayload::decode);
    public final int menu, revision, index;
    public final BlockPos position;
    public final Action action;
    public final RegexFilterRule.Mode mode;
    public final String expression;

    public RegexFilterActionPayload(
            RegexFilterMenu menu,
            Action action,
            int index,
            RegexFilterRule.Mode mode,
            String expression) {
        this(
                menu.containerId,
                menu.blockEntity().getBlockPos(),
                menu.blockEntity().revision(),
                action,
                index,
                mode,
                expression);
    }

    public RegexFilterActionPayload(
            int menu,
            BlockPos position,
            int revision,
            Action action,
            int index,
            RegexFilterRule.Mode mode,
            String expression) {
        this.menu = menu;
        this.position = position;
        this.revision = revision;
        this.action = action;
        this.index = index;
        this.mode = mode;
        this.expression = expression;
    }

    private static RegexFilterActionPayload decode(ByteBuf input) {
        int menu = input.readInt();
        var pos = BlockPos.STREAM_CODEC.decode(input);
        int revision = input.readInt(),
                action = input.readUnsignedByte(),
                index = input.readInt(),
                mode = input.readUnsignedByte();
        if (action >= Action.values().length || mode >= RegexFilterRule.Mode.values().length)
            throw new IllegalArgumentException("Invalid regex edit action");
        return new RegexFilterActionPayload(
                menu,
                pos,
                revision,
                Action.values()[action],
                index,
                RegexFilterRule.Mode.values()[mode],
                ByteBufCodecs.stringUtf8(50).decode(input));
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(menu);
        BlockPos.STREAM_CODEC.encode(output, position);
        output.writeInt(revision);
        output.writeByte(action.ordinal());
        output.writeInt(index);
        output.writeByte(mode.ordinal());
        ByteBufCodecs.stringUtf8(50).encode(output, expression);
    }

    @Override
    public Type<RegexFilterActionPayload> type() {
        return TYPE;
    }

    public static void handle(RegexFilterActionPayload payload, PayloadHandlerContext context) {
        apply(payload, (ServerPlayer) context.player());
    }

    public static boolean apply(RegexFilterActionPayload payload, ServerPlayer player) {
        if (!(player.containerMenu instanceof RegexFilterMenu menu)
                || menu.containerId != payload.menu
                || player.isSpectator()
                || !menu.blockEntity().getBlockPos().equals(payload.position)
                || ChunkUtil.blockEntityIfLoaded(player.level(), payload.position)
                        != menu.blockEntity()
                || !menu.stillValid(player)) return false;
        var result =
                menu.blockEntity()
                        .edit(
                                payload.revision,
                                payload.action,
                                payload.index,
                                payload.mode,
                                payload.expression);
        menu.respond(result);
        menu.blockEntity().syncTo(player);
        return result == RegexFilterBlockEntity.Refusal.NONE;
    }
}
