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

package com.leafia.control.controls;

import com.leafia.control.Control;
import com.leafia.control.ControlEvent;
import com.leafia.control.ControlPanel;
import com.leafia.control.InstrumentRuntimeSnapshot;
import com.leafia.control.PanelReadBudget;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueString;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

public class TextIndicator extends Control {

    @Override
    public void receiveEvent(ControlEvent event) {
        if (event.name.equals("tick")) {
            int target = getVar(InstrumentValues.IS_LIT).value() ? duration : 0;
            if (current != target) {
                current += current < target ? 1 : -1;
                savedStateChanged();
            }
        }
        super.receiveEvent(event);
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag) {
        tag.putInt("current", current);
        return super.writeToNBT(tag);
    }

    @Override
    public void readFromNBT(CompoundTag tag, PanelReadBudget budget) {
        super.readFromNBT(tag, budget);
        current = decodeExtraRuntime(tag).value();
    }

    @Override
    public CompoundTag writeClientState(CompoundTag tag) {
        tag.putInt("current", current);
        return super.writeClientState(tag);
    }

    @Override
    protected InstrumentRuntimeSnapshot.TextStep decodeExtraRuntime(CompoundTag tag) {
        return InstrumentRuntimeSnapshot.readTextStep(tag, duration);
    }

    @Override
    protected void applyExtraRuntime(InstrumentRuntimeSnapshot state) {
        current = ((InstrumentRuntimeSnapshot.TextStep) state).value();
    }

    public float red = 255;

    public float green = 0;

    public float blue = 0;

    public String text = "A3-5";

    public TextIndicator(String name, String registryName, ControlPanel panel) {
        super(name, registryName, panel);
        declareVariable(InstrumentValues.IS_LIT, new DataValueBoolean(false));
        declareConfig(InstrumentValues.RED, new DataValueFloat(red));
        declareConfig(InstrumentValues.GREEN, new DataValueFloat(green));
        declareConfig(InstrumentValues.BLUE, new DataValueFloat(blue));
        declareConfig(InstrumentValues.TEXT, new DataValueString(text));
    }

    @Override
    protected void onConfigMapChanged() {
        for (var key : List.of(InstrumentValues.RED, InstrumentValues.GREEN, InstrumentValues.BLUE))
            InstrumentNodes.numberConfig(this, key, 0, 255);
        red = Mth.clamp(getConfig(InstrumentValues.RED).value(), 0, 255);
        green = Mth.clamp(getConfig(InstrumentValues.GREEN).value(), 0, 255);
        blue = Mth.clamp(getConfig(InstrumentValues.BLUE).value(), 0, 255);
        text = getConfig(InstrumentValues.TEXT).value();
    }

    @Override
    public float[] getSize() {
        return new float[] {6.75F / 1.5f, 1.8F, 0.375F / 1.5f};
    }

    public int current = 0;

    public static final int duration = 3;

    @Override
    public Control newControl(ControlPanel controlPanel) {
        return new TextIndicator(name(), registryName, controlPanel);
    }

    @Override
    public void populateDefaultNodes(List<ControlEvent> list) {}

    @Override
    public AABB getBoundingBox() {
        return null;
    }
}
