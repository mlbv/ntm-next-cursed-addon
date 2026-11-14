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

package com.leafia.inventory.container;

import com.hbm.inventory.container.BlockEntityMenu;
import com.hbm.packet.PacketWire;
import com.hbm.platform.Platform;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.ControlPanelBlockEntity;
import com.leafia.control.ControlPanel;
import com.leafia.control.EditOutcome;
import com.leafia.control.EditorSession;
import com.leafia.control.PanelEditTransaction;
import com.leafia.control.PanelEndpoint;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelMenuOpeningData;
import com.leafia.control.RuntimeVariableSnapshot;
import com.leafia.control.RuntimeViewTarget;
import com.leafia.control.ic10.IC10DebugSnapshot;
import com.leafia.packet.ControlPanelEditorPayload;
import com.leafia.packet.PanelRuntimeViewPayload;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class ControlPanelMenu extends BlockEntityMenu<ControlPanelBlockEntity> {
    public final SimpleContainer scratch = new SimpleContainer(1);
    public boolean linkerOpen;
    private final Player player;
    private final UUID sessionId;
    private CompoundTag original;
    private PanelEditTransaction.Document definition;
    private RuntimeVariableSnapshot openingVariables;
    private long revision;
    public ControlPanel editor;
    private boolean initialized;
    private boolean sent;
    private boolean applied;
    private @Nullable EditOutcome editResult;
    private @Nullable EditOutcome endpointResult;
    private @Nullable EditOutcome variableViewResult;
    private @Nullable EditOutcome debuggerResult;
    private @Nullable UUID debuggerNode;
    private @Nullable IC10DebugSnapshot debuggerSnapshot;
    private boolean debuggerPending;
    private boolean definitionReady;
    private @Nullable PendingVariables pendingVariables;

    private record PendingVariables(EditorSession session, RuntimeVariableSnapshot snapshot) {}

    private final Map<BlockPos, PanelEndpoint> endpoints = new LinkedHashMap<>();
    private long endpointsRevision;
    private List<BlockPos> importedLinks = List.of();

    public ControlPanelMenu(int id, Inventory inventory, ControlPanelBlockEntity panel) {
        this(id, inventory, panel, UUID.randomUUID());
    }

    private ControlPanelMenu(
            int id, Inventory inventory, ControlPanelBlockEntity panel, UUID sessionId) {
        super(CursedMenus.CONTROL_PANEL.get(), id, panel);
        player = inventory.player;
        this.sessionId = sessionId;
        if (!panel.getLevel().isClientSide()) {
            revision = panel.configurationVersion();
            definition = PanelEditTransaction.captureDefinition(panel.panel());
            original = definition.encode();
            openingVariables = RuntimeVariableSnapshot.capture(panel.panel());
            definitionReady = true;
            initialized = true;
        }
        addSlot(
                new Slot(scratch, 0, 8, 13) {
                    @Override
                    public boolean isActive() {
                        return linkerOpen;
                    }

                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return Platform.canFitInsideContainerItems(stack);
                    }
                });
        for (int row = 0; row < 3; row++)
            for (int column = 0; column < 9; column++) {
                addPlayerSlot(inventory, column + row * 9 + 9, 73 + column * 18, 162 + row * 18);
            }
        for (int column = 0; column < 9; column++)
            addPlayerSlot(inventory, column, 73 + column * 18, 220);
    }

    public static void open(Player player, ControlPanelBlockEntity panel) {
        if (!(player instanceof ServerPlayer server)) return;
        var data = new PanelMenuOpeningData(panel.getBlockPos(), UUID.randomUUID());
        var provider =
                new SimpleMenuProvider(
                        (id, inventory, _) ->
                                new ControlPanelMenu(id, inventory, panel, data.session()),
                        panel.getDisplayName());
        final StreamCodec<? super RegistryFriendlyByteBuf, PanelMenuOpeningData> codec =
                PanelMenuOpeningData.STREAM_CODEC;
        server.openMenu((MenuProvider) provider, buf -> codec.encode(buf, data));
    }

    public static ControlPanelMenu fromOpeningData(
            int id, Inventory inventory, PanelMenuOpeningData data) {
        var entity = inventory.player.level().getBlockEntity(data.position());
        if (!(entity instanceof ControlPanelBlockEntity panel))
            throw new IllegalStateException(
                    "Control panel opening data has no panel at " + data.position());
        return new ControlPanelMenu(id, inventory, panel, data.session());
    }

    private void addPlayerSlot(Inventory inventory, int index, int x, int y) {
        addSlot(
                new Slot(inventory, index, x, y) {
                    @Override
                    public boolean isActive() {
                        return linkerOpen;
                    }
                });
    }

    public boolean initialized() {
        return initialized;
    }

    public UUID sessionId() {
        return sessionId;
    }

    public long revision() {
        return revision;
    }

    public CompoundTag original() {
        return original.copy();
    }

    public boolean applied() {
        return applied;
    }

    public void applied(boolean value) {
        applied = value;
    }

    public @Nullable EditOutcome editResult() {
        return editResult;
    }

    public void acknowledge(EditOutcome result) {
        editResult = result;
    }

    public void clearEditResult() {
        editResult = null;
    }

    public @Nullable EditOutcome endpointResult() {
        return endpointResult;
    }

    public void endpointResult(EditOutcome result) {
        endpointResult = result;
    }

    public void clearEndpointResult() {
        endpointResult = null;
    }

    public @Nullable EditOutcome variableViewResult() {
        return variableViewResult;
    }

    public @Nullable EditOutcome debuggerResult(UUID nodeId) {
        return nodeId.equals(debuggerNode) ? debuggerResult : null;
    }

    public @Nullable IC10DebugSnapshot debuggerSnapshot(UUID nodeId) {
        return nodeId.equals(debuggerNode) ? debuggerSnapshot : null;
    }

    public boolean debuggerPending(UUID nodeId) {
        return nodeId.equals(debuggerNode) && debuggerPending;
    }

    public void beginDebugger(UUID nodeId) {
        debuggerNode = nodeId;
        debuggerSnapshot = null;
        debuggerResult = null;
        debuggerPending = true;
    }

    public void receiveDebugger(UUID nodeId, IC10DebugSnapshot snapshot) {
        if (!nodeId.equals(debuggerNode)) return;
        debuggerSnapshot = snapshot;
        debuggerResult = EditOutcome.SUCCESS;
        debuggerPending = false;
    }

    public void refuseRuntimeView(
            EditorSession session, RuntimeViewTarget target, EditOutcome.Failure failure) {
        switch (target) {
            case RuntimeViewTarget.Variables _ -> {
                if (initialized) return;
                if (definitionReady && session.revision() != revision) return;
                variableViewResult = failure;
                initialized = false;
            }
            case RuntimeViewTarget.Debugger debugger -> {
                if (!session.matches(this) || !debugger.nodeId().equals(debuggerNode)) return;
                debuggerResult = failure;
                debuggerPending = false;
            }
        }
    }

    public long endpointsRevision() {
        return endpointsRevision;
    }

    public void importedLinks(List<BlockPos> positions) {
        importedLinks = List.copyOf(positions);
    }

    public List<BlockPos> takeImportedLinks() {
        var result = importedLinks;
        importedLinks = List.of();
        return result;
    }

    public void returnScratch() {
        ItemStack stack = scratch.removeItemNoUpdate(0);
        if (!stack.isEmpty())
            player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
    }

    public @Nullable PanelEndpoint endpoint(BlockPos position) {
        return endpoints.get(position);
    }

    public void endpoints(List<PanelEndpoint> updates) {
        updates.forEach(endpoint -> endpoints.put(endpoint.position(), endpoint));
        endpointsRevision++;
    }

    public void initializeEditor(EditorSession session, PanelEditTransaction.Document definition) {
        if (!session.matchesIdentity(this))
            throw new IllegalArgumentException("Editor definition belongs to another session");
        if (definitionReady) return;
        original = definition.encode();
        this.definition = definition;
        revision = session.revision();
        editor = PanelEditTransaction.materializeDefinition(blockEntity(), definition);
        definitionReady = true;
        initialized = false;
        if (pendingVariables != null) installRuntimeVariables(pendingVariables);
    }

    public void receiveRuntimeVariables(EditorSession session, RuntimeVariableSnapshot snapshot) {
        if (!session.matchesIdentity(this) || initialized) return;
        pendingVariables = new PendingVariables(session, snapshot);
        if (definitionReady) installRuntimeVariables(pendingVariables);
    }

    private void installRuntimeVariables(PendingVariables incoming) {
        if (incoming.session.revision() != revision) return;
        try {
            editor.installEditorVariables(incoming.snapshot);
            variableViewResult = EditOutcome.SUCCESS;
            initialized = true;
        } catch (PanelFormatException invalid) {
            variableViewResult = invalid.outcome();
            initialized = false;
        }
        pendingVariables = null;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (!sent && player instanceof ServerPlayer server) {
            sent = true;
            var session = EditorSession.of(this);
            PacketWire.sendTo(new ControlPanelEditorPayload(session, definition), server);
            PacketWire.sendTo(PanelRuntimeViewPayload.variables(session, openingVariables), server);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return !blockEntity().isRemoved()
                && ChunkUtil.blockEntityIfLoaded(player.level(), blockEntity().getBlockPos())
                        == blockEntity()
                && player.distanceToSqr(Vec3.atCenterOf(blockEntity().getBlockPos())) <= 64;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return quickMoveUnsorted(player, index, 1);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide()) {
            returnScratch();
        }
    }
}
