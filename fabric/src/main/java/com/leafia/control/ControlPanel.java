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

import com.leafia.control.nodes.ValuePrototype;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFormatException;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

public class ControlPanel implements BudgetedState {
    private static final long GLOBAL_STATE_BASE_HEAP;
    private static final long GLOBAL_STATE_BASE_WIRE;

    static {
        var cost = ValueWireCost.EMPTY_COMPOUND.namedEntry("globalvars");
        GLOBAL_STATE_BASE_HEAP = cost.heapBytes();
        GLOBAL_STATE_BASE_WIRE = cost.wireBytes();
    }

    public final ControlProvider parent;
    private final List<Control> mutableControls = new ArrayList<>();
    public final List<Control> controls = Collections.unmodifiableList(mutableControls);
    private final Map<String, DataValue> globalValues = new Object2ObjectLinkedOpenHashMap<>();
    public final Map<String, DataValue> globalVars = Collections.unmodifiableMap(globalValues);
    private float height;
    private float angle;
    private float a_off;
    private float b_off;
    private float c_off;
    private float d_off;
    private BlockEntity savedOwner;
    private long variableRevision;
    private ValueWireCost globalVariableWireCost;
    private @Nullable PanelStateLedger stateLedger;
    private long chargedStateHeapBytes;
    private long chargedStateWireBytes;
    private long definitionHeapBytes = -1;
    private long definitionWireBytes;
    private long definitionPrefixBytes;

    public ControlPanel(
            ControlProvider parent,
            float height,
            float angle,
            float a_off,
            float b_off,
            float c_off,
            float d_off) {
        this.parent = parent;
        this.height = height;
        this.angle = angle;
        this.a_off = a_off;
        this.b_off = b_off;
        this.c_off = c_off;
        this.d_off = d_off;
    }

    public final float height() {
        return height;
    }

    public final float angle() {
        return angle;
    }

    public final float aOffset() {
        return a_off;
    }

    public final float bOffset() {
        return b_off;
    }

    public final float cOffset() {
        return c_off;
    }

    public final float dOffset() {
        return d_off;
    }

    public final boolean definitionBound() {
        return definitionHeapBytes >= 0;
    }

    public final void requireDetachedDefinition() {
        if (definitionBound() || stateLedger != null)
            throw new IllegalStateException(
                    "Published panel structure is replaced through a validated definition");
    }

    public final void addControl(Control control) {
        addControl(mutableControls.size(), control);
    }

    public final void addControl(int index, Control control) {
        requireDetachedDefinition();
        if (control.panel != this || mutableControls.contains(control))
            throw new IllegalArgumentException("Instrument must be uniquely owned by this panel");
        if (mutableControls.size() >= PanelLimits.MAX_CONTROLS)
            throw new PanelFormatException("Panel control limit reached");
        mutableControls.add(index, control);
    }

    public final boolean removeControl(Control control) {
        requireDetachedDefinition();
        return mutableControls.remove(control);
    }

    public final void clearControls() {
        requireDetachedDefinition();
        mutableControls.clear();
    }

    public final void setGeometry(float height, float angle, float a, float b, float c, float d) {
        requireDetachedDefinition();
        this.height = height;
        this.angle = angle;
        a_off = a;
        b_off = b;
        c_off = c;
        d_off = d;
    }

    public final void validateGeometry(
            float height, float angle, float a, float b, float c, float d) {
        var preview = new ControlPanel(parent, height, angle, a, b, c, d);
        preview.mutableControls.addAll(controls);
        PanelEditValidation.validateGeometryAndLayout(preview);
    }

    public void bindOwner(BlockEntity owner) {
        savedOwner = owner;
        controls.forEach(control -> control.bindOwner(owner));
    }

    public CompoundTag writeToNBT(CompoundTag tag) {
        tag.put("globalvars", Control.writeDataMap(globalVars));
        CompoundTag serializedControls = new CompoundTag();
        for (int index = 0; index < controls.size(); index++) {
            serializedControls.put(
                    "control" + index, controls.get(index).writeToNBT(new CompoundTag()));
        }
        tag.put("controls", serializedControls);
        tag.putFloat("height", height);
        tag.putFloat("angle", angle);
        tag.putFloat("a_offset", a_off);
        tag.putFloat("b_offset", b_off);
        tag.putFloat("c_offset", c_off);
        tag.putFloat("d_offset", d_off);
        return tag;
    }

