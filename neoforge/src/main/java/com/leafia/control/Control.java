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

package com.leafia.control;

import com.leafia.blockentity.machine.ControlPanelBlockEntity;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFormatException;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

public abstract class Control implements BudgetedState {
    private static final long VARIABLE_STATE_BASE_HEAP;
    private static final long VARIABLE_STATE_BASE_WIRE;

    static {
        var cost =
                ValueWireCost.EMPTY_COMPOUND
                        .namedEntry("vars")
                        .plus(ValueWireCost.EMPTY_COMPOUND.namedEntry("customvars"));
        VARIABLE_STATE_BASE_HEAP = cost.heapBytes();
        VARIABLE_STATE_BASE_WIRE = cost.wireBytes();
    }

    private UUID id = UUID.randomUUID();
    private String name;
    public final String registryName;
    public final ControlPanel panel;
    private final Object2ObjectLinkedOpenHashMap<String, BlockPos> mutableTaggedLinks =
            new Object2ObjectLinkedOpenHashMap<>();
    public final Map<String, BlockPos> taggedLinks =
            Collections.unmodifiableMap(mutableTaggedLinks);
    private final Map<String, NodeSystem> mutableSendNodeMap =
            new Object2ObjectLinkedOpenHashMap<>();
    public final Map<String, NodeSystem> sendNodeMap =
            Collections.unmodifiableMap(mutableSendNodeMap);
    private final Map<String, NodeSystem> mutableReceiveNodeMap =
            new Object2ObjectLinkedOpenHashMap<>();
    public final Map<String, NodeSystem> receiveNodeMap =
            Collections.unmodifiableMap(mutableReceiveNodeMap);
    private final Map<String, DataValue> variableValues = new Object2ObjectLinkedOpenHashMap<>();
    private final Map<String, ValueKey<?>> variableSchema = new Object2ObjectLinkedOpenHashMap<>();
    public final Map<String, DataValue> vars = Collections.unmodifiableMap(variableValues);
    private final Set<String> customVariableNames = new ObjectOpenHashSet<>();
    public final Set<String> customVarNames = Collections.unmodifiableSet(customVariableNames);
    private final Map<String, DataValue> configurationValues =
            new Object2ObjectLinkedOpenHashMap<>();
    private final Map<String, ValueKey<?>> configurationSchema =
            new Object2ObjectLinkedOpenHashMap<>();
    public final Map<String, DataValue> configMap =
            Collections.unmodifiableMap(configurationValues);
    private float posX;
    private float posY;
    private BlockEntity savedOwner;
    private long variableRevision;
    private long instrumentRevision;
    private final List<RuntimeProblem> runtimeProblems = new ArrayList<>();
    private final List<RuntimeProblem> runtimeProblemsView =
            Collections.unmodifiableList(runtimeProblems);
    private long omittedRuntimeProblems;
    private ValueWireCost variableWireCost;
    private ValueWireCost extraWireCost;
    private final List<ValueWireCost> runtimeProblemPayloadCosts = new ArrayList<>();
    private ValueWireCost runtimeProblemPayloadCost = ValueWireCost.ZERO;
    private final LongArrayList runtimeProblemReportRevisions = new LongArrayList();
    private long runtimeProblemRevision;
    private @Nullable PanelStateLedger stateLedger;
    private long chargedStateHeapBytes;
    private long chargedStateWireBytes;
    private long customNamePayloadBytes = -1;
    private long customNameEntryBytes = -1;
    private long customNameHeapPayloadBytes = -1;
    private long customNameHeapEntryBytes = -1;

    public Control(String name, String registryName, ControlPanel panel) {
        this.name = name;
        this.registryName = registryName;
        this.panel = panel;
        mutableTaggedLinks.defaultReturnValue(BlockPos.ZERO);
    }

    public final UUID id() {
        return id;
    }

    public final String name() {
        return name;
    }

    public final float posX() {
        return posX;
    }

    public final float posY() {
        return posY;
    }

    public final void requireDetachedDefinition() {
        if (stateLedger != null)
            throw new IllegalStateException("Attached instrument declarations are immutable");
        if (panel.controls.contains(this)) panel.requireDetachedDefinition();
    }

    public final void setId(UUID id) {
        requireDetachedDefinition();
        this.id = Objects.requireNonNull(id);
    }

    public final void setName(String name) {
        requireDetachedDefinition();
        if (name.length() > PanelLimits.MAX_TEXT_LENGTH)
            throw new PanelFormatException("Instrument name exceeds its limit");
        this.name = name;
    }

    public final void setPosition(float x, float y) {
        requireDetachedDefinition();
        if (!Float.isFinite(x) || !Float.isFinite(y))
            throw new PanelFormatException("Non-finite instrument position");
        posX = x;
        posY = y;
    }

    public final void setLink(String name, BlockPos position) {
        requireDetachedDefinition();
        if (name.isBlank() || name.length() > PanelLimits.MAX_KEY_LENGTH)
            throw new PanelFormatException("Invalid instrument link name");
        if (!mutableTaggedLinks.containsKey(name)
                && mutableTaggedLinks.size() >= PanelLimits.MAX_LINKS)
            throw new PanelFormatException("Instrument link limit reached");
        mutableTaggedLinks.put(name, position.immutable());
    }

