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
import com.leafia.control.EditOutcome;
import com.leafia.control.EditOutcomeCodec;
import com.leafia.control.EditorSession;
import com.leafia.inventory.container.ControlPanelMenu;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class ControlPanelEditResultPayload extends ThreadedPayload {
    public static final Type<ControlPanelEditResultPayload> TYPE =
            new Type<>(Identifier.parse("leafia:panel_edit_result"));
    public static final StreamCodec<ByteBuf, ControlPanelEditResultPayload> STREAM_CODEC =
            streamCodec(ControlPanelEditResultPayload::decode);
    private final int menu;
    private final UUID session;
    private final EditOutcome result;

    public ControlPanelEditResultPayload(int menu, UUID session, EditOutcome result) {
        this.menu = menu;
        this.session = session;
        this.result = result;
    }

    private static ControlPanelEditResultPayload decode(ByteBuf input) {
        var menu = input.readInt();
        return new ControlPanelEditResultPayload(
                menu, EditorSession.readUuid(input), EditOutcomeCodec.STREAM_CODEC.decode(input));
    }

    public static void handle(
            ControlPanelEditResultPayload payload, PayloadHandlerContext context) {
        if (context.player().containerMenu instanceof ControlPanelMenu menu
                && menu.containerId == payload.menu
                && menu.sessionId().equals(payload.session)) menu.acknowledge(payload.result);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(menu);
        EditorSession.writeUuid(output, session);
        EditOutcomeCodec.STREAM_CODEC.encode(output, result);
    }

    @Override
    public Type<ControlPanelEditResultPayload> type() {
        return TYPE;
    }
}