    public CompoundTag writeClientState(CompoundTag tag) {
        validateRuntimeBudget();
        tag.put("globalvars", Control.writeDataMap(globalVars));
        tag.putInt("count", controls.size());
        for (int index = 0; index < controls.size(); index++) {
            tag.put("control" + index, controls.get(index).writeClientState(new CompoundTag()));
        }
        return tag;
    }

    public void readClientState(CompoundTag tag) {
        if (PanelTagRead.integer(tag, "count") != controls.size()) {
            throw new IllegalStateException(
                    "Control runtime state does not match its configuration");
        }
        var incomingGlobals = Control.readDataMap(PanelTagRead.compound(tag, "globalvars"));
        PanelEditValidation.requireVariableChanges(this, null, globalValues, incomingGlobals);
        var incomingControls = new ArrayList<Control.RuntimeState>(controls.size());
        for (int index = 0; index < controls.size(); index++) {
            incomingControls.add(
                    controls.get(index)
                            .decodeRuntimeState(PanelTagRead.compound(tag, "control" + index)));
        }
        var incomingGlobalCost = PanelWireBudget.valueEntries(incomingGlobals);
        var incomingVariables = incomingGlobalCost;
        var incomingOwnedState = ownStateCost(incomingGlobalCost);
        var incomingDiagnostics = ValueWireCost.ZERO;
        var incomingExtras = ValueWireCost.ZERO;
        for (var state : incomingControls) {
            incomingVariables = incomingVariables.plus(state.variableCost());
            incomingDiagnostics = incomingDiagnostics.plus(state.diagnosticCost());
            incomingExtras = incomingExtras.plus(state.extraCost());
            incomingOwnedState = incomingOwnedState.plus(state.ownedStateCost());
        }
        PanelWireBudget.requireRuntime(
                controls.size(), incomingVariables, incomingDiagnostics, incomingExtras);
        var definitionPlan = planRuntimeDefinitionSnapshot(incomingGlobals, incomingControls);
        reserveStateBatch(incomingOwnedState);
        globalValues.clear();
        globalValues.putAll(incomingGlobals);
        globalVariableWireCost = incomingGlobalCost;
        for (int index = 0; index < controls.size(); index++)
            controls.get(index).applyRuntimeState(incomingControls.get(index));
        stateBatchCommitted();
        definitionChangeCommitted(definitionPlan);
    }

    public void readFromNBT(CompoundTag tag) {
        requireDetachedDefinition();
        detachStateBudget();
        definitionHeapBytes = -1;
        bindOwner(null);
        globalValues.clear();
        globalValues.putAll(Control.readDataMap(PanelTagRead.compound(tag, "globalvars")));
        globalVariableWireCost = null;
        mutableControls.clear();
        CompoundTag serializedControls = PanelTagRead.compound(tag, "controls");
        if (serializedControls.size() > PanelLimits.MAX_CONTROLS)
            throw new PanelFormatException("Panel controls exceed " + PanelLimits.MAX_CONTROLS);
        var budget = new PanelReadBudget();
        for (int index = 0; index < serializedControls.size(); index++) {
            mutableControls.add(
                    readControl(
                            PanelTagRead.compound(serializedControls, "control" + index), budget));
        }
        height = PanelTagRead.number(tag, "height");
        angle = PanelTagRead.number(tag, "angle");
        a_off = PanelTagRead.number(tag, "a_offset");
        b_off = PanelTagRead.number(tag, "b_offset");
        c_off = PanelTagRead.number(tag, "c_offset");
        d_off = PanelTagRead.number(tag, "d_offset");
        validateRuntimeBudget();
    }

    public Control readControl(CompoundTag tag) {
        return readControl(tag, new PanelReadBudget());
    }

    private Control readControl(CompoundTag tag, PanelReadBudget budget) {
        Control control = ControlRegistry.getNew(PanelTagRead.text(tag, "name"), this);
        control.applyConfigs(Control.readDataMap(PanelTagRead.compound(tag, "configs")));
        control.readFromNBT(tag, budget);
        return control;
    }

    public Control cloneControl(Control source) {
        var copy = readControl(source.writeToNBT(new CompoundTag()));
        copy.setId(UUID.randomUUID());
        copy.sendNodeMap.values().forEach(NodeSystem::regenerateIds);
        copy.receiveNodeMap.values().forEach(NodeSystem::regenerateIds);
        return copy;
    }

