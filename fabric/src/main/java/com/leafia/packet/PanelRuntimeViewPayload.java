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
import com.leafia.control.EditError;
import com.leafia.control.EditOutcome;
import com.leafia.control.EditOutcomeCodec;
import com.leafia.control.EditorSession;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelLimits;
import com.leafia.control.PanelWireBudget;
import com.leafia.control.RuntimeVariableSnapshot;
import com.leafia.control.RuntimeViewTarget;
import com.leafia.control.ic10.IC10DebugSnapshot;
import com.leafia.inventory.container.ControlPanelMenu;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class PanelRuntimeViewPayload extends ThreadedPayload {
    public static final Type<PanelRuntimeViewPayload> TYPE =
            new Type<>(Identifier.parse("leafia:panel_runtime_view"));
    public static final StreamCodec<ByteBuf, PanelRuntimeViewPayload> STREAM_CODEC =
            streamCodec(PanelRuntimeViewPayload::decode);
    private final EditorSession session;
    private final RuntimeViewTarget target;
    private final Content content;
    private final byte[] wire;

    private sealed interface Content permits Variables, Debugger, Refused {}

    private record Variables(RuntimeVariableSnapshot value) implements Content {}

    private record Debugger(IC10DebugSnapshot value) implements Content {}

    private record Refused(EditOutcome.Failure failure) implements Content {}

    private PanelRuntimeViewPayload(
            EditorSession session, RuntimeViewTarget target, Content content) {
        this.session = session;
        this.target = target;
        var output = Unpooled.buffer(1024, PanelLimits.MAX_PAYLOAD_BYTES);
        try {
            try {
                write(output, session, target, content);
            } catch (PanelFormatException invalid) {
                content = new Refused(invalid.outcome());
                output.clear();
                write(output, session, target, content);
            } catch (IndexOutOfBoundsException capacity) {
                content =
                        new Refused(
                                new EditOutcome.Failure(EditError.LIMIT_EXCEEDED, target.path()));
                output.clear();
                write(output, session, target, content);
            }
            this.content = content;
            wire = new byte[output.readableBytes()];
            output.readBytes(wire);
        } finally {
            output.release();
        }
    }

    public static PanelRuntimeViewPayload variables(
            EditorSession session, RuntimeVariableSnapshot value) {
        return new PanelRuntimeViewPayload(
                session, RuntimeViewTarget.Variables.INSTANCE, new Variables(value));
    }

    public static PanelRuntimeViewPayload debugger(
            EditorSession session, UUID nodeId, IC10DebugSnapshot value) {
        return new PanelRuntimeViewPayload(
                session, new RuntimeViewTarget.Debugger(nodeId), new Debugger(value));
    }

    public static PanelRuntimeViewPayload refused(
            EditorSession session, RuntimeViewTarget target, EditOutcome.Failure failure) {
        return new PanelRuntimeViewPayload(session, target, new Refused(failure));
    }

    public EditOutcome outcome() {
        return content instanceof Refused refused ? refused.failure : EditOutcome.SUCCESS;
    }

    private static PanelRuntimeViewPayload decode(ByteBuf input) {
        if (input.readableBytes() > PanelLimits.MAX_PAYLOAD_BYTES)
            throw new DecoderException("Panel runtime view exceeds its payload limit");
        var session = EditorSession.read(input);
        var target = RuntimeViewTarget.read(input);
        var outcome = EditOutcomeCodec.STREAM_CODEC.decode(input);
        if (outcome instanceof EditOutcome.Failure failure)
            return refused(session, target, failure);
        var tag = ByteBufCodecs.COMPOUND_TAG.decode(input);
        return switch (target) {
            case RuntimeViewTarget.Variables _ ->
                    variables(session, RuntimeVariableSnapshot.decode(tag));
            case RuntimeViewTarget.Debugger debugger ->
                    debugger(session, debugger.nodeId(), IC10DebugSnapshot.decode(tag));
        };
    }

    public static void handle(PanelRuntimeViewPayload payload, PayloadHandlerContext context) {
        if (!(context.player().containerMenu instanceof ControlPanelMenu menu)
                || !payload.session.matchesIdentity(menu)) return;
        switch (payload.content) {
            case Variables variables ->
                    menu.receiveRuntimeVariables(payload.session, variables.value);
            case Debugger debugger -> {
                if (payload.session.matches(menu))
                    menu.receiveDebugger(
                            ((RuntimeViewTarget.Debugger) payload.target).nodeId(), debugger.value);
            }
            case Refused refused ->
                    menu.refuseRuntimeView(payload.session, payload.target, refused.failure);
        }
    }

    private static void write(
            ByteBuf output, EditorSession session, RuntimeViewTarget target, Content content) {
        session.write(output);
        target.write(output);
        if (content instanceof Refused refused) {
            EditOutcomeCodec.STREAM_CODEC.encode(output, refused.failure);
            return;
        }
        EditOutcomeCodec.STREAM_CODEC.encode(output, EditOutcome.SUCCESS);
        CompoundTag tag =
                switch (content) {
                    case Variables variables -> variables.value.encode();
                    case Debugger debugger -> debugger.value.encode();
                    case Refused _ ->
                            throw new IllegalStateException(
                                    "Refusal cannot have a runtime snapshot");
                };
        PanelWireBudget.requireNetworkTag(
                tag, target.path(), EditorSession.WIRE_BYTES + target.wireBytes() + 1);
        ByteBufCodecs.COMPOUND_TAG.encode(output, tag);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeBytes(wire);
    }

    @Override
    public Type<PanelRuntimeViewPayload> type() {
        return TYPE;
    }
}
