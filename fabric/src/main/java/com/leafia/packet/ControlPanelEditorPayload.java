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
import com.leafia.control.EditPath;
import com.leafia.control.EditorSession;
import com.leafia.control.PanelEditTransaction;
import com.leafia.control.PanelLimits;
import com.leafia.control.PanelWireBudget;
import com.leafia.inventory.container.ControlPanelMenu;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class ControlPanelEditorPayload extends ThreadedPayload {
    public static final Type<ControlPanelEditorPayload> TYPE =
            new Type<>(Identifier.parse("leafia:panel_editor"));
    public static final StreamCodec<ByteBuf, ControlPanelEditorPayload> STREAM_CODEC =
            streamCodec(ControlPanelEditorPayload::decode);
    private final EditorSession session;
    private final PanelEditTransaction.Document definition;
    private final byte[] wire;

    public ControlPanelEditorPayload(
            EditorSession session, PanelEditTransaction.Document definition) {
        this.session = session;
        this.definition = definition;
        var tag = definition.encode();
        PanelWireBudget.requireNetworkTag(
                tag, EditPath.of(EditPath.Field.DOCUMENT), EditorSession.WIRE_BYTES);
        var output = Unpooled.buffer(1024, PanelLimits.MAX_PAYLOAD_BYTES);
        try {
            session.write(output);
            ByteBufCodecs.COMPOUND_TAG.encode(output, tag);
            wire = new byte[output.readableBytes()];
            output.readBytes(wire);
        } finally {
            output.release();
        }
    }

    private static ControlPanelEditorPayload decode(ByteBuf input) {
        if (input.readableBytes() > PanelLimits.MAX_PAYLOAD_BYTES)
            throw new DecoderException("Editor definition exceeds its payload limit");
        return new ControlPanelEditorPayload(
                EditorSession.read(input),
                PanelEditTransaction.decode(ByteBufCodecs.COMPOUND_TAG.decode(input)));
    }

    public static void handle(ControlPanelEditorPayload payload, PayloadHandlerContext context) {
        if (context.player().containerMenu instanceof ControlPanelMenu menu
                && payload.session.matchesIdentity(menu))
            menu.initializeEditor(payload.session, payload.definition);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeBytes(wire);
    }

    @Override
    public Type<ControlPanelEditorPayload> type() {
        return TYPE;
    }
}
