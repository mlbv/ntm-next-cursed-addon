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
import com.leafia.control.EditError;
import com.leafia.control.EditOutcome;
import com.leafia.control.EditorSession;
import com.leafia.control.NodeSystem;
import com.leafia.control.RuntimeViewTarget;
import com.leafia.control.ic10.IC10DebugSnapshot;
import com.leafia.control.nodes.NodeIC10;
import com.leafia.inventory.container.ControlPanelMenu;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

public final class PanelDebuggerRequest extends ThreadedPayload {
    public static final Type<PanelDebuggerRequest> TYPE =
            new Type<>(Identifier.parse("leafia:panel_debugger_request"));
    public static final StreamCodec<ByteBuf, PanelDebuggerRequest> STREAM_CODEC =
            streamCodec(PanelDebuggerRequest::decode);
    private final EditorSession session;
    private final UUID nodeId;

    public PanelDebuggerRequest(EditorSession session, UUID nodeId) {
        this.session = session;
        this.nodeId = nodeId;
    }

    public static void register() {
        Network.serverbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        PanelDebuggerRequest::handle,
                        PayloadHandlerThread.MAIN));
        Network.clientbound.add(
                new Network.Registration<>(
                        PanelRuntimeViewPayload.TYPE,
                        PanelRuntimeViewPayload.STREAM_CODEC,
                        PanelRuntimeViewPayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    private static PanelDebuggerRequest decode(ByteBuf input) {
        return new PanelDebuggerRequest(EditorSession.read(input), EditorSession.readUuid(input));
    }

    public static void handle(PanelDebuggerRequest payload, PayloadHandlerContext context) {
        if (!(context.player() instanceof ServerPlayer player)
                || player.isSpectator()
                || !(player.containerMenu instanceof ControlPanelMenu menu)
                || !payload.session.matches(menu)
                || !menu.stillValid(player)) return;
        var target = new RuntimeViewTarget.Debugger(payload.nodeId);
        if (payload.session.revision() != menu.blockEntity().configurationVersion()) {
            PacketWire.sendTo(
                    PanelRuntimeViewPayload.refused(
                            payload.session,
                            target,
                            new EditOutcome.Failure(EditError.STALE_SESSION, target.path())),
                    player);
            return;
        }
        NodeIC10 selected = null;
        for (var control : menu.blockEntity().panel().controls) {
            selected = find(control.sendNodeMap.values(), payload.nodeId);
            if (selected == null) selected = find(control.receiveNodeMap.values(), payload.nodeId);
            if (selected != null) break;
        }
        var response =
                selected == null
                        ? PanelRuntimeViewPayload.refused(
                                payload.session,
                                target,
                                new EditOutcome.Failure(EditError.INVALID_IDENTITY, target.path()))
                        : PanelRuntimeViewPayload.debugger(
                                payload.session,
                                payload.nodeId,
                                IC10DebugSnapshot.from(selected.program.state()));
        PacketWire.sendTo(response, player);
    }

    private static @Nullable NodeIC10 find(Iterable<NodeSystem> systems, UUID identity) {
        for (var system : systems) {
            for (var node : system.nodes)
                if (node.id().equals(identity)) return node instanceof NodeIC10 ic10 ? ic10 : null;
            var nested = find(system.subSystems.values(), identity);
            if (nested != null) return nested;
        }
        return null;
    }

    @Override
    public void toBytes(ByteBuf output) {
        session.write(output);
        EditorSession.writeUuid(output, nodeId);
    }

    @Override
    public Type<PanelDebuggerRequest> type() {
        return TYPE;
    }
}