    public final void replaceLinks(Map<String, BlockPos> links) {
        requireDetachedDefinition();
        if (links.size() > PanelLimits.MAX_LINKS)
            throw new PanelFormatException("Instrument link limit reached");
        var replacement = new Object2ObjectLinkedOpenHashMap<String, BlockPos>();
        links.forEach(
                (name, position) -> {
                    if (name.isBlank() || name.length() > PanelLimits.MAX_KEY_LENGTH)
                        throw new PanelFormatException("Invalid instrument link name");
                    replacement.put(name, position.immutable());
                });
        mutableTaggedLinks.clear();
        mutableTaggedLinks.putAll(replacement);
    }

    public final void setGraph(NodeSystem.GraphMode mode, String event, NodeSystem system) {
        requireDetachedDefinition();
        if (system.parent != this)
            throw new IllegalArgumentException("Event graph belongs to another instrument");
        system.configureContext(mode, event);
        (mode == NodeSystem.GraphMode.SEND ? mutableSendNodeMap : mutableReceiveNodeMap)
                .put(event, system);
    }

    public final void clearGraphs() {
        requireDetachedDefinition();
        mutableSendNodeMap.clear();
        mutableReceiveNodeMap.clear();
    }

    public abstract float[] getSize();

    public abstract Control newControl(ControlPanel panel);

    public abstract void populateDefaultNodes(List<ControlEvent> receiveEvents);

    public final void bindOwner(BlockEntity owner) {
        savedOwner = owner;
        sendNodeMap.forEach(
                (event, system) -> {
                    system.configureContext(NodeSystem.GraphMode.SEND, event);
                    system.bindOwner(owner);
                });
        receiveNodeMap.forEach(
                (event, system) -> {
                    system.configureContext(NodeSystem.GraphMode.RECEIVE, event);
                    system.bindOwner(owner);
                });
    }

    protected final void savedStateChanged() {
        if (savedOwner != null) savedOwner.getLevel().blockEntityChanged(savedOwner.getBlockPos());
    }

    public Map<String, DataValue> getConfigs() {
        return configMap;
    }

    public void applyConfigs(Map<String, DataValue> configs) {
        validateConfigs(configs);
        boolean changed = !configMap.equals(configs);
        boolean installed = panel.controls.contains(this);
        if (!installed) {
            installConfigs(configs);
            reserveConfigurationCost(runtimeStateCost());
            if (changed) {
                instrumentRevision++;
                savedStateChanged();
            }
            return;
        }
        if (!changed) return;
        var previousConfigs = new Object2ObjectLinkedOpenHashMap<>(configurationValues);
        var previousStateCost = runtimeStateCost();
        var previousFixed = PanelWireBudget.valueEntries(previousConfigs);
        var replacementFixed = PanelWireBudget.valueEntries(configs);
        var previousRuntime = writeClientState(new CompoundTag());
        var previousReportRevisions = new LongArrayList(runtimeProblemReportRevisions);
        var previewPanel =
                new ControlPanel(
                        panel.parent,
                        panel.height(),
                        panel.angle(),
                        panel.aOffset(),
                        panel.bOffset(),
                        panel.cOffset(),
                        panel.dOffset());
        var preview = newControl(previewPanel);
        preview.applyConfigs(previousConfigs);
        preview.readClientState(previousRuntime);
        preview.applyConfigs(configs);
        if (panel.definitionBound()) {
            preview.setPosition(posX, posY);
            PanelLayout.validateReplacement(panel, this, preview);
        }
        var proposedExtra = preview.runtimeExtraCost();
        panel.admitControlConfiguration(this, proposedExtra);
        var definitionPlan = panel.planConfigurationDefinitionChange(previousConfigs, configs);
        reserveConfigurationCost(
                stateCost(runtimeVariableCost(), proposedExtra, customNameEntriesCost()),
                previousFixed,
                replacementFixed);
        try {
            installConfigs(configs);
            if (!runtimeExtraCost().equals(proposedExtra))
                throw new IllegalStateException(
                        "Instrument runtime shape differs from its validated configuration preview");
        } catch (RuntimeException failure) {
            reserveConfigurationCost(previousStateCost, replacementFixed, previousFixed);
            installConfigs(previousConfigs);
            readClientState(previousRuntime);
            runtimeProblemReportRevisions.clear();
            runtimeProblemReportRevisions.addAll(previousReportRevisions);
            throw failure;
        }
        panel.definitionChangeCommitted(definitionPlan);
        panel.runtimeVariablesCommitted();
        instrumentRevision++;
        if (savedOwner instanceof ControlPanelBlockEntity host)
            host.instrumentConfigurationCommitted(panel);
        else savedStateChanged();
    }

    private void installConfigs(Map<String, DataValue> configs) {
        configurationValues.clear();
        configurationValues.putAll(configs);
        refreshConfigs();
    }

    private void reserveConfigurationCost(ValueWireCost replacement) {
        reserveConfigurationCost(replacement, ValueWireCost.ZERO, ValueWireCost.ZERO);
    }

