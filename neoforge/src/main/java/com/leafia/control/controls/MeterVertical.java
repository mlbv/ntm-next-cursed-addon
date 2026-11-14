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
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;

public class MeterVertical extends Control {

    @Override
    public void receiveEvent(ControlEvent event) {
        if (event.name.equals("tick")) {
            float value = getVar(InstrumentValues.NUMBER_VALUE).value();
            if (Float.isFinite(value) && Float.isFinite(max - min) && max != min) {
                if (clamp)
                    value = Math.min(Math.max(value, Math.min(min, max)), Math.max(min, max));
                float desiredAngle = -getAngleForRatio(ratio(min, max, value));
                if (Float.isFinite(desiredAngle)) {
                    float delta = desiredAngle - curAngle;
                    if (Float.isFinite(delta)) {
                        float previous = curAngle;
                        curAngle =
                                Math.abs(delta) <= 2
                                        ? desiredAngle
                                        : curAngle
                                                + Math.max(Math.abs(delta / 2.5F), 2)
                                                        * Math.signum(delta);
                        if (Float.compare(previous, curAngle) != 0) savedStateChanged();
                    }
                }
            }
        }
        super.receiveEvent(event);
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag) {
        tag.putFloat("currentAngle", curAngle);
        return super.writeToNBT(tag);
    }

    @Override
    public void readFromNBT(CompoundTag tag, PanelReadBudget budget) {
        super.readFromNBT(tag, budget);
        curAngle = decodeExtraRuntime(tag).value();
    }

    @Override
    public CompoundTag writeClientState(CompoundTag tag) {
        tag.putFloat("currentAngle", curAngle);
        return super.writeClientState(tag);
    }

    @Override
    protected InstrumentRuntimeSnapshot.CurrentAngle decodeExtraRuntime(CompoundTag tag) {
        return InstrumentRuntimeSnapshot.readAngle(tag);
    }

    @Override
    protected void applyExtraRuntime(InstrumentRuntimeSnapshot state) {
        curAngle = ((InstrumentRuntimeSnapshot.CurrentAngle) state).value();
    }

    public int needleOffset = 0;

    public float max = 1;

    public float min = -1;

    public int divisions = 20;

    public int subdivisions = 3;

    public int decimals = 1;

    public boolean clamp = false;

    public MeterVertical(String name, String registryName, ControlPanel panel) {
        super(name, registryName, panel);
        declareVariable(InstrumentValues.NUMBER_VALUE, new DataValueFloat(0));
        declareConfig(InstrumentValues.NEEDLE_OFFSET, new DataValueFloat(needleOffset));
        declareConfig(InstrumentValues.MIN_VALUE, new DataValueFloat(min));
        declareConfig(InstrumentValues.MAX_VALUE, new DataValueFloat(max));
        declareConfig(InstrumentValues.DECIMALS, new DataValueFloat(decimals));
        declareConfig(InstrumentValues.DIVISIONS, new DataValueFloat(divisions));
        declareConfig(InstrumentValues.SUBDIVISIONS, new DataValueFloat(subdivisions));
        declareConfig(InstrumentValues.CLAMP, new DataValueBoolean(false));
    }

    @Override
    protected void onConfigMapChanged() {
        InstrumentNodes.integerConfig(this, InstrumentValues.NEEDLE_OFFSET, -3, 3);
        InstrumentNodes.integerConfig(this, InstrumentValues.DECIMALS, 0, 3);
        InstrumentNodes.integerConfig(this, InstrumentValues.DIVISIONS, 5, 30);
        InstrumentNodes.integerConfig(this, InstrumentValues.SUBDIVISIONS, 0, 10);
        needleOffset = (int) getConfig(InstrumentValues.NEEDLE_OFFSET).value();
        min = getConfig(InstrumentValues.MIN_VALUE).value();
        max = getConfig(InstrumentValues.MAX_VALUE).value();
        decimals = (int) getConfig(InstrumentValues.DECIMALS).value();
        divisions = (int) getConfig(InstrumentValues.DIVISIONS).value();
        subdivisions = (int) getConfig(InstrumentValues.SUBDIVISIONS).value();
        clamp = getConfig(InstrumentValues.CLAMP).value();
    }

    @Override
    public float[] getSize() {
        return new float[] {1.7f, 5f, 1.25f};
    }

    @Override
    public AABB getBoundingBox() {
        return null;
    }

    public float curAngle = 0;

    public float getAngleForRatio(float ratio) {
        ratio -= 0.5f;
        return -360 / (divisions + 1f) * ratio * divisions;
    }

    public static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    public static float ratio(float a, float b, float t) {
        float delta = b - a;
        if (delta == 0) return a;
        return (t - a) / delta;
    }

    @Override
    public Control newControl(ControlPanel controlPanel) {
        return new MeterVertical(name(), registryName, controlPanel);
    }

    @Override
    public void populateDefaultNodes(List<ControlEvent> list) {}
}
