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

package com.leafia.blockentity.machine;

import com.hbm.blockentity.BlockEntityTicks;
import com.hbm.blockentity.PersistentDrop;
import com.hbm.blockentity.Synced;
import com.hbm.client.ClientSyncRecovery;
import com.hbm.packet.BeSyncTable;
import com.hbm.packet.BlobSynced;
import com.hbm.packet.ChunkTrackerIndex;
import com.hbm.packet.PacketWire;
import com.hbm.packet.SyncAudience;
import com.hbm.packet.SyncBindings;
import com.hbm.packet.SyncSource;
import com.hbm.packet.SyncUnitFrame;
import com.hbm.packet.SyncUnitSchema;
import com.hbm.packet.SyncUnitState;
import com.hbm.packet.SyncWire;
import com.hbm.packet.WireReplayServer;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.control.Control;
import com.leafia.control.ControlEvent;
import com.leafia.control.ControlEventSystem;
import com.leafia.control.ControlEvents;
import com.leafia.control.ControlPanel;
import com.leafia.control.ControlPanelItemData;
import com.leafia.control.ControlProblem;
import com.leafia.control.EditError;
import com.leafia.control.EditOutcome;
import com.leafia.control.EditPath;
import com.leafia.control.EditorSession;
import com.leafia.control.EndpointRefusalException;
import com.leafia.control.PanelEditEnvelope;
import com.leafia.control.PanelEditTransaction;
import com.leafia.control.PanelEditValidation;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelGeometry;
import com.leafia.control.PanelWireBudget;
import com.leafia.control.RedstoneControl;
import com.leafia.control.ValueType;
import com.leafia.control.ValueWireCost;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueEnum;
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueFormatException;
import com.leafia.inventory.container.ControlPanelMenu;
import com.leafia.items.CursedDataComponents;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import java.nio.ByteBuffer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.VarLong;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public final class ControlPanelBlockEntity extends BlockEntity
        implements BlockEntityTicks,
                RedstoneControl,
                Synced,
                SyncUnitSchema,
                PersistentDrop,
                MenuProvider {
    private static final Logger LOGGER = LogUtils.getLogger();
    private EditOutcome.@Nullable Failure lastLoadFailure;
    private boolean persistRecoveredState;
    private static final String[] PERSISTENT_KEYS = {
        "panel", "skin", "weakOut", "strongOut", "configurationVersion"
    };
    private volatile ControlPanel panel =
            new ControlPanel(this, 0.25F, (float) Math.toRadians(20), 0, 0, 0.25F, 0);
    private CompoundTag configuration = prepareConfiguration(panel, null);
    private long configurationVersion;
    private long clientRevision;
    public @Nullable Object instrumentScene;
    private @Nullable Block skin;
    private boolean published;
    private final byte[] inputPower = new byte[6];
    private final byte[] inputWeak = new byte[6];
    private final byte[] inputStrong = new byte[6];
    private final byte[] outputWeak = new byte[6];
    private final byte[] outputStrong = new byte[6];
    private final byte[] pendingWeak = new byte[6];
    private final byte[] pendingStrong = new byte[6];
    private int collectionDepth;
    private final ArrayDeque<InputSnapshot> pendingInputs = new ArrayDeque<>();
    private @Nullable InputSnapshot activeInput;
    private long inputGeneration;
    private Map<UUID, Long> inputBirths = new HashMap<>();

    public ControlPanelBlockEntity(BlockPos pos, BlockState state) {
        super(CursedBlockEntities.CONTROL_PANEL.get(), pos, state);
        Arrays.fill(inputPower, (byte) -1);
        Arrays.fill(inputWeak, (byte) -1);
        Arrays.fill(inputStrong, (byte) -1);
    }

    public void publish() {
        if (published) return;
        panel.validateStateBudget();
        var prepared = prepareDefinition(panel, skin);
        preparePersistenceEnvelope(panel, skin);
        prepared.bind(panel);
        configuration = prepared.definition();
        published = true;
        inputGeneration = 0;
        inputBirths = new HashMap<>();
        for (var control : panel.controls) inputBirths.put(control.id(), 0L);
        if (persistRecoveredState) {
            markChanged();
            persistRecoveredState = false;
        }
        panel.bindOwner(this);
        ControlEventSystem bus = ControlEventSystem.get(level);
        bus.addControllable(this);
        for (Control control : panel.controls) {
            for (BlockPos target : control.taggedLinks.values()) bus.subscribeTo(this, target);
        }
        initialize();
    }

    public void retire() {
        boolean active = published;
        published = false;
        if (active) ControlEventSystem.get(level).removeControllable(this);
        panel.bindOwner(null);
        panel.detachStateBudget();
        pendingInputs.clear();
        inputBirths.clear();
        inputGeneration = 0;
    }

    private void initialize() {
        pendingInputs.clear();
        beginCollection(true);
        try {
            for (Control control : panel.controls)
                panel.receiveDirectEvent(control, ControlEvent.newEvent("initialize"));
            captureRedstoneInputs(true);
            dispatchInputs();
        } finally {
            finishRedstoneOutputCollection();
        }
    }

    @Override
    public void tickServer() {
        publish();
        dispatchInputs();
        syncUnitsChanged(-1, 2L);
        networkPackNTTracking();
    }

    public ControlPanel panel() {
        return panel;
    }

    public @Nullable Block skin() {
        return skin;
    }

    public EditOutcome.@Nullable Failure loadFailure() {
        return lastLoadFailure;
    }

    public long configurationVersion() {
        return configurationVersion;
    }

    public long clientRevision() {
        return clientRevision;
    }

    public void setSkin(@Nullable Block skin) {
        if (this.skin == skin) return;
        var prepared = prepareDefinition(panel, skin);
        var itemCost = persistenceEnvelopeCost(panel, skin);
        if (panel.stateLedger() == null) panel.validateStateBudget();
        panel.stateLedger().bindItemEnvelope(itemCost);
        prepared.bind(panel);
        configuration = prepared.definition();
        this.skin = skin;
        configurationVersion++;
        configurationChanged();
    }

    public void instrumentConfigurationCommitted(ControlPanel source) {
        if (source != panel || !published)
            throw new IllegalStateException(
                    "Instrument configuration belongs to an inactive panel");
        var prepared = prepareDefinition(source, skin);
        prepared.bind(source);
        configuration = prepared.definition();
        configurationVersion++;
        configurationChanged();
    }

    private void configurationChanged() {
        markChanged();
        syncUnitsChanged(-1, 3L);
        networkPackNTTracking();
    }

    private enum PublicationMode {
        EDITOR,
        RESTORE
    }

    public void replacePanel(ControlPanel replacement) {
        installPanel(replacement, skin, PublicationMode.EDITOR);
        lastLoadFailure = null;
    }

    private void replacePanel(ControlPanel replacement, @Nullable Block replacementSkin) {
        installPanel(replacement, replacementSkin, PublicationMode.RESTORE);
    }

    private static Set<BlockPos> linkedPositions(ControlPanel model) {
        var positions = new HashSet<BlockPos>();
        for (var control : model.controls) positions.addAll(control.taggedLinks.values());
        return positions;
    }

    private void installPanel(
            ControlPanel replacement, @Nullable Block replacementSkin, PublicationMode mode) {
        if (replacement.parent != this)
            throw new IllegalArgumentException("Panel belongs to another host");
        if (collectionDepth != 0)
            throw new IllegalStateException(
                    "Panel configuration cannot change during an executing event");
        boolean controlled = published && mode == PublicationMode.EDITOR;
        if (controlled && replacement == panel)
            throw new IllegalStateException(
                    "An active panel is replaced by a detached configuration");
        var before = new HashMap<UUID, Control>();
        for (var control : panel.controls) before.put(control.id(), control);
        var added = new ArrayList<Control>();
        for (var control : replacement.controls) {
            var previous = before.get(control.id());
            if (mode == PublicationMode.EDITOR
                    && previous != null
                    && !previous.registryName.equals(control.registryName))
                throw new PanelFormatException(
                        EditError.INVALID_IDENTITY,
                        EditPath.of(EditPath.Field.CONTROLS)
                                .entry(control.id().toString())
                                .member(EditPath.Field.IDENTITY),
                        "A retained control identity cannot change its registered kind");
            if (previous == null) added.add(control);
        }
        PanelEditValidation.validate(replacement);
        replacement.validateStateBudget();
        var prepared = prepareDefinition(replacement, replacementSkin);
        preparePersistenceEnvelope(replacement, replacementSkin);
        prepared.bind(replacement);
        CompoundTag encoded = prepared.definition();
        var oldLinks = controlled ? linkedPositions(panel) : Set.<BlockPos>of();
        var newLinks = controlled ? linkedPositions(replacement) : Set.<BlockPos>of();
        long nextGeneration =
                controlled && !added.isEmpty()
                        ? Math.incrementExact(inputGeneration)
                        : inputGeneration;
        var nextBirths = new HashMap<UUID, Long>();
        if (controlled)
            for (var control : replacement.controls)
                nextBirths.put(
                        control.id(),
                        before.containsKey(control.id())
                                ? inputBirths.get(control.id())
                                : nextGeneration);
        boolean wasPublished = published;
        if (controlled) {
            panel.bindOwner(null);
            panel.detachStateBudget();
        } else retire();
        panel = replacement;
        configuration = encoded;
        skin = replacementSkin;
        configurationVersion++;
        if (controlled) {
            inputBirths = nextBirths;
            panel.bindOwner(this);
            var bus = ControlEventSystem.get(level);
            for (var target : oldLinks)
                if (!newLinks.contains(target)) bus.unsubscribeFrom(this, target);
            for (var target : newLinks)
                if (!oldLinks.contains(target)) bus.subscribeTo(this, target);
            initializeAdded(added, nextGeneration);
        } else if (wasPublished) publish();
        configurationChanged();
    }

    private void initializeAdded(List<Control> controls, long nextGeneration) {
        if (controls.isEmpty()) return;
        beginRedstoneOutputCollection();
        var previousInput = activeInput;
        try {
            for (var control : controls)
                panel.receiveDirectEvent(control, ControlEvent.newEvent("initialize"));
            var current = readInputs(true);
            inputGeneration = nextGeneration;
            var recipients = new HashSet<UUID>();
            for (var control : controls) recipients.add(control.id());
            activeInput = current;
            for (var face : Direction.VALUES)
                panel.receiveEvent(worldPosition, redstoneEvent(current, face), recipients);
        } finally {
            activeInput = previousInput;
            finishRedstoneOutputCollection();
        }
    }

    private record PreparedConfiguration(
            CompoundTag definition, ValueWireCost payload, long prefixBytes) {
        void bind(ControlPanel model) {
            model.bindDefinitionBudget(payload, prefixBytes);
        }
    }

    private static PreparedConfiguration prepareDefinition(
            ControlPanel model, @Nullable Block skin) {
        return requireConfigurationWire(
                PanelEditTransaction.captureDefinition(model).encode(), skin);
    }

    public static CompoundTag prepareConfiguration(ControlPanel panel, @Nullable Block skin) {
        return prepareDefinition(panel, skin).definition();
    }

    private static PreparedConfiguration requireConfigurationWire(
            CompoundTag definition, @Nullable Block skin) {
        var prefix = Unpooled.buffer(64);
        try {
            prefix.writeLong(0);
            ByteBufCodecs.STRING_UTF8.encode(
                    prefix, skin == null ? "" : BuiltInRegistries.BLOCK.getKey(skin).toString());
            long prefixBytes = Math.max(prefix.readableBytes(), EditorSession.WIRE_BYTES);
            var cost = PanelEditEnvelope.requireMinimum(definition, prefixBytes);
            return new PreparedConfiguration(definition, cost, prefixBytes);
        } catch (EncoderException invalid) {
            throw new PanelFormatException(
                    EditError.INVALID_VALUE,
                    EditPath.of(EditPath.Field.CONFIGURATION).entry("skin"),
                    "Panel skin cannot be encoded",
                    invalid);
        } finally {
            prefix.release();
        }
    }

    public void press(Player player) {
        Control selected =
                PanelGeometry.selected(
                        panel,
                        getBlockState(),
                        player.getEyePosition(),
                        player.getLookAngle(),
                        player.blockInteractionRange());
        if (selected != null)
            panel.receiveDirectEvent(
                    selected,
                    ControlEvent.newEvent("ctrl_press")
                            .set(
                                    ControlEvents.IS_SNEAKING,
                                    new DataValueBoolean(player.isShiftKeyDown())));
    }

    @Override
    public void receiveEvent(BlockPos from, ControlEvent event) {
        if (event.name.equals("setGlobalVar")) {
            String name = event.get(ControlEvents.NAME).value();
            var previous = panel.globalVars.get(name);
            if (previous == null)
                throw new EndpointRefusalException(ControlProblem.MISSING_VARIABLE, name);
            var value = event.get(ControlEvents.VALUE);
            if (!ValueType.of(previous).accepts(value))
                throw new EndpointRefusalException(
                        ControlProblem.TYPE_MISMATCH,
                        name + ": " + previous.getType().id() + " -> " + value.getType().id());
            panel.setVar(name, value);
        }
        panel.receiveEvent(from, event);
    }

    @Override
    public List<String> getInEvents() {
        return List.of("setGlobalVar", "tick");
    }

    @Override
    public BlockPos getControlPos() {
        return worldPosition;
    }

    @Override
    public Level getControlWorld() {
        return level;
    }

    public void captureRedstoneInputs() {
        captureRedstoneInputs(false);
    }

    private InputSnapshot readInputs(boolean force) {
        byte[] power = new byte[6], weak = new byte[6], strong = new byte[6];
        int changed = 0;
        for (Direction face : Direction.VALUES) {
            int index = face.ordinal();
            BlockPos neighbor = worldPosition.relative(face);
            BlockState state = ChunkUtil.blockStateIfLoaded(level, neighbor);
            if (state != null) {
                weak[index] = strength(state.getSignal(level, neighbor, face));
                strong[index] = strength(state.getDirectSignal(level, neighbor, face));
                power[index] = weak[index];
                if (state.isRedstoneConductor(level, neighbor)) {
                    for (Direction around : Direction.VALUES) {
                        BlockPos adjacent = neighbor.relative(around);
                        BlockState adjacentState = ChunkUtil.blockStateIfLoaded(level, adjacent);
                        if (adjacentState != null)
                            power[index] =
                                    (byte)
                                            Math.max(
                                                    power[index],
                                                    strength(
                                                            adjacentState.getDirectSignal(
                                                                    level, adjacent, around)));
                    }
                }
            }
            if (force
                    || power[index] != inputPower[index]
                    || weak[index] != inputWeak[index]
                    || strong[index] != inputStrong[index]) changed |= 1 << index;
        }
        return new InputSnapshot(changed, power, weak, strong, inputGeneration);
    }

    private void captureRedstoneInputs(boolean force) {
        var snapshot = readInputs(force);
        System.arraycopy(snapshot.power, 0, inputPower, 0, 6);
        System.arraycopy(snapshot.weak, 0, inputWeak, 0, 6);
        System.arraycopy(snapshot.strong, 0, inputStrong, 0, 6);
        if (snapshot.faces != 0) pendingInputs.addLast(snapshot);
    }

    private static ControlEvent redstoneEvent(InputSnapshot snapshot, Direction face) {
        int index = face.ordinal();
        int power = snapshot.power[index],
                weak = snapshot.weak[index],
                strong = snapshot.strong[index];
        return ControlEvent.newEvent("redstone_input")
                .set(ControlEvents.FACING, new DataValueEnum<>(face))
                .set(ControlEvents.POWER, new DataValueFloat(power))
                .set(ControlEvents.WEAK, new DataValueFloat(weak))
                .set(ControlEvents.STRONG, new DataValueFloat(strong))
                .set(ControlEvents.IS_POWERED, new DataValueBoolean(power > 0))
                .set(ControlEvents.IS_WEAKLY_POWERED, new DataValueBoolean(weak > 0))
                .set(ControlEvents.IS_STRONGLY_POWERED, new DataValueBoolean(strong > 0));
    }

    private void dispatchInputs() {
        if (pendingInputs.isEmpty()) return;
        beginRedstoneOutputCollection();
        try {
            while (!pendingInputs.isEmpty()) {
                InputSnapshot snapshot = pendingInputs.removeFirst();
                activeInput = snapshot;
                Set<UUID> recipients = null;
                if (snapshot.generation != inputGeneration) {
                    recipients = new HashSet<>();
                    for (var control : panel.controls)
                        if (inputBirths.get(control.id()) <= snapshot.generation)
                            recipients.add(control.id());
                }
                for (Direction face : Direction.VALUES) {
                    if ((snapshot.faces & 1 << face.ordinal()) == 0) continue;
                    if (recipients == null)
                        panel.receiveEvent(worldPosition, redstoneEvent(snapshot, face));
                    else
                        panel.receiveEvent(
                                worldPosition, redstoneEvent(snapshot, face), recipients);
                }
            }
        } finally {
            activeInput = null;
            finishRedstoneOutputCollection();
        }
    }

    @Override
    public int getRedstoneInputPower(Direction face) {
        return activeInput == null
                ? Math.max(0, inputPower[face.ordinal()])
                : activeInput.power[face.ordinal()];
    }

    @Override
    public int getRedstoneInputWeak(Direction face) {
        return activeInput == null
                ? Math.max(0, inputWeak[face.ordinal()])
                : activeInput.weak[face.ordinal()];
    }

    @Override
    public int getRedstoneInputStrong(Direction face) {
        return activeInput == null
                ? Math.max(0, inputStrong[face.ordinal()])
                : activeInput.strong[face.ordinal()];
    }

    public int weakOutput(Direction face) {
        return outputWeak[face.ordinal()];
    }

    public int ownOutput() {
        int power = 0;
        for (byte output : outputWeak) power = Math.max(power, output);
        return power;
    }

    public int strongOutput(Direction face) {
        return outputStrong[face.ordinal()];
    }

    @Override
    public void beginRedstoneOutputCollection() {
        beginCollection(false);
    }

    private void beginCollection(boolean clear) {
        if (collectionDepth++ != 0) return;
        if (clear) {
            Arrays.fill(pendingWeak, (byte) 0);
            Arrays.fill(pendingStrong, (byte) 0);
        } else {
            System.arraycopy(outputWeak, 0, pendingWeak, 0, 6);
            System.arraycopy(outputStrong, 0, pendingStrong, 0, 6);
        }
    }

    @Override
    public void finishRedstoneOutputCollection() {
        if (collectionDepth <= 0)
            throw new IllegalStateException("Unbalanced redstone output collection");
        if (--collectionDepth != 0) return;
        if (!Arrays.equals(outputWeak, pendingWeak)
                || !Arrays.equals(outputStrong, pendingStrong)) {
            System.arraycopy(pendingWeak, 0, outputWeak, 0, 6);
            System.arraycopy(pendingStrong, 0, outputStrong, 0, 6);
            markChanged();
            notifyRedstoneNeighbors();
        }
    }

    @Override
    public void setWeakRedstoneOutput(Direction face, int value) {
        setOutput(face, value, false);
    }

    @Override
    public void setStrongRedstoneOutput(Direction face, int value) {
        setOutput(face, value, true);
    }

    private void setOutput(Direction face, int value, boolean strong) {
        boolean ownCollection = collectionDepth == 0;
        if (ownCollection) beginRedstoneOutputCollection();
        (strong ? pendingStrong : pendingWeak)[face.ordinal()] = strength(value);
        if (ownCollection) finishRedstoneOutputCollection();
    }

    private static byte strength(int value) {
        return (byte) Math.clamp(value, 0, 15);
    }

    private void notifyRedstoneNeighbors() {
        Block block = getBlockState().getBlock();
        level.updateNeighborsAt(worldPosition, block);
        for (Direction face : Direction.VALUES)
            level.updateNeighborsAt(worldPosition.relative(face), block);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("panel", CompoundTag.CODEC, panel.writeToNBT(new CompoundTag()));
        output.store("weakOut", CompoundTag.CODEC, outputs(outputWeak));
        output.store("strongOut", CompoundTag.CODEC, outputs(outputStrong));
        output.putLong("configurationVersion", configurationVersion);
        if (skin != null) output.putString("skin", BuiltInRegistries.BLOCK.getKey(skin).toString());
    }

    private static CompoundTag outputs(byte[] values) {
        CompoundTag tag = new CompoundTag();
        tag.putByteArray("values", values);
        return tag;
    }

    private record SavedPanel(
            ControlPanel panel,
            CompoundTag configuration,
            @Nullable Block skin,
            byte[] weak,
            byte[] strong,
            long version,
            EditOutcome.@Nullable Failure failure) {}

    private ControlPanel emptyPanel() {
        return new ControlPanel(this, 0.25F, (float) Math.toRadians(20), 0, 0, 0.25F, 0);
    }

    private SavedPanel readSavedPanel(ValueInput input) {
        var replacement = emptyPanel();
        replacement.readFromNBT(
                input.read("panel", CompoundTag.CODEC)
                        .orElseThrow(
                                () -> new PanelFormatException("Missing saved control panel")));
        PanelEditValidation.validate(replacement);
        replacement.validateStateBudget();
        byte[] weak = new byte[6], strong = new byte[6];
        readOutputs(
                input.read("weakOut", CompoundTag.CODEC)
                        .orElseThrow(
                                () ->
                                        new PanelFormatException(
                                                "Missing saved weak redstone outputs")),
                weak);
        readOutputs(
                input.read("strongOut", CompoundTag.CODEC)
                        .orElseThrow(
                                () ->
                                        new PanelFormatException(
                                                "Missing saved strong redstone outputs")),
                strong);
        long version =
                input.getLong("configurationVersion")
                        .orElseThrow(
                                () ->
                                        new PanelFormatException(
                                                "Missing saved panel configuration revision"));
        if (version < 0)
            throw new PanelFormatException("Negative saved panel configuration revision");
        Block replacementSkin =
                input.getString("skin").map(ControlPanelBlockEntity::resolveSkin).orElse(null);
        preparePersistenceEnvelope(replacement, replacementSkin);
        var prepared = prepareDefinition(replacement, replacementSkin);
        prepared.bind(replacement);
        return new SavedPanel(
                replacement, prepared.definition(), replacementSkin, weak, strong, version, null);
    }

    private SavedPanel recoveredPanel(PanelFormatException failure) {
        LOGGER.warn(
                "Reset invalid saved control panel at {} in {}: code={} path={}",
                worldPosition,
                level == null ? "<unbound>" : level.dimension(),
                failure.error(),
                failure.path().displayValue());
        var empty = emptyPanel();
        empty.validateStateBudget();
        preparePersistenceEnvelope(empty, null);
        var prepared = prepareDefinition(empty, null);
        prepared.bind(empty);
        return new SavedPanel(
                empty, prepared.definition(), null, new byte[6], new byte[6], 0, failure.outcome());
    }

    private static PanelFormatException malformedValue(DataValueFormatException failure) {
        return new PanelFormatException(
                EditError.INVALID_VALUE,
                EditPath.of(EditPath.Field.DOCUMENT),
                "Invalid saved panel value",
                failure);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        if (input.read(SyncWire.KEY, Codec.BYTE_BUFFER).isPresent()) {
            super.loadAdditional(input);
            return;
        }
        SavedPanel replacement;
        try {
            replacement = readSavedPanel(input);
        } catch (PanelFormatException invalid) {
            replacement = recoveredPanel(invalid);
        } catch (DataValueFormatException invalid) {
            replacement = recoveredPanel(malformedValue(invalid));
        }
        super.loadAdditional(input);
        boolean wasPublished = published;
        retire();
        panel = replacement.panel();
        configuration = replacement.configuration();
        skin = replacement.skin();
        configurationVersion = replacement.version();
        System.arraycopy(replacement.weak(), 0, outputWeak, 0, 6);
        System.arraycopy(replacement.strong(), 0, outputStrong, 0, 6);
        lastLoadFailure = replacement.failure();
        persistRecoveredState = replacement.failure() != null;
        if (wasPublished) publish();
        if (level != null && level.isClientSide()) clientRevision++;
    }

    private static void readOutputs(CompoundTag tag, byte[] destination) {
        byte[] values =
                tag.getByteArray("values")
                        .orElseThrow(
                                () ->
                                        new PanelFormatException(
                                                EditError.INVALID_VALUE,
                                                EditPath.of(EditPath.Field.OUTPUTS),
                                                "Missing saved redstone output bytes"));
        if (values.length != 6)
            throw new PanelFormatException(
                    EditError.INVALID_VALUE,
                    EditPath.of(EditPath.Field.OUTPUTS),
                    "Panel needs six redstone outputs");
        for (int index = 0; index < 6; index++) {
            if (values[index] < 0 || values[index] > 15)
                throw new PanelFormatException(
                        EditError.INVALID_VALUE,
                        EditPath.of(EditPath.Field.OUTPUTS).entry(Integer.toString(index)),
                        "Invalid saved redstone strength");
            destination[index] = values[index];
        }
    }

    private static Block resolveSkin(String name) {
        Identifier id = Identifier.tryParse(name);
        if (id == null || !BuiltInRegistries.BLOCK.containsKey(id))
            throw new PanelFormatException(
                    EditError.INVALID_VALUE,
                    EditPath.of(EditPath.Field.CONFIGURATION).entry("skin"),
                    "Unknown panel skin " + name);
        return BuiltInRegistries.BLOCK.getValue(id);
    }

    @Override
    public long syncUnitMask() {
        return 3L;
    }

    @Override
    public boolean initialMatchesSyncUnits() {
        return false;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf output) {
        if (unit == 0) {
            output.writeLong(configurationVersion);
            ByteBufCodecs.COMPOUND_TAG.encode(output, configuration);
            ByteBufCodecs.STRING_UTF8.encode(
                    output, skin == null ? "" : BuiltInRegistries.BLOCK.getKey(skin).toString());
        } else if (unit == 1) {
            ByteBufCodecs.COMPOUND_TAG.encode(output, panel.writeClientState(new CompoundTag()));
        } else throw new IllegalArgumentException("Unknown panel sync unit " + unit);
    }

    @Override
    public void writeInitialSyncUnit(int unit, ByteBuf output) {
        if (unit != 0) {
            writeSyncUnit(unit, output);
            return;
        }
        output.writeLong(configurationVersion);
        ByteBufCodecs.COMPOUND_TAG.encode(output, prepareConfiguration(panel, skin));
        ByteBufCodecs.STRING_UTF8.encode(
                output, skin == null ? "" : BuiltInRegistries.BLOCK.getKey(skin).toString());
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf input) {
        if (unit == 0) {
            long version = input.readLong();
            CompoundTag data = ByteBufCodecs.COMPOUND_TAG.decode(input);
            ControlPanel replacement = PanelEditTransaction.materializeDefinition(this, data);
            PanelEditValidation.validate(replacement);
            String name = ByteBufCodecs.STRING_UTF8.decode(input);
            Block replacementSkin = name.isEmpty() ? null : resolveSkin(name);
            requireConfigurationWire(data, replacementSkin);
            skin = replacementSkin;
            configurationVersion = version;
            configuration = data;
            panel = replacement;
        } else if (unit == 1) {
            panel.readClientState(ByteBufCodecs.COMPOUND_TAG.decode(input));
        } else throw new IllegalArgumentException("Unknown panel sync unit " + unit);
    }

    @Override
    public void afterSyncUnits(long units) {
        if (units != 0) clientRevision++;
        if ((units & 1L) != 0 && level != null)
            level.sendBlockUpdated(
                    worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    private static CompoundTag persistentTag(ControlPanel model, @Nullable Block skin) {
        var state = new CompoundTag();
        state.putInt("format", ControlPanelItemData.FORMAT_VERSION);
        state.put("panel", model.writeToNBT(new CompoundTag()));
        if (skin != null) state.putString("skin", BuiltInRegistries.BLOCK.getKey(skin).toString());
        return state;
    }

    public static void preparePersistenceEnvelope(ControlPanel model, @Nullable Block skin) {
        var cost = persistenceEnvelopeCost(model, skin);
        if (model.stateLedger() == null) model.validateStateBudget();
        model.stateLedger().bindItemEnvelope(cost);
    }

    private static ValueWireCost persistenceEnvelopeCost(ControlPanel model, @Nullable Block skin) {
        return PanelWireBudget.requireNetworkTag(
                        persistentTag(model, skin), EditPath.of(EditPath.Field.DOCUMENT), 0)
                .networkRoot();
    }

    @Override
    public void writePersistent(DataComponentMap.Builder components) {
        var state = persistentTag(panel, skin);
        PanelWireBudget.requireNetworkTag(state, EditPath.of(EditPath.Field.DOCUMENT), 0);
        components.set(CursedDataComponents.CONTROL_PANEL.get(), CustomData.of(state));
    }

    @Override
    public void readPersistent(DataComponentGetter components) {
        CustomData state = components.get(CursedDataComponents.CONTROL_PANEL.get());
        if (state == null) return;
        try {
            CompoundTag tag = state.copyTag();
            ControlPanelItemData.requireUsable(tag);
            var replacement = emptyPanel();
            replacement.readFromNBT(
                    tag.getCompound("panel")
                            .orElseThrow(
                                    () ->
                                            new PanelFormatException(
                                                    "Missing item-carried control panel")));
            Block replacementSkin =
                    tag.getString("skin").map(ControlPanelBlockEntity::resolveSkin).orElse(null);
            replacePanel(replacement, replacementSkin);
            lastLoadFailure = null;
        } catch (PanelFormatException invalid) {
            var recovered = recoveredPanel(invalid);
            replacePanel(recovered.panel(), recovered.skin());
            lastLoadFailure = recovered.failure();
        } catch (DataValueFormatException invalid) {
            var recovered = recoveredPanel(malformedValue(invalid));
            replacePanel(recovered.panel(), recovered.skin());
            lastLoadFailure = recovered.failure();
        }
    }

    @Override
    public String[] persistentKeys() {
        return PERSISTENT_KEYS;
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new ControlPanelMenu(id, inventory, this);
    }

    private record InputSnapshot(
            int faces, byte[] power, byte[] weak, byte[] strong, long generation) {}

    private int hbm$syncDirty = 3;

    private int hbm$syncVersion;

    private int hbm$syncSentVersion;

    private boolean hbm$syncBound;

    private boolean hbm$syncWatched = true;

    private boolean hbm$syncedOnce;

    private CompoundTag hbm$syncInitial;

    private int hbm$syncInitialVersion;

    private long hbm$syncUnits;

    private long hbm$syncClientUnitRevision;

    private SyncUnitState hbm$syncUnitState;

    private SyncUnitState.Snapshot hbm$syncPublishedUnits;

    public final boolean syncBound() {
        return hbm$syncBound;
    }

    public final void syncChanged(int mask) {
        hbm$syncDirty |= mask;
        if ((mask & 1) != 0 && (Object) this instanceof SyncUnitSchema schema)
            hbm$syncUnits |= schema.syncUnitMask();
    }

    public final void syncUnitsChanged(int mask, long units) {
        if ((mask & 1) != 0 && (Object) this instanceof SyncUnitSchema schema) {
            hbm$syncUnits |= units & schema.syncUnitMask();
        }
        hbm$syncDirty |= mask;
    }

    public final void markSyncEvent() {
        hbm$syncDirty |= 7;
    }

    public final void bindSync(SyncSource owner, int mask) {
        throw new IllegalStateException("A block entity cannot be another snapshot's child");
    }

    public final void unbindSync(SyncSource owner) {
        throw new IllegalStateException("A block entity cannot be another snapshot's child");
    }

    private void hbm$syncBind() {
        if (hbm$syncBound) return;
        SyncBindings.bindFields(this);
        hbm$syncBound = true;
    }

    public void networkPackNT(int range) {
        if (!hbm$syncWatched || (hbm$syncDirty & 1) == 0 && hbm$syncSentVersion == hbm$syncVersion)
            return;
        Level level = getLevel();
        if (level == null || level.isClientSide()) return;
        ServerLevel server = (ServerLevel) level;
        SyncUnitState.Snapshot publication = hbm$syncGated(server);
        if (publication == null) return;
        hbm$syncedOnce = true;
        BeSyncTable.refresh(
                publication,
                (BlockEntity) this,
                server,
                getBlockPos(),
                BuiltInRegistries.BLOCK_ENTITY_TYPE.getId(getType()),
                range,
                (Object) this instanceof SyncAudience audience ? audience : null);
    }

    public void networkPackNTTracking() {
        if (!hbm$syncWatched || (hbm$syncDirty & 1) == 0 && hbm$syncSentVersion == hbm$syncVersion)
            return;
        Level level = getLevel();
        if (level == null || level.isClientSide()) return;
        ServerLevel server = (ServerLevel) level;
        SyncUnitState.Snapshot publication = hbm$syncGated(server);
        if (publication != null) {
            PacketWire.sendSyncTracking(
                    publication,
                    server,
                    getBlockPos(),
                    BuiltInRegistries.BLOCK_ENTITY_TYPE.getId(getType()));
        }
    }

    public final void syncToTracking() {
        Level level = getLevel();
        if (level == null || level.isClientSide()) return;
        ServerLevel server = (ServerLevel) level;
        SyncUnitState.Snapshot publication = hbm$syncGated(server, true);
        if (publication != null)
            PacketWire.sendSyncTracking(
                    publication,
                    server,
                    getBlockPos(),
                    BuiltInRegistries.BLOCK_ENTITY_TYPE.getId(getType()));
    }

    public void markChanged() {
        ChunkUtil.markUnsaved(this);
    }

    private SyncUnitState.Snapshot hbm$syncUnitSnapshot(SyncUnitSchema schema) {
        hbm$syncBind();
        if (!hbm$syncRelays()) {
            if ((hbm$syncDirty & 1) == 0 && hbm$syncPublishedUnits != null)
                return hbm$syncPublishedUnits;
            if (hbm$syncUnitState == null) {
                hbm$syncUnitState = new SyncUnitState(schema);
            }
            hbm$syncUnitState.publish(hbm$syncUnits, (hbm$syncDirty & 4) != 0);
        }
        hbm$syncUnits = 0;
        hbm$syncDirty &= ~5;
        SyncUnitState.Snapshot current = hbm$syncUnitState.snapshot();
        if (hbm$syncPublishedUnits == current) return current;
        if (hbm$syncPublishedUnits == null) SyncWire.retain(this);
        hbm$syncPublishedUnits = current;
        hbm$syncVersion++;
        return current;
    }

    private SyncUnitState hbm$syncCapture(SyncUnitSchema schema) {
        if (!SyncWire.replayCompat()) return null;
        Level level = getLevel();
        if (level == null
                || !level.isClientSide() && !(level.getServer() instanceof WireReplayServer))
            return null;
        if (hbm$syncUnitState == null) hbm$syncUnitState = new SyncUnitState(schema);
        return hbm$syncUnitState;
    }

    private boolean hbm$syncRelays() {
        return SyncWire.replayCompat()
                && hbm$syncUnitState != null
                && hbm$syncUnitState.captured()
                && !getLevel().isClientSide();
    }

    private SyncUnitState.Snapshot hbm$syncGated(ServerLevel server) {
        return hbm$syncGated(server, false);
    }

    private SyncUnitState.Snapshot hbm$syncGated(ServerLevel server, boolean includePublished) {
        if (!((Object) this instanceof SyncUnitSchema schema)) return null;
        if (!PacketWire.hasPlayersTracking(server, getBlockPos())) {
            syncWatching(false);
            if (hbm$syncedOnce) {
                hbm$syncedOnce = false;
                BeSyncTable.evict(server, getBlockPos(), (BlockEntity) this);
            }
            return null;
        }
        SyncUnitState.Snapshot publication = hbm$syncUnitSnapshot(schema);
        if (!includePublished && hbm$syncSentVersion == hbm$syncVersion) return null;
        hbm$syncSentVersion = hbm$syncVersion;
        return publication;
    }

    private void hbm$syncRemove() {
        releaseSync();
        syncWatching(false);
    }

    public final void releaseSync() {
        if ((Object) this instanceof BlobSynced source) source.syncBlob().release();
        hbm$syncClientUnitRevision = 0;
        if (getLevel() instanceof ServerLevel server) {
            PacketWire.dropSyncPosition(server, getBlockPos(), (BlockEntity) this);
        }
        if (getLevel() instanceof ServerLevel server) {
            hbm$syncedOnce = false;
            BeSyncTable.evict(server, getBlockPos(), (BlockEntity) this);
        }
        if (hbm$syncPublishedUnits != null) {
            hbm$syncPublishedUnits = null;
            SyncWire.release(this);
        }
        if (hbm$syncUnitState != null) hbm$syncUnitState.release();
        hbm$syncUnitState = null;
        hbm$syncUnits = 0;
        hbm$syncInitial = null;
        hbm$syncDirty = 3;
        hbm$syncWatched = true;
        if (hbm$syncBound) {
            SyncBindings.unbindFields(this);
            hbm$syncBound = false;
        }
    }

    public final void syncWatching(boolean watched) {
        hbm$syncWatched = watched;
        if ((Object) this instanceof BlobSynced source) source.syncBlob().watching(watched);
    }

    private void hbm$syncLoad(ValueInput input) {
        Optional<ByteBuffer> stored = input.read(SyncWire.KEY, Codec.BYTE_BUFFER);
        if (stored.isPresent()) {
            ByteBuf bytes = Unpooled.wrappedBuffer(stored.get());
            try {
                long revision = VarLong.read(bytes);
                SyncUnitSchema schema = (SyncUnitSchema) (Object) this;
                SyncUnitState capture = hbm$syncCapture(schema);
                if (capture == null) SyncUnitFrame.readUnits(schema, bytes, true);
                else
                    SyncUnitFrame.readUnits(
                            schema,
                            bytes,
                            true,
                            capture,
                            level.isClientSide() ? revision : SyncWire.nextRevision());
                schema.readInitialExtras(bytes);
                if (capture == null || level.isClientSide()) schema.afterInitialSyncUnits();
                else schema.afterRelayedSyncUnits(schema.syncUnitMask(), true);
                if (bytes.isReadable())
                    throw new DecoderException("Trailing machine sync unit data");
                hbm$syncClientUnitRevision =
                        schema.initialMatchesSyncUnits() ? revision : -revision;
            } finally {
                bytes.release();
            }
            if (level != null && level.isClientSide()) {
                int parts = (Object) this instanceof BlobSynced ? 3 : 1;
                ClientSyncRecovery.received(getBlockPos(), parts);
            }
        }
    }

    private boolean hbm$syncRecorded(ValueInput input) {
        if (!(getLevel() instanceof ServerLevel server)
                || !(server.getServer() instanceof WireReplayServer replay)) {
            return false;
        }
        Optional<ByteBuffer> frame = input.read(SyncWire.FRAME_KEY, Codec.BYTE_BUFFER);
        Optional<ByteBuffer> blob = input.read(SyncWire.BLOB_KEY, Codec.BYTE_BUFFER);
        if (frame.isEmpty() && blob.isEmpty()) return false;
        if (frame.isPresent()) {
            if (!((Object) this instanceof SyncUnitSchema schema)) {
                throw new DecoderException("Recorded unit state without a schema");
            }
            if (hbm$syncUnitState == null) hbm$syncUnitState = new SyncUnitState(schema);
            if (hbm$syncUnitState.snapshot() == null)
                hbm$syncUnitState.publish(schema.syncUnitMask());
            ByteBuf bytes = Unpooled.wrappedBuffer(frame.get());
            try {
                boolean full = bytes.readBoolean();
                long units =
                        SyncUnitFrame.readUnits(
                                schema, bytes, full, hbm$syncUnitState, SyncWire.nextRevision());
                if (bytes.isReadable())
                    throw new DecoderException("Trailing machine sync unit data");
                if (schema.afterRelayedSyncUnits(units, false) && replay.skipsViewerTicks()) {
                    replay.resendWhenCaughtUp(this);
                }
            } finally {
                bytes.release();
            }
        }
        if (blob.isPresent()) {
            if (!((Object) this instanceof BlobSynced source)) {
                throw new DecoderException("Recorded blob without a carrier");
            }
            ByteBuf bytes = Unpooled.wrappedBuffer(blob.get());
            try {
                source.syncBlob().ingest(bytes);
            } finally {
                bytes.release();
            }
            source.flushSyncBlob();
        }
        return true;
    }

    public void loadWithComponents(ValueInput input) {
        if (SyncWire.replayCompat() && hbm$syncRecorded(input)) return;
        super.loadWithComponents(input);
        hbm$syncLoad(input);
    }

    public void loadCustomOnly(ValueInput input) {
        super.loadCustomOnly(input);
        hbm$syncLoad(input);
    }

    public final boolean applyUnitSync(long revision, long base, ByteBuf body) {
        if (!((Object) this instanceof SyncUnitSchema schema)) return false;
        if (revision <= Math.abs(hbm$syncClientUnitRevision)) return true;
        if (base != 0 && base != hbm$syncClientUnitRevision) return false;
        SyncUnitState capture = hbm$syncCapture(schema);
        if (capture == null) {
            if (base == 0) SyncUnitFrame.readInitial(schema, body);
            else SyncUnitFrame.read(schema, body);
        } else if (base == 0) {
            SyncUnitFrame.readUnits(schema, body, true, capture, revision);
            schema.afterInitialSyncUnits();
        } else {
            schema.afterSyncUnits(SyncUnitFrame.readUnits(schema, body, false, capture, revision));
        }
        if (body.isReadable()) throw new DecoderException("Trailing machine sync unit data");
        hbm$syncClientUnitRevision = revision;
        return true;
    }

    public final void syncTo(ServerPlayer player) {
        if (!((Object) this instanceof SyncUnitSchema schema)) return;
        if ((SyncWire.initialLayout(getClass()) & SyncWire.INITIAL_EXTRAS) != 0
                && schema.initialMatchesSyncUnits()) {
            ChunkTrackerIndex.beginInitial(player);
            try {
                player.connection.send(ClientboundBlockEntityDataPacket.create(this));
            } finally {
                ChunkTrackerIndex.endInitial();
            }
            return;
        }
        SyncUnitState.Snapshot publication = hbm$syncUnitSnapshot(schema);
        int type = BuiltInRegistries.BLOCK_ENTITY_TYPE.getId(getType());
        long base = publication.base(0);
        long units = publication.selectedUnits(base);
        PacketWire.sendTo(
                publication.retainFrame(getBlockPos().asLong(), type, base, units), player);
        ChunkTrackerIndex.snapshotSent(player, this, publication.revision());
        if ((Object) this instanceof BlobSynced source) source.syncBlob().sendFull(player);
    }

    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        if (!((Object) this instanceof SyncUnitSchema schema))
            return super.getUpdateTag(registries);
        if (SyncWire.replayCompat() && getLevel() != null && getLevel().isClientSide()) {
            return hbm$syncReceivedTag(registries, schema);
        }
        return hbm$syncUnitUpdateTag(registries, schema);
    }

    private CompoundTag hbm$syncReceivedTag(
            HolderLookup.Provider registries, SyncUnitSchema schema) {
        CompoundTag tag = super.getUpdateTag(registries);
        SyncUnitState state = hbm$syncUnitState;
        SyncUnitState.Snapshot received = state == null ? null : state.snapshot();
        if (received == null) return tag;
        ByteBuf scratch = SyncWire.SCRATCH.get();
        scratch.clear();
        VarLong.write(scratch, received.revision());
        received.writeBody(schema.syncUnitMask(), scratch);
        schema.writeInitialExtras(scratch);
        byte[] bytes = new byte[scratch.readableBytes()];
        scratch.getBytes(scratch.readerIndex(), bytes);
        tag.putByteArray(SyncWire.KEY, bytes);
        return tag;
    }

    private CompoundTag hbm$syncUnitUpdateTag(
            HolderLookup.Provider registries, SyncUnitSchema schema) {
        hbm$syncBind();
        SyncUnitState.Snapshot publication = hbm$syncUnitSnapshot(schema);
        int layout = SyncWire.initialLayout(getClass());
        boolean published = (layout & SyncWire.INITIAL_REPUBLISHES) != 0 || hbm$syncRelays();
        if (hbm$syncInitial != null
                && hbm$syncInitialVersion == hbm$syncVersion
                && (published && (layout & SyncWire.INITIAL_EXTRAS) == 0
                        || (hbm$syncDirty & 2) == 0 && !hbm$syncRelays())) {
            hbm$syncDirty &= ~2;
            ChunkTrackerIndex.initialSnapshot(this, publication, schema.initialMatchesSyncUnits());
            return hbm$syncInitial;
        }
        ByteBuf scratch = SyncWire.SCRATCH.get();
        scratch.clear();
        VarLong.write(scratch, publication.revision());
        if (published) publication.writeBody(schema.syncUnitMask(), scratch);
        else SyncUnitFrame.writeInitial(schema, scratch);
        schema.writeInitialExtras(scratch);
        byte[] bytes = new byte[scratch.readableBytes()];
        scratch.getBytes(scratch.readerIndex(), bytes);
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putByteArray(SyncWire.KEY, bytes);
        hbm$syncDirty &= ~2;
        hbm$syncInitialVersion = hbm$syncVersion;
        ChunkTrackerIndex.initialSnapshot(this, publication, schema.initialMatchesSyncUnits());
        return hbm$syncInitial = tag;
    }

    public Packet<ClientGamePacketListener> getUpdatePacket() {
        if ((Object) this instanceof SyncUnitSchema) syncToTracking();
        return null;
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        hbm$syncRemove();
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        syncWatching(true);
    }

    public void stripPersistent(ValueOutput output) {
        for (String key : persistentKeys()) output.discard(key);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        writePersistent(components);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        readPersistent(components);
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        super.removeComponentsFromTag(output);
        stripPersistent(output);
    }
}
