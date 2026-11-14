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

package com.leafia.control.graph;

import com.leafia.control.Control;
import com.leafia.control.ControlEvent;
import com.leafia.control.ControlPanel;
import com.leafia.control.ControlRegistry;
import com.leafia.control.EditError;
import com.leafia.control.EditPath;
import com.leafia.control.InstrumentRuntimeSnapshot;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelReadBudget;
import com.leafia.control.controls.InstrumentValues;
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueFormatException;
import com.leafia.control.types.DataValueString;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

public class GraphControl extends Control {
    private float width = 6;
    private float height = 4;
    private int verticalLineSpan = 1;
    private int horizontalLineDivision = 10;
    private int segments = 40;
    private int decimalLength = 2;
    private float textOffset = 0.5F;
    private float red;
    private float green = 255;
    private float blue;
    private GraphSkin skin = GraphSkin.CONSOLE;
    private double[] values = new double[segments];

    public GraphControl(String name, String registryName, ControlPanel panel) {
        super(name, registryName, panel);
        declareVariable(InstrumentValues.MIN_VALUE, new DataValueFloat(0));
        declareVariable(InstrumentValues.MAX_VALUE, new DataValueFloat(1));
        declareConfig(InstrumentValues.RED, new DataValueFloat(red));
        declareConfig(InstrumentValues.GREEN, new DataValueFloat(green));
        declareConfig(InstrumentValues.BLUE, new DataValueFloat(blue));
        declareConfig(InstrumentValues.SKIN, new DataValueString("Console"));
        declareConfig(InstrumentValues.SEGMENTS, new DataValueFloat(40));
        declareConfig(InstrumentValues.VERTICAL_LINE_SPAN, new DataValueFloat(1));
        declareConfig(InstrumentValues.HORIZONTAL_LINE_DIVISION, new DataValueFloat(10));
        declareConfig(InstrumentValues.DECIMAL_LENGTH, new DataValueFloat(2));
        declareConfig(InstrumentValues.TEXT_OFFSET, new DataValueFloat(0.5F));
        declareConfig(InstrumentValues.WIDTH, new DataValueFloat(6));
        declareConfig(InstrumentValues.HEIGHT, new DataValueFloat(4));
    }

    public static void register() {
        ControlRegistry.register(
                "leafia_graph", panel -> new GraphControl("Graph", "leafia_graph", panel));
    }

    @Override
    protected void onConfigMapChanged() {
        requireRange(
                InstrumentValues.SEGMENTS.name(),
                getConfig(InstrumentValues.SEGMENTS).value(),
                1,
                200,
                true);
        requireRange(
                InstrumentValues.VERTICAL_LINE_SPAN.name(),
                getConfig(InstrumentValues.VERTICAL_LINE_SPAN).value(),
                1,
                20,
                true);
        requireRange(
                InstrumentValues.HORIZONTAL_LINE_DIVISION.name(),
                getConfig(InstrumentValues.HORIZONTAL_LINE_DIVISION).value(),
                0,
                20,
                true);
        requireRange(
                InstrumentValues.WIDTH.name(),
                getConfig(InstrumentValues.WIDTH).value(),
                1,
                10,
                false);
        requireRange(
                InstrumentValues.HEIGHT.name(),
                getConfig(InstrumentValues.HEIGHT).value(),
                1,
                10,
                false);
        requireRange(
                InstrumentValues.TEXT_OFFSET.name(),
                getConfig(InstrumentValues.TEXT_OFFSET).value(),
                0,
                1,
                false);
        red = Mth.clamp(getConfig(InstrumentValues.RED).value(), 0, 255);
        green = Mth.clamp(getConfig(InstrumentValues.GREEN).value(), 0, 255);
        blue = Mth.clamp(getConfig(InstrumentValues.BLUE).value(), 0, 255);
        skin = GraphSkin.byName(getConfig(InstrumentValues.SKIN).value());
        segments = (int) getConfig(InstrumentValues.SEGMENTS).value();
        rebuildArray();
        verticalLineSpan = (int) getConfig(InstrumentValues.VERTICAL_LINE_SPAN).value();
        horizontalLineDivision = (int) getConfig(InstrumentValues.HORIZONTAL_LINE_DIVISION).value();
        decimalLength = Mth.clamp((int) getConfig(InstrumentValues.DECIMAL_LENGTH).value(), 0, 5);
        textOffset = getConfig(InstrumentValues.TEXT_OFFSET).value();
        width = getConfig(InstrumentValues.WIDTH).value();
        height = getConfig(InstrumentValues.HEIGHT).value();
    }

    private static void requireRange(String name, float value, int min, int max, boolean integer) {
        if (!Float.isFinite(value)
                || value < min
                || value > max
                || integer && value != (int) value) {
            throw new PanelFormatException(
                    EditError.INVALID_VALUE,
                    EditPath.of(EditPath.Field.CONFIGURATION).entry(name),
                    "Invalid graph " + name + ": " + value);
        }
    }