    private void reserveConfigurationCost(
            ValueWireCost replacement,
            ValueWireCost previousFixed,
            ValueWireCost replacementFixed) {
        try {
            if (stateLedger == null) PanelStateLedger.requireIndividual(replacement);
            else {
                stateLedger.replaceCostAndEnvelope(
                        chargedStateCost(), replacement, previousFixed, replacementFixed);
                cacheStateCharge(replacement);
            }
        } catch (EndpointRefusalException refusal) {
            if (refusal.code() != ControlProblem.VM_STATE_BUDGET) throw refusal;
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    EditPath.of(EditPath.Field.CONFIGURATION),
                    "Instrument configuration exceeds the persisted runtime state budget",
                    refusal);
        }
    }

    private void validateConfigs(Map<String, DataValue> configs) {
        if (!configs.keySet().equals(configurationSchema.keySet()))
            throw new PanelFormatException("Invalid config keys for " + registryName);
        for (var entry : configs.entrySet()) {
            DataValue value = entry.getValue();
            configurationSchema.get(entry.getKey()).type().check(value);
        }
    }

    public void refreshConfigs() {
        onConfigMapChanged();
        extraWireCost = null;
    }

    protected void onConfigMapChanged() {}

    public List<String> getOutEvents() {
        return List.of();
    }

    public List<String> getInEvents() {
        return List.of("tick", "initialize", "redstone_input");
    }

    public AABB getBoundingBox() {
        float[] size = getSize();
        float width = size[0];
        float length = size[1];
        return new AABB(-width / 2, 0, -length / 2, width / 2, size[2], length / 2)
                .move(
                        posX + (width > 1 ? Math.abs(1 - width) / 2 : (width - 1) / 2),
                        0,
                        posY + (length > 1 ? Math.abs(1 - length) / 2 : (length - 1) / 2));
    }

    public float[] getBox() {
        float[] box = new float[4];
        fillBox(box);
        return box;
    }

    public void fillBox(float[] box) {
        float[] size = getSize();
        box[0] = posX;
        box[1] = posY;
        box[2] = posX + size[0];
        box[3] = posY + size[1];
    }

    public void receiveEvent(ControlEvent event) {
        NodeSystem system = receiveNodeMap.get(event.name);
        if (system != null) {
            system.configureContext(NodeSystem.GraphMode.RECEIVE, event.name);
            system.receiveEvent(panel, this, event);
        }
    }

    public DataValue getVar(String name) {
        DataValue value = variableValues.get(name);
        if (value == null) throw new PanelFormatException("Unknown instrument variable: " + name);
        return value;
    }

    public final <T extends DataValue> void declareVariable(ValueKey<T> key, T initial) {
        requireDetachedDefinition();
        if (variableSchema.putIfAbsent(key.name(), key) != null)
            throw new IllegalStateException("Duplicate variable: " + key.name());
        variableValues.put(key.name(), key.type().check(initial));
        variableWireCost = null;
    }

    public final <T extends DataValue> void declareVariable(ValueKey<T> key) {
        declareVariable(key, key.initial());
    }

    public final <T extends DataValue> T getVar(ValueKey<T> key) {
        return key.type().check(getVar(key.name()));
    }

    public final long variableRevision() {
        return variableRevision;
    }

    public final long instrumentRevision() {
        return instrumentRevision;
    }

    public final <T extends DataValue> void setVar(ValueKey<T> key, T value) {
        setVariableDynamic(key.name(), key.type().check(value));
    }

    public final void setVariableDynamic(String name, DataValue value) {
        ValueKey<?> declared = variableSchema.get(name);
        if (declared != null) declared.type().check(value);
        else if (!customVariableNames.contains(name))
            throw new PanelFormatException("Unknown instrument variable: " + name);
        DataValue previous = getVar(name);
        if (!ValueType.of(previous).accepts(value))
            throw new PanelFormatException("Variable type changed: " + name);
        if (value.equals(previous)) return;
        var proposed =
                runtimeVariableCost()
                        .minus(PanelWireBudget.valueEntry(name, previous))
                        .plus(PanelWireBudget.valueEntry(name, value));
        panel.admitControlVariables(this, proposed);
        reserveStateCost(stateCost(proposed, runtimeExtraCost(), customNameEntriesCost()));
        variableValues.put(name, value);
        variableWireCost = proposed;
        variableRevision++;
        instrumentRevision++;
        savedStateChanged();
        panel.runtimeVariablesCommitted();
    }

    public final void addCustomVariable(String name, DataValue value) {
        if (variableValues.containsKey(name)
                || name.isBlank()
                || name.length() > PanelLimits.MAX_KEY_LENGTH)
            throw new PanelFormatException("Duplicate or invalid variable: " + name);
        if (variableValues.size() >= PanelLimits.MAX_VARIABLES)
            throw new DataValueFormatException(
                    "Instrument variable count exceeds its runtime limit");
        var proposed = runtimeVariableCost().plus(PanelWireBudget.valueEntry(name, value));
        panel.admitControlVariables(this, proposed);
        var nameCost = customNamePayload(name);
        var customCost =
                customNameCost(
                        Math.addExact(customNamePayloadWireBytes(), nameCost.wireBytes()),
                        Math.addExact(customNamePayloadHeapBytes(), nameCost.heapBytes()),
                        customVariableNames.size() + 1);
        var definitionPlan =
                panel.planLocalDefinitionChange(
                        this, name, null, value, customNameEntriesCost(), customCost.entryCost());
        reserveStateCost(stateCost(proposed, runtimeExtraCost(), customCost.entryCost()));
        customVariableNames.add(name);
        cacheCustomNameCost(customCost);
        variableValues.put(name, value);
        variableWireCost = proposed;
        panel.definitionChangeCommitted(definitionPlan);
        variableRevision++;
        instrumentRevision++;
        savedStateChanged();
        panel.runtimeVariablesCommitted();
    }

    public final void removeCustomVariable(String name) {
        if (!customVariableNames.contains(name))
            throw new PanelFormatException("Cannot remove built-in variable: " + name);
        PanelEditValidation.requireVariableChange(panel, this, name, null);
        var proposed =
                runtimeVariableCost()
                        .minus(PanelWireBudget.valueEntry(name, variableValues.get(name)));
        var nameCost = customNamePayload(name);
        var customCost =
                customNameCost(
                        Math.subtractExact(customNamePayloadWireBytes(), nameCost.wireBytes()),
                        Math.subtractExact(customNamePayloadHeapBytes(), nameCost.heapBytes()),
                        customVariableNames.size() - 1);
        var definitionPlan =
                panel.planLocalDefinitionChange(
                        this,
                        name,
                        variableValues.get(name),
                        null,
                        customNameEntriesCost(),
                        customCost.entryCost());
        reserveStateCost(stateCost(proposed, runtimeExtraCost(), customCost.entryCost()));
        customVariableNames.remove(name);
        cacheCustomNameCost(customCost);
        variableValues.remove(name);
        variableWireCost = proposed;
        panel.definitionChangeCommitted(definitionPlan);
        variableRevision++;
        instrumentRevision++;
        savedStateChanged();
    }

    final ValueWireCost runtimeVariableCost() {
        if (variableWireCost == null)
            variableWireCost = PanelWireBudget.valueEntries(variableValues);
        return variableWireCost;
    }

    final ValueWireCost runtimeDiagnosticCost() {
        return runtimeProblemPayloadCost.plus(
                PanelWireBudget.problemKeySeriesCost(runtimeProblems.size()));
    }

    final ValueWireCost runtimeExtraCost() {
        if (extraWireCost == null)
            extraWireCost = PanelWireBudget.runtimeExtraFields(writeClientState(new CompoundTag()));
        return extraWireCost;
    }

    @Override
    public final ValueWireCost runtimeStateCost() {
        return stateCost(runtimeVariableCost(), runtimeExtraCost(), customNameEntriesCost());
    }

    private static ValueWireCost stateCost(
            ValueWireCost variables, ValueWireCost extras, ValueWireCost customNames) {
        return new ValueWireCost(
                Math.addExact(
                        VARIABLE_STATE_BASE_HEAP,
                        Math.addExact(
                                customNames.heapBytes(),
                                Math.addExact(variables.heapBytes(), extras.heapBytes()))),
                Math.addExact(
                        VARIABLE_STATE_BASE_WIRE,
                        Math.addExact(
                                customNames.wireBytes(),
                                Math.addExact(variables.wireBytes(), extras.wireBytes()))));
    }

    record CustomNameCost(
            long payloadBytes, long entryBytes, long heapPayloadBytes, long heapEntryBytes) {
        ValueWireCost entryCost() {
            return new ValueWireCost(heapEntryBytes, entryBytes);
        }
    }

    private static ValueWireCost customNamePayload(String name) {
        return ValueWireCost.measure(StringTag.valueOf(name));
    }

    private static CustomNameCost customNameCost(
            long payloadBytes, long heapPayloadBytes, int count) {
        var keys = PanelWireBudget.customNameKeySeriesCost(count);
        return new CustomNameCost(
                payloadBytes,
                Math.addExact(payloadBytes, keys.wireBytes()),
                heapPayloadBytes,
                Math.addExact(heapPayloadBytes, keys.heapBytes()));
    }

    private static CustomNameCost customNameCost(Set<String> names) {
        long payload = 0;
        long heap = 0;
        for (var name : names) {
            var cost = customNamePayload(name);
            payload = Math.addExact(payload, cost.wireBytes());
            heap = Math.addExact(heap, cost.heapBytes());
        }
        return customNameCost(payload, heap, names.size());
    }

    private CustomNameCost customNameCostFor(Set<String> names) {
        long payload = customNamePayloadWireBytes();
        long heap = customNamePayloadHeapBytes();
        if (names.equals(customVariableNames))
            return new CustomNameCost(
                    payload, customNameEntriesWireBytes(), heap, customNameHeapEntryBytes);
        for (var previous : customVariableNames)
            if (!names.contains(previous)) {
                var cost = customNamePayload(previous);
                payload = Math.subtractExact(payload, cost.wireBytes());
                heap = Math.subtractExact(heap, cost.heapBytes());
            }
        for (var added : names)
            if (!customVariableNames.contains(added)) {
                var cost = customNamePayload(added);
                payload = Math.addExact(payload, cost.wireBytes());
                heap = Math.addExact(heap, cost.heapBytes());
            }
        return customNameCost(payload, heap, names.size());
    }

    private long customNamePayloadWireBytes() {
        if (customNamePayloadBytes < 0) cacheCustomNameCost(customNameCost(customVariableNames));
        return customNamePayloadBytes;
    }

    private long customNamePayloadHeapBytes() {
        if (customNameHeapPayloadBytes < 0)
            cacheCustomNameCost(customNameCost(customVariableNames));
        return customNameHeapPayloadBytes;
    }

    private long customNameEntriesWireBytes() {
        if (customNameEntryBytes < 0) cacheCustomNameCost(customNameCost(customVariableNames));
        return customNameEntryBytes;
    }

    private ValueWireCost customNameEntriesCost() {
        if (customNameEntryBytes < 0) cacheCustomNameCost(customNameCost(customVariableNames));
        return new ValueWireCost(customNameHeapEntryBytes, customNameEntryBytes);
    }

    private void cacheCustomNameCost(CustomNameCost cost) {
        customNamePayloadBytes = cost.payloadBytes();
        customNameEntryBytes = cost.entryBytes();
        customNameHeapPayloadBytes = cost.heapPayloadBytes();
        customNameHeapEntryBytes = cost.heapEntryBytes();
    }

    @Override
    public final void bindStateLedger(@Nullable PanelStateLedger replacement) {
        if (stateLedger == replacement) return;
        var cost = runtimeStateCost();
        if (replacement != null) replacement.addCost(cost);
        if (stateLedger != null) stateLedger.releaseCost(chargedStateCost());
        stateLedger = replacement;
        cacheStateCharge(replacement == null ? ValueWireCost.ZERO : cost);
    }

    final ValueWireCost chargedStateCost() {
        return new ValueWireCost(chargedStateHeapBytes, chargedStateWireBytes);
    }

    final boolean boundToStateLedger(PanelStateLedger expected) {
        return stateLedger == expected;
    }

    private void cacheStateCharge(ValueWireCost cost) {
        chargedStateHeapBytes = cost.heapBytes();
        chargedStateWireBytes = cost.wireBytes();
    }

    final void reserveStateCost(ValueWireCost replacement) {
        if (stateLedger == null) PanelStateLedger.requireIndividual(replacement);
        else {
            stateLedger.replaceCost(chargedStateCost(), replacement);
            cacheStateCharge(replacement);
        }
    }

    final void stateBatchCommitted() {
        if (stateLedger != null) cacheStateCharge(runtimeStateCost());
    }

    public final <T extends DataValue> void declareConfig(ValueKey<T> key, T initial) {
        requireDetachedDefinition();
        if (configurationSchema.putIfAbsent(key.name(), key) != null)
            throw new IllegalStateException("Duplicate config: " + key.name());
        configurationValues.put(key.name(), key.type().check(initial));
    }

    public final <T extends DataValue> void declareConfig(ValueKey<T> key) {
        declareConfig(key, key.initial());
    }

    public final <T extends DataValue> T getConfig(ValueKey<T> key) {
        return key.type().check(configurationValues.get(key.name()));
    }

    public final void setConfigDynamic(String name, DataValue value) {
        var replacement = new Object2ObjectLinkedOpenHashMap<>(configurationValues);
        replacement.put(name, value);
        applyConfigs(replacement);
    }

    public DataValue getGlobalVar(String name) {
        return panel.getVar(name);
    }

    public final List<RuntimeProblem> runtimeProblems() {
        return runtimeProblemsView;
    }

    public final long omittedRuntimeProblems() {
        return omittedRuntimeProblems;
    }

    public final long runtimeProblemRevision() {
        return runtimeProblemRevision;
    }

    public final void reportRuntimeProblem(
            UUID nodeId,
            String graph,
            String event,
            int receiverIndex,
            EndpointRefusalException refusal) {
        reportRuntimeProblem(nodeId, graph, event, receiverIndex, refusal.code(), refusal.detail());
    }

    public final void reportRuntimeProblem(
            UUID nodeId,
            String graph,
            String event,
            int receiverIndex,
            GraphEvaluationException problem) {
        reportRuntimeProblem(nodeId, graph, event, receiverIndex, problem.code(), problem.detail());
    }

    private void reportRuntimeProblem(
            UUID nodeId,
            String graph,
            String event,
            int receiverIndex,
            ControlProblem code,
            String detail) {
        long reportedRevision = ++runtimeProblemRevision;
        var replacement = new RuntimeProblem(nodeId, graph, event, receiverIndex, code, detail);
        for (int index = 0; index < runtimeProblems.size(); index++) {
            RuntimeProblem previous = runtimeProblems.get(index);
            if (!previous.graph().equals(graph) || previous.receiverIndex() != receiverIndex)
                continue;
            runtimeProblemReportRevisions.set(index, reportedRevision);
            if (previous.equals(replacement)) return;
            var payload = PanelWireBudget.problemPayloadCost(replacement);
            var proposedPayload =
                    runtimeProblemPayloadCost
                            .minus(runtimeProblemPayloadCosts.get(index))
                            .plus(payload);
            var proposed =
                    proposedPayload.plus(
                            PanelWireBudget.problemKeySeriesCost(runtimeProblems.size()));
            if (!panel.acceptsDiagnosticChange(this, proposed)) {
                runtimeProblemOmitted();
                return;
            }
            runtimeProblems.set(index, replacement);
            runtimeProblemPayloadCosts.set(index, payload);
            runtimeProblemPayloadCost = proposedPayload;
            return;
        }
        if (runtimeProblems.size() >= PanelLimits.MAX_RUNTIME_PROBLEMS) {
            runtimeProblemOmitted();
            return;
        }
        var payload = PanelWireBudget.problemPayloadCost(replacement);
        var proposedPayload = runtimeProblemPayloadCost.plus(payload);
        var proposed =
                proposedPayload.plus(
                        PanelWireBudget.problemKeySeriesCost(runtimeProblems.size() + 1));
        if (!panel.acceptsDiagnosticChange(this, proposed)) {
            runtimeProblemOmitted();
            return;
        }
        runtimeProblems.add(replacement);
        runtimeProblemPayloadCosts.add(payload);
        runtimeProblemReportRevisions.add(reportedRevision);
        runtimeProblemPayloadCost = proposedPayload;
    }

    private void runtimeProblemOmitted() {
        if (omittedRuntimeProblems < Long.MAX_VALUE) omittedRuntimeProblems++;
    }

    private void removeRuntimeProblem(int index) {
        runtimeProblems.remove(index);
        runtimeProblemPayloadCost =
                runtimeProblemPayloadCost.minus(runtimeProblemPayloadCosts.remove(index));
        runtimeProblemReportRevisions.removeLong(index);
    }

    final boolean omitLastRuntimeProblem() {
        if (runtimeProblems.isEmpty()) return false;
        removeRuntimeProblem(runtimeProblems.size() - 1);
        runtimeProblemOmitted();
        return true;
    }

    public final void runtimeGraphSucceeded(String graph, int receiverIndex) {
        runtimeGraphSucceeded(graph, receiverIndex, runtimeProblemRevision);
    }

    public final void runtimeGraphSucceeded(String graph, int receiverIndex, long startedRevision) {
        for (int index = runtimeProblems.size() - 1; index >= 0; index--) {
            RuntimeProblem problem = runtimeProblems.get(index);
            if (problem.receiverIndex() == receiverIndex
                    && problem.graph().equals(graph)
                    && runtimeProblemReportRevisions.getLong(index) <= startedRevision)
                removeRuntimeProblem(index);
        }
        if (runtimeProblems.isEmpty() && runtimeProblemRevision <= startedRevision)
            omittedRuntimeProblems = 0;
    }

    public CompoundTag writeClientState(CompoundTag tag) {
        tag.put("vars", writeDataMap(vars));
        CompoundTag problems = new CompoundTag();
        for (int index = 0; index < runtimeProblems.size(); index++) {
            problems.put("problem" + index, PanelWireBudget.problemTag(runtimeProblems.get(index)));
        }
        tag.put("problems", problems);
        tag.putLong("omittedProblems", omittedRuntimeProblems);
        return tag;
    }

    public void readClientState(CompoundTag tag) {
        var decoded = decodeRuntimeState(tag);
        var definitionPlan = panel.planRuntimeDefinitionChange(this, decoded);
        panel.admitRuntimeState(this, decoded);
        applyRuntimeState(decoded);
        panel.definitionChangeCommitted(definitionPlan);
    }

    protected InstrumentRuntimeSnapshot decodeExtraRuntime(CompoundTag tag) {
        return InstrumentRuntimeSnapshot.None.INSTANCE;
    }

    protected void applyExtraRuntime(InstrumentRuntimeSnapshot state) {
        if (state != InstrumentRuntimeSnapshot.None.INSTANCE)
            throw new IllegalStateException("Unexpected instrument runtime state");
    }

    record RuntimeState(
            Map<String, DataValue> variables,
            List<RuntimeProblem> problems,
            long omitted,
            ValueWireCost variableCost,
            List<ValueWireCost> problemPayloadCosts,
            ValueWireCost problemPayloadCost,
            ValueWireCost extraCost,
            InstrumentRuntimeSnapshot extraState,
            Set<String> customNames,
            CustomNameCost customNameCost) {
        ValueWireCost diagnosticCost() {
            return problemPayloadCost.plus(PanelWireBudget.problemKeySeriesCost(problems.size()));
        }

        ValueWireCost ownedStateCost() {
            return stateCost(variableCost, extraCost, customNameCost.entryCost());
        }

        ValueWireCost definitionVariableCost() {
            return ControlPanel.definitionVariableEntries(variables)
                    .plus(customNameCost.entryCost());
        }
    }

    RuntimeState decodeRuntimeState(CompoundTag tag) {
        var extraState = decodeExtraRuntime(tag);
        var incomingVariables = readDataMap(PanelTagRead.compound(tag, "vars"));
        List<RuntimeProblem> incomingProblems = new ArrayList<>();
        CompoundTag problems = PanelTagRead.compound(tag, "problems");
        if (problems.size() > PanelLimits.MAX_RUNTIME_PROBLEMS)
            throw new PanelFormatException(
                    "Panel runtime problem count exceeds " + PanelLimits.MAX_RUNTIME_PROBLEMS);
        for (int index = 0; index < problems.size(); index++) {
            CompoundTag data = PanelTagRead.compound(problems, "problem" + index);
            incomingProblems.add(
                    new RuntimeProblem(
                            PanelTagRead.uuid(data, "node"),
                            PanelTagRead.text(data, "graph"),
                            PanelTagRead.text(data, "event"),
                            PanelTagRead.integer(data, "receiver"),
                            ControlProblem.fromId(PanelTagRead.text(data, "code")),
                            PanelTagRead.text(data, "detail")));
        }
        var incomingCustomNames = runtimeCustomNames(incomingVariables);
        long omitted = PanelTagRead.longValue(tag, "omittedProblems");
        if (omitted < 0)
            throw new PanelFormatException("Invalid runtime diagnostic overflow count");
        var variableCost = PanelWireBudget.valueEntries(incomingVariables);
        PanelWireBudget.requireVariables(variableCost, EditPath.of(EditPath.Field.VARIABLES));
        var payloadCosts = new ArrayList<ValueWireCost>(incomingProblems.size());
        var payloadCost = ValueWireCost.ZERO;
        for (var problem : incomingProblems) {
            var cost = PanelWireBudget.problemPayloadCost(problem);
            payloadCosts.add(cost);
            payloadCost = payloadCost.plus(cost);
        }
        var diagnosticCost =
                payloadCost.plus(PanelWireBudget.problemKeySeriesCost(incomingProblems.size()));
        if (!PanelWireBudget.acceptsDiagnostics(diagnosticCost))
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    EditPath.of(EditPath.Field.DOCUMENT),
                    "Runtime diagnostic state exceeds its NBT budget");
        return new RuntimeState(
                Collections.unmodifiableMap(incomingVariables),
                List.copyOf(incomingProblems),
                omitted,
                variableCost,
                List.copyOf(payloadCosts),
                payloadCost,
                PanelWireBudget.runtimeExtraFields(tag),
                extraState,
                incomingCustomNames,
                customNameCostFor(incomingCustomNames));
    }

    void applyRuntimeState(RuntimeState state) {
        boolean visibleChanged =
                !variableValues.equals(state.variables())
                        || state.extraState() != InstrumentRuntimeSnapshot.None.INSTANCE;
        customVariableNames.clear();
        customVariableNames.addAll(state.customNames());
        cacheCustomNameCost(state.customNameCost());
        variableValues.clear();
        variableValues.putAll(state.variables());
        variableWireCost = state.variableCost();
        runtimeProblems.clear();
        runtimeProblems.addAll(state.problems());
        runtimeProblemPayloadCosts.clear();
        runtimeProblemPayloadCosts.addAll(state.problemPayloadCosts());
        runtimeProblemReportRevisions.clear();
        for (int index = 0; index < state.problems().size(); index++)
            runtimeProblemReportRevisions.add(0);
        runtimeProblemPayloadCost = state.problemPayloadCost();
        extraWireCost = state.extraCost();
        omittedRuntimeProblems = state.omitted();
        applyExtraRuntime(state.extraState());
        stateBatchCommitted();
        if (visibleChanged) instrumentRevision++;
    }

    private Set<String> runtimeCustomNames(Map<String, DataValue> incoming) {
        PanelEditValidation.requireVariableChanges(panel, this, variableValues, incoming);
        if (!incoming.keySet().containsAll(variableSchema.keySet()))
            throw new PanelFormatException(
                    "Missing built-in runtime variables for " + registryName);
        var custom = new ObjectOpenHashSet<String>();
        for (var entry : incoming.entrySet()) {
            var declared = variableSchema.get(entry.getKey());
            if (declared == null) custom.add(entry.getKey());
            else declared.type().check(entry.getValue());
        }
        return Set.copyOf(custom);
    }

    record EditorVariables(
            Map<String, DataValue> values,
            Set<String> customNames,
            ValueWireCost cost,
            CustomNameCost customNameCost) {
        ValueWireCost ownedStateCost(ValueWireCost extras) {
            return stateCost(cost, extras, customNameCost.entryCost());
        }

        ValueWireCost definitionVariableCost() {
            return ControlPanel.definitionVariableEntries(values).plus(customNameCost.entryCost());
        }
    }

    final ValueWireCost definitionVariableCost() {
        return ControlPanel.definitionVariableEntries(variableValues).plus(customNameEntriesCost());
    }

    final EditorVariables prepareEditorVariables(Map<String, DataValue> incoming) {
        var custom = runtimeCustomNames(incoming);
        var cost = PanelWireBudget.valueEntries(incoming);
        PanelWireBudget.requireVariables(cost, EditPath.of(EditPath.Field.VARIABLES));
        return new EditorVariables(
                Collections.unmodifiableMap(new Object2ObjectLinkedOpenHashMap<>(incoming)),
                custom,
                cost,
                customNameCostFor(custom));
    }

    final void installEditorVariables(EditorVariables incoming) {
        boolean changed = !variableValues.equals(incoming.values());
        customVariableNames.clear();
        customVariableNames.addAll(incoming.customNames());
        cacheCustomNameCost(incoming.customNameCost());
        variableValues.clear();
        variableValues.putAll(incoming.values());
        variableWireCost = incoming.cost();
        stateBatchCommitted();
        if (changed) {
            variableRevision++;
            instrumentRevision++;
            savedStateChanged();
        }
    }

    public CompoundTag writeToNBT(CompoundTag tag) {
        tag.putString("id", id.toString());
        tag.putString("name", registryName);
        tag.putString("myName", name);
        tag.put("vars", writeDataMap(vars));
        CompoundTag sendNodes = new CompoundTag();
        sendNodeMap.forEach(
                (event, system) -> sendNodes.put(event, system.writeToNBT(new CompoundTag())));
        tag.put("SN", sendNodes);
        CompoundTag receiveNodes = new CompoundTag();
        receiveNodeMap.forEach(
                (event, system) -> receiveNodes.put(event, system.writeToNBT(new CompoundTag())));
        tag.put("RN", receiveNodes);
        CompoundTag customNames = new CompoundTag();
        int index = 0;
        for (String customName : customVariableNames)
            customNames.putString("var" + index++, customName);
        tag.put("customvars", customNames);
        CompoundTag links = new CompoundTag();
        taggedLinks.forEach(
                (link, position) ->
                        links.putIntArray(
                                link,
                                new int[] {position.getX(), position.getY(), position.getZ()}));
        tag.put("taglnk", links);
        tag.putFloat("X", posX);
        tag.putFloat("Y", posY);
        tag.put("configs", writeDataMap(configMap));
        return tag;
    }

    public void readFromNBT(CompoundTag tag) {
        readFromNBT(tag, new PanelReadBudget());
    }

    public void readFromNBT(CompoundTag tag, PanelReadBudget budget) {
        requireDetachedDefinition();
        bindOwner(null);
        runtimeProblems.clear();
        runtimeProblemPayloadCosts.clear();
        runtimeProblemReportRevisions.clear();
        runtimeProblemPayloadCost = ValueWireCost.ZERO;
        omittedRuntimeProblems = 0;
        id = PanelTagRead.uuid(tag, "id");
        name = PanelTagRead.text(tag, "myName");
        Map<String, DataValue> loadedVariables = readDataMap(PanelTagRead.compound(tag, "vars"));
        mutableSendNodeMap.clear();
        mutableReceiveNodeMap.clear();
        customVariableNames.clear();
        customNamePayloadBytes = -1;
        customNameEntryBytes = -1;
        customNameHeapPayloadBytes = -1;
        customNameHeapEntryBytes = -1;
        mutableTaggedLinks.clear();
        CompoundTag customNames = PanelTagRead.compound(tag, "customvars");
        if (customNames.size() > PanelLimits.MAX_VARIABLES)
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    EditPath.of(EditPath.Field.CUSTOM_VARIABLES),
                    "Saved custom variable count exceeds its limit");
        for (int index = 0; index < customNames.size(); index++) {
            var custom = PanelTagRead.text(customNames, "var" + index);
            if (custom.isBlank()
                    || custom.length() > PanelLimits.MAX_KEY_LENGTH
                    || !customVariableNames.add(custom))
                throw new PanelFormatException(
                        EditError.INVALID_VALUE,
                        EditPath.of(EditPath.Field.CUSTOM_VARIABLES).element(index),
                        "Saved custom variable name is invalid or duplicated");
        }
        readVariables(loadedVariables);
        CompoundTag links = PanelTagRead.compound(tag, "taglnk");
        for (String link : links.keySet()) {
            int[] position = PanelTagRead.integers(links, link);
            if (position.length != 3)
                throw new PanelFormatException(
                        EditError.INVALID_VALUE,
                        EditPath.of(EditPath.Field.LINKS).entry(link),
                        "Control link requires three coordinates");
            setLink(link, new BlockPos(position[0], position[1], position[2]));
        }
        CompoundTag sendNodes = PanelTagRead.compound(tag, "SN");
        for (String event : sendNodes.keySet()) {
            NodeSystem system = new NodeSystem(this, NodeSystem.GraphMode.SEND, event);
            setGraph(NodeSystem.GraphMode.SEND, event, system);
            system.readFromNBT(PanelTagRead.compound(sendNodes, event), budget);
        }
        CompoundTag receiveNodes = PanelTagRead.compound(tag, "RN");
        for (String event : receiveNodes.keySet()) {
            NodeSystem system = new NodeSystem(this, NodeSystem.GraphMode.RECEIVE, event);
            setGraph(NodeSystem.GraphMode.RECEIVE, event, system);
            system.readFromNBT(PanelTagRead.compound(receiveNodes, event), budget);
        }
        posX = PanelTagRead.number(tag, "X");
        posY = PanelTagRead.number(tag, "Y");
        Map<String, DataValue> configs = readDataMap(PanelTagRead.compound(tag, "configs"));
        validateConfigs(configs);
        configurationValues.clear();
        configurationValues.putAll(configs);
        extraWireCost = null;
    }

    private void readVariables(Map<String, DataValue> loaded) {
        validateVariables(loaded);
        variableValues.clear();
        variableValues.putAll(loaded);
        variableWireCost = null;
    }

    private void validateVariables(Map<String, DataValue> loaded) {
        for (String custom : customVariableNames)
            if (variableSchema.containsKey(custom))
                throw new PanelFormatException("Built-in variable marked custom: " + custom);
        if (!loaded.keySet().containsAll(variableSchema.keySet()))
            throw new PanelFormatException("Missing built-in variables for " + registryName);
        if (!loaded.keySet().containsAll(customVariableNames))
            throw new PanelFormatException("Saved custom variable has no value");
        for (var entry : loaded.entrySet()) {
            var schema = variableSchema.get(entry.getKey());
            if (schema != null) schema.type().check(entry.getValue());
            else if (!customVariableNames.contains(entry.getKey()))
                throw new PanelFormatException("Undeclared variable: " + entry.getKey());
        }
    }

    static CompoundTag writeDataMap(Map<String, DataValue> values) {
        CompoundTag tag = new CompoundTag();
        values.forEach((key, value) -> tag.put(key, value.writeToNBT()));
        return tag;
    }

    static Map<String, DataValue> readDataMap(CompoundTag tag) {
        if (tag.size() > PanelLimits.MAX_VARIABLES)
            throw new PanelFormatException("Variable map exceeds " + PanelLimits.MAX_VARIABLES);
        Map<String, DataValue> values = new Object2ObjectLinkedOpenHashMap<>();
        for (String key : tag.keySet()) {
            if (key.isBlank() || key.length() > PanelLimits.MAX_KEY_LENGTH)
                throw new PanelFormatException("Invalid variable key");
            values.put(key, DataValue.newFromNBT(tag.get(key)));
        }
        return values;
    }
}
