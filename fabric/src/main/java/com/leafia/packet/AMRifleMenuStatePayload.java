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
import com.leafia.items.weapon.AMRifleState;
import io.netty.buffer.ByteBuf;
import java.util.function.Consumer;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class AMRifleMenuStatePayload extends ThreadedPayload {
    public static final Type<AMRifleMenuStatePayload> TYPE =
            new Type<>(Identifier.parse("leafia:am_rifle_menu_state"));
    public static final StreamCodec<ByteBuf, AMRifleMenuStatePayload> STREAM_CODEC =
            streamCodec(
                    buffer ->
                            new AMRifleMenuStatePayload(
                                    buffer.readInt(),
                                    buffer.readInt(),
                                    AMRifleState.STREAM_CODEC.decode(buffer)));
    public static Consumer<AMRifleMenuStatePayload> CLIENT =
            message -> {
                throw new IllegalStateException("AM rifle menu state handler is not initialized");
            };
    public final int menuId, slotIndex;
    public final AMRifleState state;

    public AMRifleMenuStatePayload(int menuId, int slotIndex, AMRifleState state) {
        if (menuId < 0 || slotIndex < -1 || !state.hasSoundId())
            throw new IllegalArgumentException("Invalid AM rifle menu binding");
        this.menuId = menuId;
        this.slotIndex = slotIndex;
        this.state = state.frozen();
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        AMRifleMenuStatePayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    private static void handle(AMRifleMenuStatePayload message, PayloadHandlerContext context) {
        CLIENT.accept(message);
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(menuId);
        buffer.writeInt(slotIndex);
        AMRifleState.STREAM_CODEC.encode(buffer, state);
    }

    @Override
    public Type<AMRifleMenuStatePayload> type() {
        return TYPE;
    }
}
