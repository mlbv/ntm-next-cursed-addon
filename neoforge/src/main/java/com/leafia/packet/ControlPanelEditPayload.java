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
import com.hbm.packet.PayloadHandlerThread;
import com.hbm.packet.threading.ThreadedPayload;
import com.hbm.platform.Network;
import com.leafia.control.ControlPanel;
import com.leafia.control.EditError;
import com.leafia.control.EditOutcome;
import com.leafia.control.EditPath;
import com.leafia.control.EditorSession;
import com.leafia.control.PanelEditEnvelope;
import com.leafia.control.PanelEditMerge;
import com.leafia.control.PanelEditTransaction;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelLimits;
import com.leafia.control.PanelWireBudget;
import com.leafia.control.VariableEdit;
import com.leafia.control.VariableEditsCodec;
import com.leafia.control.types.DataValueFormatException;
import com.leafia.inventory.container.ControlPanelMenu;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

public final class ControlPanelEditPayload extends ThreadedPayload {
    public static final Type<ControlPanelEditPayload> TYPE =
            new Type<>(Identifier.parse("leafia:panel_edit"));
    public static final StreamCodec<ByteBuf, ControlPanelEditPayload> STREAM_CODEC =
            streamCodec(ControlPanelEditPayload::decode);
    private final EditorSession authority;
    private final EditRequest edited;

    private sealed interface EditRequest permits Accepted, Rejected {}

    private record Accepted(
            PanelEditTransaction.Document document, List<VariableEdit> variables, byte[] wire)
            implements EditRequest {}

    private record Rejected(EditOutcome.Failure failure) implements EditRequest {}

    public ControlPanelEditPayload(
            BlockPos position,
            int menu,
            UUID session,
            long revision,
            PanelEditTransaction.Document definition,
            List<VariableEdit> variables) {
        this(new EditorSession(menu, session, position, revision), definition, variables);
    }

    public ControlPanelEditPayload(
            EditorSession authority,
            PanelEditTransaction.Document definition,
            List<VariableEdit> variables) {
        this(authority, encodeRequest(authority, definition, variables));
    }

    private ControlPanelEditPayload(EditorSession authority, EditRequest edited) {
        this.authority = authority;
        this.edited = edited;
    }

