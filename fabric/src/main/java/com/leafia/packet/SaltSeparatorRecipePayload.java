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

import com.hbm.packet.ControlAuthority;
import com.hbm.packet.PayloadHandlerContext;
import com.hbm.packet.PayloadHandlerThread;
import com.hbm.packet.threading.ThreadedPayload;
import com.hbm.platform.Network;
import com.leafia.inventory.container.SaltSeparatorMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.Utf8String;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class SaltSeparatorRecipePayload extends ThreadedPayload {
    public static final Type<SaltSeparatorRecipePayload> TYPE =
            new Type<>(Identifier.parse("leafia:salt_separator_recipe"));
    public static final StreamCodec<ByteBuf, SaltSeparatorRecipePayload> STREAM_CODEC =
            streamCodec(
                    input ->
                            new SaltSeparatorRecipePayload(
                                    input.readInt(), Utf8String.read(input, Short.MAX_VALUE)));
    private final int menu;
    private final String selection;

    public SaltSeparatorRecipePayload(int menu, String selection) {
        this.menu = menu;
        this.selection = selection;
    }

    public static void register() {
        Network.serverbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        SaltSeparatorRecipePayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    public static void handle(SaltSeparatorRecipePayload payload, PayloadHandlerContext context) {
        if (context.player() instanceof ServerPlayer player
                && !player.isSpectator()
                && ControlAuthority.openMenu(player, payload.menu)
                        instanceof SaltSeparatorMenu menu)
            menu.blockEntity().selectRecipe(payload.selection);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(menu);
        Utf8String.write(output, selection, Short.MAX_VALUE);
    }

    @Override
    public Type<SaltSeparatorRecipePayload> type() {
        return TYPE;
    }
}
