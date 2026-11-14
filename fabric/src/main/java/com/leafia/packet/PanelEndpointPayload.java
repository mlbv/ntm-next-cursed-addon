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
import com.leafia.control.EditPath;
import com.leafia.control.EditorSession;
import com.leafia.control.PanelEndpoint;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelLimits;
import com.leafia.control.PanelWireBudget;
import com.leafia.inventory.container.ControlPanelMenu;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class PanelEndpointPayload extends ThreadedPayload {
    public static final Type<PanelEndpointPayload> TYPE =
            new Type<>(Identifier.parse("leafia:panel_endpoints"));
    public static final StreamCodec<ByteBuf, PanelEndpointPayload> STREAM_CODEC =
            streamCodec(PanelEndpointPayload::decode);
    private final EditorSession session;
    private final Response response;
    private final byte[] wire;

    private sealed interface Response permits Captured, Refused {}

    private record Captured(List<PanelEndpoint> endpoints, boolean imported) implements Response {}

    private record Refused(EditOutcome.Failure failure) implements Response {}

    private record Encoded(Response response, byte[] wire) {}

    public PanelEndpointPayload(EditorSession session, List<PanelEndpoint> endpoints) {
        this(session, endpoints, false);
    }

    public PanelEndpointPayload(
            EditorSession session, List<PanelEndpoint> endpoints, boolean imported) {
        this(session, new Captured(normalize(endpoints), imported));
    }

    private PanelEndpointPayload(EditorSession session, Response response) {
        this.session = session;
        var encoded = encode(session, response);
        this.response = encoded.response;
        wire = encoded.wire;
    }

    public static PanelEndpointPayload refused(EditorSession session, EditOutcome.Failure failure) {
        return new PanelEndpointPayload(session, new Refused(failure));
    }

    public boolean successful() {
        return response instanceof Captured;
    }

    private static List<PanelEndpoint> normalize(List<PanelEndpoint> endpoints) {
        if (endpoints.size() > PanelLimits.MAX_LINKS)
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    EditPath.of(EditPath.Field.LINKS),
                    "Endpoint response exceeds its link limit");
        var unique = new LinkedHashMap<BlockPos, PanelEndpoint>();
        for (var endpoint : endpoints) unique.putIfAbsent(endpoint.position(), endpoint);
        return List.copyOf(unique.values());
    }

    private static PanelEndpointPayload decode(ByteBuf input) {
        if (input.readableBytes() > PanelLimits.MAX_PAYLOAD_BYTES)
            throw new DecoderException("Endpoint response exceeds its payload limit");
        var session = EditorSession.read(input);
        var outcome = EditOutcomeCodec.STREAM_CODEC.decode(input);
        if (outcome instanceof EditOutcome.Failure failure) return refused(session, failure);
        var imported = input.readBoolean();
        var data = ByteBufCodecs.COMPOUND_TAG.decode(input).getList("endpoints").orElseThrow();
        if (data.size() > PanelLimits.MAX_LINKS)
            throw new DecoderException("Endpoint response exceeds its link limit");
        var endpoints = new ArrayList<PanelEndpoint>(data.size());
        for (var index = 0; index < data.size(); index++)
            endpoints.add(PanelEndpoint.read(data.getCompound(index).orElseThrow()));
        return new PanelEndpointPayload(session, endpoints, imported);
    }

    public static void handle(PanelEndpointPayload payload, PayloadHandlerContext context) {
        if (!(context.player().containerMenu instanceof ControlPanelMenu menu)
                || !payload.session.matches(menu)) return;
        switch (payload.response) {
            case Refused refused -> menu.endpointResult(refused.failure);
            case Captured captured -> {
                menu.endpointResult(EditOutcome.SUCCESS);
                menu.endpoints(captured.endpoints);
                if (captured.imported)
                    menu.importedLinks(
                            captured.endpoints.stream()
                                    .filter(PanelEndpoint::available)
                                    .map(PanelEndpoint::position)
                                    .toList());
            }
        }
    }

    private static Encoded encode(EditorSession session, Response response) {
        var output = Unpooled.buffer(1024, PanelLimits.MAX_PAYLOAD_BYTES);
        try {
            try {
                write(output, session, response);
            } catch (PanelFormatException invalid) {
                response = new Refused(invalid.outcome());
                output.clear();
                write(output, session, response);
            } catch (IndexOutOfBoundsException capacity) {
                response =
                        new Refused(
                                new EditOutcome.Failure(
                                        EditError.LIMIT_EXCEEDED,
                                        EditPath.of(EditPath.Field.LINKS)));
                output.clear();
                write(output, session, response);
            }
            var wire = new byte[output.readableBytes()];
            output.readBytes(wire);
            return new Encoded(response, wire);
        } finally {
            output.release();
        }
    }

    private static void write(ByteBuf output, EditorSession session, Response response) {
        session.write(output);
        switch (response) {
            case Refused refused -> EditOutcomeCodec.STREAM_CODEC.encode(output, refused.failure);
            case Captured captured -> {
                EditOutcomeCodec.STREAM_CODEC.encode(output, EditOutcome.SUCCESS);
                output.writeBoolean(captured.imported);
                var data = new CompoundTag();
                var list = new ListTag();
                for (var endpoint : captured.endpoints) list.add(endpoint.write());
                data.put("endpoints", list);
                PanelWireBudget.requireNetworkTag(
                        data, EditPath.of(EditPath.Field.LINKS), EditorSession.WIRE_BYTES + 2);
                ByteBufCodecs.COMPOUND_TAG.encode(output, data);
            }
        }
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeBytes(wire);
    }

    @Override
    public Type<PanelEndpointPayload> type() {
        return TYPE;
    }
}