    public void receiveEvent(BlockPos from, ControlEvent event) {
        receiveEventFiltered(from, event, null);
    }

    public void receiveEvent(BlockPos from, ControlEvent event, Set<UUID> recipientIds) {
        receiveEventFiltered(from, event, Objects.requireNonNull(recipientIds));
    }

    private void receiveEventFiltered(
            BlockPos from, ControlEvent event, @Nullable Set<UUID> recipientIds) {
        RedstoneControl redstone = parent instanceof RedstoneControl control ? control : null;
        if (redstone != null) redstone.beginRedstoneOutputCollection();
        try {
            for (Control control : controls) {
                if (recipientIds != null && !recipientIds.contains(control.id())) continue;
                String tag = "";
                int fromIndex = -1;
                int index = 0;
                for (Map.Entry<String, BlockPos> link : control.taggedLinks.entrySet()) {
                    if (link.getValue().equals(from)) {
                        tag = link.getKey();
                        fromIndex = index;
                        break;
                    }
                    index++;
                }
                if (fromIndex != -1 || parent.getControlPos().equals(from)) {
                    control.receiveEvent(
                            event.copy()
                                    .set(ControlEvents.TAG, tag)
                                    .set(ControlEvents.FROM_INDEX, fromIndex));
                }
            }
        } finally {
            if (redstone != null) redstone.finishRedstoneOutputCollection();
        }
    }

    public void receiveDirectEvent(Control control, ControlEvent event) {
        if (control == null) return;
        RedstoneControl redstone =
                parent instanceof RedstoneControl redstoneControl ? redstoneControl : null;
        if (redstone != null) redstone.beginRedstoneOutputCollection();
        try {
            control.receiveEvent(
                    event.copy().set(ControlEvents.TAG, "").set(ControlEvents.FROM_INDEX, -1));
        } finally {
            if (redstone != null) redstone.finishRedstoneOutputCollection();
        }
    }

    public void setVar(String name, DataValue value) {
        if (name.isBlank() || name.length() > PanelLimits.MAX_KEY_LENGTH)
            throw new PanelFormatException("Invalid global variable name");
        DataValue previous = globalValues.get(name);
        if (previous != null && !ValueType.of(previous).accepts(value))
            throw new PanelFormatException("Global variable type changed: " + name);
        if (value.equals(previous)) return;
        if (previous == null && globalValues.size() >= PanelLimits.MAX_VARIABLES)
            throw new DataValueFormatException("Global variable count exceeds its runtime limit");
        var proposed = globalVariableCost();
        if (previous != null) proposed = proposed.minus(PanelWireBudget.valueEntry(name, previous));
        proposed = proposed.plus(PanelWireBudget.valueEntry(name, value));
        admitVariables(runtimeVariableCost().minus(globalVariableCost()).plus(proposed));
        var definitionPlan =
                previous == null ? planGlobalDefinitionChange(name, null, value) : null;
        reserveOwnStateCost(ownStateCost(proposed));
        globalValues.put(name, value);
        globalVariableWireCost = proposed;
        definitionChangeCommitted(definitionPlan);
        variableRevision++;
        if (savedOwner != null) savedOwner.getLevel().blockEntityChanged(savedOwner.getBlockPos());
        runtimeVariablesCommitted();
    }

    public DataValue getVar(String name) {
        DataValue value = globalValues.get(name);
        if (value == null) throw new PanelFormatException("Unknown global variable: " + name);
        return value;
    }

    public void removeVar(String name) {
        var previous = globalValues.get(name);
        if (previous != null) {
            PanelEditValidation.requireVariableChange(this, null, name, null);
            var proposed = globalVariableCost().minus(PanelWireBudget.valueEntry(name, previous));
            var definitionPlan = planGlobalDefinitionChange(name, previous, null);
            reserveOwnStateCost(ownStateCost(proposed));
            globalValues.remove(name);
            globalVariableWireCost = proposed;
            definitionChangeCommitted(definitionPlan);
            variableRevision++;
            if (savedOwner != null)
                savedOwner.getLevel().blockEntityChanged(savedOwner.getBlockPos());
        }
    }

    public long variableRevision() {
        return variableRevision;
    }

