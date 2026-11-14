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

import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.items.ModDataComponents;
import com.hbm.items.tool.MultiDetonatorItem;
import com.hbm.packet.PacketWire;
import com.hbm.packet.PayloadHandlerContext;
import com.hbm.packet.PayloadHandlerThread;
import com.hbm.packet.threading.ThreadedPayload;
import com.hbm.platform.Network;
import com.leafia.control.ControlEventSystem;
import com.leafia.control.EditError;
import com.leafia.control.EditOutcome;
import com.leafia.control.EditPath;
import com.leafia.control.EditorSession;
import com.leafia.control.PanelEndpoint;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelLimits;
import com.leafia.inventory.container.ControlPanelMenu;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class PanelEndpointRequest extends ThreadedPayload {
    public static final Type<PanelEndpointRequest> TYPE =
            new Type<>(Identifier.parse("leafia:panel_endpoints_request"));
    public static final StreamCodec<ByteBuf, PanelEndpointRequest> STREAM_CODEC =
            streamCodec(PanelEndpointRequest::decode);

    public enum Mode {
        QUERY(0),
        IMPORT(1),
        RETURN_SCRATCH(2);
        private final int wireId;

        Mode(int wireId) {
            this.wireId = wireId;
        }

        private static Mode decode(int wireId) {
            return switch (wireId) {
                case 0 -> QUERY;
                case 1 -> IMPORT;
                case 2 -> RETURN_SCRATCH;
                default -> throw new DecoderException("Invalid panel endpoint request mode");
            };
        }
    }

    private final EditorSession session;
    private final Mode mode;
    private final List<BlockPos> positions;

    public PanelEndpointRequest(EditorSession session, List<BlockPos> positions) {
        this(session, positions, Mode.QUERY);
    }

    public PanelEndpointRequest(EditorSession session, Mode mode) {
        this(session, List.of(), mode);
    }

    private PanelEndpointRequest(EditorSession session, List<BlockPos> positions, Mode mode) {
        if (positions.size() > PanelLimits.MAX_LINKS)
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    EditPath.of(EditPath.Field.LINKS),
                    "Endpoint request exceeds its link limit");
        if (mode != Mode.QUERY && !positions.isEmpty())
            throw new IllegalArgumentException("Only endpoint queries carry positions");
        var unique = new LinkedHashSet<BlockPos>();
        for (var position : positions) unique.add(position.immutable());
        this.session = session;
        this.positions = List.copyOf(unique);
        this.mode = mode;
    }

    public static void register() {
        Network.serverbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        PanelEndpointRequest::handle,
                        PayloadHandlerThread.MAIN));
        Network.clientbound.add(
                new Network.Registration<>(
                        PanelEndpointPayload.TYPE,
                        PanelEndpointPayload.STREAM_CODEC,
                        PanelEndpointPayload::handle,
                        PayloadHandlerThread.MAIN));
        PanelDebuggerRequest.register();
    }

    private static PanelEndpointRequest decode(ByteBuf input) {
        var session = EditorSession.read(input);
        var mode = Mode.decode(input.readUnsignedByte());
        var count = input.readInt();
        if (count < 0
                || count > PanelLimits.MAX_LINKS
                || count > input.readableBytes() / Long.BYTES)
            throw new DecoderException("Endpoint request exceeds its bounded position framing");
        if (mode != Mode.QUERY && count != 0)
            throw new DecoderException("Only endpoint queries carry positions");
        var positions = new ArrayList<BlockPos>(count);
        for (var index = 0; index < count; index++)
            positions.add(BlockPos.STREAM_CODEC.decode(input));
        return new PanelEndpointRequest(session, positions, mode);
    }

    public static void handle(PanelEndpointRequest payload, PayloadHandlerContext context) {
        if (!(context.player() instanceof ServerPlayer player)
                || player.isSpectator()
                || !(player.containerMenu instanceof ControlPanelMenu menu)
                || !payload.session.matches(menu)
                || !menu.stillValid(player)) return;
        if (payload.session.revision() != menu.blockEntity().configurationVersion()) {
            PacketWire.sendTo(
                    PanelEndpointPayload.refused(
                            payload.session,
                            new EditOutcome.Failure(
                                    EditError.STALE_SESSION, EditPath.of(EditPath.Field.LINKS))),
                    player);
            return;
        }
        if (payload.mode == Mode.RETURN_SCRATCH) {
            menu.returnScratch();
            return;
        }
        var positions = payload.positions;
        if (payload.mode == Mode.IMPORT) {
            var stack = menu.scratch.getItem(0);
            if (!(stack.getItem() instanceof MultiDetonatorItem)) {
                PacketWire.sendTo(
                        PanelEndpointPayload.refused(
                                payload.session,
                                new EditOutcome.Failure(
                                        EditError.INVALID_VALUE,
                                        EditPath.of(EditPath.Field.LINKS))),
                        player);
                return;
            }
            List<Long> stored =
                    stack.getOrDefault(ModDataComponents.DETONATOR_POS_LIST.get(), List.of());
            if (stored.size() > PanelLimits.MAX_LINKS) {
                PacketWire.sendTo(
                        PanelEndpointPayload.refused(
                                payload.session,
                                new EditOutcome.Failure(
                                        EditError.LIMIT_EXCEEDED,
                                        EditPath.of(EditPath.Field.LINKS))),
                        player);
                return;
            }
            positions =
                    stored.stream()
                            .map(BlockPos::of)
                            .distinct()
                            .map(
                                    position -> {
                                        var core =
                                                MultiblockSurface.indexedCorePacked(
                                                        player.level(),
                                                        position.getX(),
                                                        position.getY(),
                                                        position.getZ());
                                        return MultiblockSurface.hasCore(core)
                                                ? BlockPos.of(core)
                                                : position;
                                    })
                            .distinct()
                            .toList();
        }
        var bus = ControlEventSystem.get(player.level());
        var endpoints =
                positions.stream()
                        .map(
                                position ->
                                        PanelEndpoint.capture(
                                                position, bus.getControllable(position)))
                        .toList();
        var response =
                new PanelEndpointPayload(payload.session, endpoints, payload.mode == Mode.IMPORT);
        if (payload.mode == Mode.IMPORT && response.successful()) menu.returnScratch();
        PacketWire.sendTo(response, player);
    }

    @Override
    public void toBytes(ByteBuf output) {
        session.write(output);
        output.writeByte(mode.wireId);
        output.writeInt(positions.size());
        positions.forEach(position -> BlockPos.STREAM_CODEC.encode(output, position));
    }

    @Override
    public Type<PanelEndpointRequest> type() {
        return TYPE;
    }
}