    public static void register() {
        Network.serverbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        ControlPanelEditPayload::handle,
                        PayloadHandlerThread.MAIN));
        Network.clientbound.add(
                new Network.Registration<>(
                        ControlPanelEditorPayload.TYPE,
                        ControlPanelEditorPayload.STREAM_CODEC,
                        ControlPanelEditorPayload::handle,
                        PayloadHandlerThread.MAIN));
        Network.clientbound.add(
                new Network.Registration<>(
                        ControlPanelEditResultPayload.TYPE,
                        ControlPanelEditResultPayload.STREAM_CODEC,
                        ControlPanelEditResultPayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    private static ControlPanelEditPayload decode(ByteBuf input) {
        if (input.readableBytes() > PanelLimits.MAX_PAYLOAD_BYTES)
            throw new DecoderException("Panel edit exceeds its payload limit");
        var start = input.readerIndex();
        var authority = EditorSession.read(input);
        var tag = ByteBufCodecs.COMPOUND_TAG.decode(input);
        EditRequest request;
        try {
            if (!tag.keySet().equals(Set.of("definition", "variables")))
                throw new PanelFormatException("Invalid editor transaction envelope");
            var definition =
                    PanelEditTransaction.decode(
                            tag.getCompound("definition")
                                    .orElseThrow(
                                            () ->
                                                    new PanelFormatException(
                                                            "Missing editor definition")));
            var variables =
                    VariableEditsCodec.decode(
                            tag.getCompound("variables")
                                    .orElseThrow(
                                            () ->
                                                    new PanelFormatException(
                                                            "Missing variable operations")));
            var wire = new byte[input.readerIndex() - start];
            input.getBytes(start, wire);
            request = new Accepted(definition, variables, wire);
        } catch (PanelFormatException invalid) {
            request = new Rejected(invalid.outcome());
        } catch (DataValueFormatException invalid) {
            request = invalidValue();
        }
        return new ControlPanelEditPayload(authority, request);
    }

    private static EditRequest encodeRequest(
            EditorSession authority,
            PanelEditTransaction.Document definition,
            List<VariableEdit> variables) {
        try {
            PanelEditTransaction.requireCanonicalPrototypes(definition);
            var operations = VariableEditsCodec.lastIntent(variables);
            var serialized = PanelEditEnvelope.create(definition.encode(), operations);
            var encoded = Unpooled.buffer(1024, PanelLimits.MAX_PAYLOAD_BYTES);
            try {
                authority.write(encoded);
                PanelWireBudget.requireNetworkTag(
                        serialized, EditPath.of(EditPath.Field.DOCUMENT), encoded.writerIndex());
                try {
                    ByteBufCodecs.COMPOUND_TAG.encode(encoded, serialized);
                } catch (IndexOutOfBoundsException capacity) {
                    return new Rejected(
                            new EditOutcome.Failure(
                                    EditError.LIMIT_EXCEEDED,
                                    EditPath.of(EditPath.Field.DOCUMENT)));
                }
                var bytes = new byte[encoded.readableBytes()];
                encoded.readBytes(bytes);
                return new Accepted(definition, operations, bytes);
            } finally {
                encoded.release();
            }
        } catch (PanelFormatException invalid) {
            return new Rejected(invalid.outcome());
        } catch (DataValueFormatException invalid) {
            return invalidValue();
        }
    }

    private static Rejected invalidValue() {
        return new Rejected(new EditOutcome.Failure(EditError.INVALID_VALUE, EditPath.ROOT));
    }

    public EditOutcome.@Nullable Failure validationFailure() {
        return edited instanceof Rejected rejected ? rejected.failure : null;
    }

    public static void handle(ControlPanelEditPayload payload, PayloadHandlerContext context) {
        if (!(context.player() instanceof ServerPlayer player)
                || player.isSpectator()
                || !(player.containerMenu instanceof ControlPanelMenu menu)
                || !payload.authority.matchesIdentity(menu)
                || !menu.stillValid(player)) return;
        var host = menu.blockEntity();
        if (menu.applied()) {
            reply(player, menu, EditOutcome.SUCCESS);
            return;
        }
        if (payload.authority.revision() != menu.revision()
                || payload.authority.revision() != host.configurationVersion()) {
            reply(player, menu, new EditOutcome.Failure(EditError.STALE_SESSION, EditPath.ROOT));
            return;
        }
        if (!(payload.edited instanceof Accepted accepted)) {
            reply(player, menu, ((Rejected) payload.edited).failure);
            return;
        }
        ControlPanel replacement;
        try {
            replacement =
                    PanelEditMerge.prepare(
                            menu.original(), accepted.document, accepted.variables, host.panel());
        } catch (PanelFormatException invalid) {
            reply(player, menu, invalid.outcome());
            return;
        } catch (DataValueFormatException invalid) {
            reply(player, menu, invalidValue().failure);
            return;
        }
        host.replacePanel(replacement);
        menu.applied(true);
        reply(player, menu, EditOutcome.SUCCESS);
    }

    private static void reply(ServerPlayer player, ControlPanelMenu menu, EditOutcome outcome) {
        PacketWire.sendTo(
                new ControlPanelEditResultPayload(menu.containerId, menu.sessionId(), outcome),
                player);
    }

    @Override
    public void toBytes(ByteBuf output) {
        if (edited instanceof Accepted accepted) output.writeBytes(accepted.wire);
        else {
            var failure = ((Rejected) edited).failure;
            throw new PanelFormatException(
                    failure.error(), failure.path(), "Cannot encode a refused panel edit");
        }
    }

    @Override
    public Type<ControlPanelEditPayload> type() {
        return TYPE;
    }
}