    private ValueWireCost globalVariableCost() {
        if (globalVariableWireCost == null)
            globalVariableWireCost = PanelWireBudget.valueEntries(globalValues);
        return globalVariableWireCost;
    }

    private ValueWireCost runtimeVariableCost() {
        var result = globalVariableCost();
        for (var control : controls) result = result.plus(control.runtimeVariableCost());
        return result;
    }

    private ValueWireCost runtimeDiagnosticCost() {
        var result = ValueWireCost.ZERO;
        for (var control : controls) result = result.plus(control.runtimeDiagnosticCost());
        return result;
    }

    private ValueWireCost runtimeExtraCost() {
        var result = ValueWireCost.ZERO;
        for (var control : controls) result = result.plus(control.runtimeExtraCost());
        return result;
    }

    final void admitControlVariables(Control control, ValueWireCost proposed) {
        if (!controls.contains(control)) {
            if (!proposed.fits(PanelWireBudget.VARIABLE_LIMIT))
                throw new DataValueFormatException("Instrument runtime variable budget exceeded");
            return;
        }
        admitVariables(runtimeVariableCost().minus(control.runtimeVariableCost()).plus(proposed));
    }

    private void admitVariables(ValueWireCost proposed) {
        if (!PanelWireBudget.runtimeFits(
                controls.size(), proposed, ValueWireCost.ZERO, runtimeExtraCost()))
            throw new DataValueFormatException(
                    "Panel runtime variables exceed their aggregate NBT heap or wire budget");
    }

    final boolean acceptsDiagnosticChange(Control control, ValueWireCost proposed) {
        if (!controls.contains(control))
            return PanelWireBudget.runtimeFits(
                    1, control.runtimeVariableCost(), proposed, control.runtimeExtraCost());
        var diagnostics =
                runtimeDiagnosticCost().minus(control.runtimeDiagnosticCost()).plus(proposed);
        return PanelWireBudget.runtimeFits(
                controls.size(), runtimeVariableCost(), diagnostics, runtimeExtraCost());
    }

    final void runtimeVariablesCommitted() {
        var variables = runtimeVariableCost();
        var extras = runtimeExtraCost();
        var diagnostics = runtimeDiagnosticCost();
        for (int index = controls.size() - 1;
                !PanelWireBudget.runtimeFits(controls.size(), variables, diagnostics, extras)
                        && index >= 0;
                index--) {
            var control = controls.get(index);
            while (!PanelWireBudget.runtimeFits(controls.size(), variables, diagnostics, extras)) {
                var previous = control.runtimeDiagnosticCost();
                if (!control.omitLastRuntimeProblem()) break;
                diagnostics = diagnostics.minus(previous).plus(control.runtimeDiagnosticCost());
            }
        }
        if (!PanelWireBudget.runtimeFits(controls.size(), variables, diagnostics, extras))
            throw new IllegalStateException(
                    "Admitted panel values no longer fit their runtime wire budget");
    }

    final void admitRuntimeState(Control control, Control.RuntimeState proposed) {
        if (!controls.contains(control)) {
            PanelWireBudget.requireRuntime(
                    1, proposed.variableCost(), proposed.diagnosticCost(), proposed.extraCost());
            control.reserveStateCost(proposed.ownedStateCost());
            return;
        }
        var variables =
                runtimeVariableCost()
                        .minus(control.runtimeVariableCost())
                        .plus(proposed.variableCost());
        var diagnostics =
                runtimeDiagnosticCost()
                        .minus(control.runtimeDiagnosticCost())
                        .plus(proposed.diagnosticCost());
        var extras =
                runtimeExtraCost().minus(control.runtimeExtraCost()).plus(proposed.extraCost());
        PanelWireBudget.requireRuntime(controls.size(), variables, diagnostics, extras);
        control.reserveStateCost(proposed.ownedStateCost());
    }

    final void admitControlConfiguration(Control control, ValueWireCost proposedExtra) {
        var extras = runtimeExtraCost().minus(control.runtimeExtraCost()).plus(proposedExtra);
        PanelWireBudget.requireRuntime(
                controls.size(), runtimeVariableCost(), ValueWireCost.ZERO, extras);
    }

    public final void validateRuntimeBudget() {
        PanelWireBudget.requireRuntime(
                controls.size(),
                runtimeVariableCost(),
                runtimeDiagnosticCost(),
                runtimeExtraCost());
    }