    public double getMinValue() {
        return getVar(InstrumentValues.MIN_VALUE).value();
    }

    public double getMaxValue() {
        return getVar(InstrumentValues.MAX_VALUE).value();
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public int getVerticalLineSpan() {
        return verticalLineSpan;
    }

    public int getHorizontalLineDivision() {
        return horizontalLineDivision;
    }

    public int getSegments() {
        return segments;
    }

    public int getDecimalLength() {
        return decimalLength;
    }

    public float getTextOffset() {
        return textOffset;
    }

    public float getRed() {
        return red;
    }

    public float getGreen() {
        return green;
    }

    public float getBlue() {
        return blue;
    }

    public GraphSkin getSkin() {
        return skin;
    }

    @Override
    public float[] getSize() {
        return new float[] {width + 0.2F, height + 0.2F, 0.1F};
    }

    @Override
    public AABB getBoundingBox() {
        return null;
    }

    public int sampleCount() {
        return values.length;
    }

    public double sample(int index) {
        return values[index];
    }

    public void pushValue(double value) {
        if (!Double.isFinite(value) || !Float.isFinite((float) value))
            throw new DataValueFormatException(
                    "Graph samples must have a finite persisted float representation");
        boolean changed = false;
        for (int i = 0; i < values.length - 1; i++) {
            changed |= Double.compare(values[i], values[i + 1]) != 0;
            values[i] = values[i + 1];
        }
        changed |= Double.compare(values[values.length - 1], value) != 0;
        values[values.length - 1] = value;
        if (changed) savedStateChanged();
    }

    public double scaleValue(double value) {
        double min = getMinValue();
        double max = getMaxValue();
        return max == min ? 0.5 : (value - min) / (max - min);
    }

    public void rebuildArray() {
        if (values.length != segments) {
            values = new double[segments];
            savedStateChanged();
        }
    }

    @Override
    public Control newControl(ControlPanel panel) {
        return new GraphControl(name(), registryName, panel);
    }

    @Override
    public void populateDefaultNodes(List<ControlEvent> receiveEvents) {}

    @Override
    public void readFromNBT(CompoundTag tag, PanelReadBudget budget) {
        super.readFromNBT(tag, budget);
        readSamples(tag);
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag) {
        writeSamples(tag);
        return super.writeToNBT(tag);
    }

    @Override
    public CompoundTag writeClientState(CompoundTag tag) {
        writeSamples(tag);
        return super.writeClientState(tag);
    }

    @Override
    protected InstrumentRuntimeSnapshot.GraphSamples decodeExtraRuntime(CompoundTag tag) {
        return InstrumentRuntimeSnapshot.GraphSamples.read(tag, segments);
    }

    @Override
    protected void applyExtraRuntime(InstrumentRuntimeSnapshot state) {
        ((InstrumentRuntimeSnapshot.GraphSamples) state).copyTo(values);
    }

    private void readSamples(CompoundTag tag) {
        decodeExtraRuntime(tag).copyTo(values);
    }

    private void writeSamples(CompoundTag tag) {
        ListTag samples = new ListTag();
        for (double value : values) samples.add(FloatTag.valueOf((float) value));
        tag.put("graphData", samples);
    }

    public static final class GraphSkin {
        private static final List<GraphSkin> skins = new ArrayList<>();
        public static final GraphSkin CONSOLE = registerOrGet("Console", true, false, 0, 0, 0);
        public static final GraphSkin LIGHT =
                registerOrGet("Light", false, true, 0xFFFFFF, 0xCCCCCC, 0xAAAAAA);
        public static final GraphSkin DARK =
                registerOrGet("Dark", true, true, 0x1A1A1A, 0x3A3A3A, 0xCCCCCC);

        public static List<GraphSkin> values() {
            return List.copyOf(skins);
        }

        public static GraphSkin byName(String name) {
            for (var skin : skins) if (skin.name.equals(name)) return skin;
            throw new PanelFormatException(
                    EditError.INVALID_VALUE,
                    EditPath.of(EditPath.Field.CONFIGURATION).entry("skin"),
                    "Unknown graph skin: " + name);
        }

        public final String name;
        public final boolean emissive;
        public final boolean hasGrid;
        public final int bgColor;
        public final int gridColor;
        public final int textColor;

        private GraphSkin(
                String name,
                boolean emissive,
                boolean hasGrid,
                int bgColor,
                int gridColor,
                int textColor) {
            this.name = name;
            this.emissive = emissive;
            this.hasGrid = hasGrid;
            this.bgColor = bgColor;
            this.gridColor = gridColor;
            this.textColor = textColor;
        }

        public static GraphSkin registerOrGet(
                String name,
                boolean emissive,
                boolean hasGrid,
                int bgColor,
                int gridColor,
                int textColor) {
            for (GraphSkin skin : skins) if (skin.name.equals(name)) return skin;
            GraphSkin skin = new GraphSkin(name, emissive, hasGrid, bgColor, gridColor, textColor);
            skins.add(skin);
            return skin;
        }
    }
}