    private static ValueWireCost ownStateCost(ValueWireCost variables) {
        return new ValueWireCost(
                Math.addExact(GLOBAL_STATE_BASE_HEAP, variables.heapBytes()),
                Math.addExact(GLOBAL_STATE_BASE_WIRE, variables.wireBytes()));
    }

    @Override
    public final ValueWireCost runtimeStateCost() {
        return ownStateCost(globalVariableCost());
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

    public final @Nullable PanelStateLedger stateLedger() {
        return stateLedger;
    }

    public final void bindDefinitionBudget(ValueWireCost payload, long prefixBytes) {
        PanelWireBudget.requireNetworkCost(
                payload, EditPath.of(EditPath.Field.DOCUMENT), prefixBytes);
        definitionHeapBytes = payload.heapBytes();
        definitionWireBytes = payload.wireBytes();
        definitionPrefixBytes = prefixBytes;
    }

    private @Nullable ValueWireCost planDefinitionReplacement(
            ValueWireCost previous, ValueWireCost replacement, boolean runtime) {
        if (definitionHeapBytes < 0) return null;
        var proposed =
                new ValueWireCost(definitionHeapBytes, definitionWireBytes)
                        .minus(previous)
                        .plus(replacement);
        if (runtime) {
            if (!PanelWireBudget.networkCostFits(proposed, definitionPrefixBytes))
                throw new EndpointRefusalException(
                        ControlProblem.DEFINITION_BUDGET,
                        proposed.heapBytes() + "/" + proposed.wireBytes());
        } else
            PanelWireBudget.requireNetworkCost(
                    proposed, EditPath.of(EditPath.Field.DOCUMENT), definitionPrefixBytes);
        return proposed;
    }

    private static ValueWireCost prototypeEntry(String name, @Nullable DataValue value) {
        return value == null
                ? ValueWireCost.ZERO
                : PanelWireBudget.valueEntry(name, ValuePrototype.typeDefault(value));
    }

    static ValueWireCost definitionVariableEntries(Map<String, DataValue> values) {
        var result = ValueWireCost.ZERO;
        for (var entry : values.entrySet())
            result = result.plus(prototypeEntry(entry.getKey(), entry.getValue()));
        return result;
    }

    private ValueWireCost definitionVariableCost() {
        var result = definitionVariableEntries(globalValues);
        for (var control : controls) result = result.plus(control.definitionVariableCost());
        return result;
    }

    final @Nullable ValueWireCost planRuntimeDefinitionChange(
            Control control, Control.RuntimeState replacement) {
        if (definitionHeapBytes < 0 || !controls.contains(control)) return null;
        return planDefinitionReplacement(
                control.definitionVariableCost(), replacement.definitionVariableCost(), true);
    }

    private @Nullable ValueWireCost planRuntimeDefinitionSnapshot(
            Map<String, DataValue> globals, List<Control.RuntimeState> controls) {
        if (definitionHeapBytes < 0) return null;
        var proposed = definitionVariableEntries(globals);
        for (var control : controls) proposed = proposed.plus(control.definitionVariableCost());
        return planDefinitionReplacement(definitionVariableCost(), proposed, true);
    }

    private @Nullable ValueWireCost planEditorDefinitionSnapshot(
            Map<String, DataValue> globals, List<Control.EditorVariables> controls) {
        if (definitionHeapBytes < 0) return null;
        var proposed = definitionVariableEntries(globals);
        for (var control : controls) proposed = proposed.plus(control.definitionVariableCost());
        return planDefinitionReplacement(definitionVariableCost(), proposed, true);
    }

    private @Nullable ValueWireCost planGlobalDefinitionChange(
            String name, @Nullable DataValue previous, @Nullable DataValue replacement) {
        if (definitionHeapBytes < 0) return null;
        return planDefinitionReplacement(
                prototypeEntry(name, previous), prototypeEntry(name, replacement), true);
    }

    final @Nullable ValueWireCost planLocalDefinitionChange(
            Control control,
            String name,
            @Nullable DataValue previous,
            @Nullable DataValue replacement,
            ValueWireCost oldCustomNames,
            ValueWireCost newCustomNames) {
        if (definitionHeapBytes < 0 || !controls.contains(control)) return null;
        return planDefinitionReplacement(
                prototypeEntry(name, previous).plus(oldCustomNames),
                prototypeEntry(name, replacement).plus(newCustomNames),
                true);
    }

    final @Nullable ValueWireCost planConfigurationDefinitionChange(
            Map<String, DataValue> previous, Map<String, DataValue> replacement) {
        if (definitionHeapBytes < 0) return null;
        return planDefinitionReplacement(
                PanelWireBudget.valueEntries(previous),
                PanelWireBudget.valueEntries(replacement),
                false);
    }

    final void definitionChangeCommitted(@Nullable ValueWireCost payload) {
        if (payload != null) {
            definitionHeapBytes = payload.heapBytes();
            definitionWireBytes = payload.wireBytes();
        }
    }

    public final void validateStateBudget() {
        PanelStateLedger.validateAndAttach(this);
    }

    public final void detachStateBudget() {
        if (stateLedger != null) PanelStateLedger.detach(this);
    }

    private ValueWireCost chargedStateCost() {
        return new ValueWireCost(chargedStateHeapBytes, chargedStateWireBytes);
    }

    private void cacheStateCharge(ValueWireCost cost) {
        chargedStateHeapBytes = cost.heapBytes();
        chargedStateWireBytes = cost.wireBytes();
    }

    private void reserveOwnStateCost(ValueWireCost replacement) {
        if (stateLedger == null) PanelStateLedger.requireIndividual(replacement);
        else {
            stateLedger.replaceCost(chargedStateCost(), replacement);
            cacheStateCharge(replacement);
        }
    }

    private void reserveStateBatch(ValueWireCost replacement) {
        if (stateLedger == null) {
            PanelStateLedger.requireIndividual(replacement);
            return;
        }
        var previous = chargedStateCost();
        for (var control : controls) {
            if (!control.boundToStateLedger(stateLedger))
                throw new IllegalStateException(
                        "Panel state ledger topology changed before variable publication");
            previous = previous.plus(control.chargedStateCost());
        }
        stateLedger.replaceCost(previous, replacement);
    }

    private void stateBatchCommitted() {
        if (stateLedger != null) cacheStateCharge(runtimeStateCost());
    }

    public final void installEditorVariables(RuntimeVariableSnapshot snapshot) {
        var controlIds = new HashSet<UUID>();
        for (var control : controls) controlIds.add(control.id());
        if (snapshot.controls().size() != controls.size()
                || !snapshot.controls().keySet().equals(controlIds))
            throw new PanelFormatException(
                    EditError.INVALID_DOCUMENT,
                    EditPath.of(EditPath.Field.CONTROLS),
                    "Editor runtime variables do not match their control identities");
        var globals = snapshot.globals();
        PanelEditValidation.requireVariableChanges(this, null, globalValues, globals);
        var incomingGlobalCost = PanelWireBudget.valueEntries(globals);
        var variables = incomingGlobalCost;
        var incomingOwnedState = ownStateCost(incomingGlobalCost);
        var incomingControls = new ArrayList<Control.EditorVariables>(controls.size());
        for (var control : controls) {
            var incoming = control.prepareEditorVariables(snapshot.controls().get(control.id()));
            incomingControls.add(incoming);
            variables = variables.plus(incoming.cost());
            incomingOwnedState =
                    incomingOwnedState.plus(incoming.ownedStateCost(control.runtimeExtraCost()));
        }
        PanelWireBudget.requireRuntime(
                controls.size(), variables, ValueWireCost.ZERO, runtimeExtraCost());
        var definitionPlan = planEditorDefinitionSnapshot(globals, incomingControls);
        reserveStateBatch(incomingOwnedState);
        boolean globalsChanged = !globalValues.equals(globals);
        globalValues.clear();
        globalValues.putAll(globals);
        globalVariableWireCost = incomingGlobalCost;
        for (int index = 0; index < controls.size(); index++)
            controls.get(index).installEditorVariables(incomingControls.get(index));
        stateBatchCommitted();
        definitionChangeCommitted(definitionPlan);
        if (globalsChanged) {
            variableRevision++;
            if (savedOwner != null)
                savedOwner.getLevel().blockEntityChanged(savedOwner.getBlockPos());
        }
        runtimeVariablesCommitted();
    }

    public static float getSlopeHeightFromZ(float z, float height, float angle) {
        double halfHeight = 0.5 * Math.tan(angle);
        return (float) ((height - halfHeight) + Math.tan(angle) * z);
    }
}
