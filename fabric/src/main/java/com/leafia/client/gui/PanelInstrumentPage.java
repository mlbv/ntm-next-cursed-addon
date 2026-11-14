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

package com.leafia.client.gui;

import com.leafia.client.render.InstrumentPreviews;
import com.leafia.control.Control;
import com.leafia.control.ControlRegistry;
import com.leafia.control.EditOutcome;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelLayout;
import com.leafia.control.ValueKey;
import com.leafia.control.controls.ControlInstruments;
import com.leafia.control.controls.InstrumentValues;
import com.leafia.control.editor.ValueLiterals;
import com.leafia.control.graph.GraphControl.GraphSkin;
import com.leafia.control.types.*;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueConversions;
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueString;
import java.util.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

final class PanelInstrumentPage implements PanelPage {
    private final ControlPanelScreen screen;
    private final List<ControlInstruments.Definition> variants;
    private final boolean existing;
    private final Map<EditBox, Boolean> valid = new LinkedHashMap<>();
    private Control control, preview;
    private Map<String, DataValue> configs;
    private int variant;
    private int[] rectangle;
    private EditOutcome.@Nullable Failure layoutProblem;

    PanelInstrumentPage(
            ControlPanelScreen screen,
            PanelPlacementPage placement,
            String category,
            @Nullable Control existing) {
        this.screen = screen;
        this.existing = existing != null;
        variants =
                ControlInstruments.ALL.stream().filter(d -> d.category().equals(category)).toList();
        if (existing == null) choose(0);
        else {
            control = existing;
            for (int i = 0; i < variants.size(); i++)
                if (variants.get(i).id().equals(existing.registryName)) variant = i;
            copyConfigs();
        }
    }

    private void choose(int index) {
        variant = index;
        control = variants.get(index).create(screen.panel());
        copyConfigs();
    }

    private void copyConfigs() {
        configs = new LinkedHashMap<>();
        control.getConfigs().forEach((key, value) -> configs.put(key, value.copy()));
        preview = ControlRegistry.getNew(control.registryName, screen.panel());
        preview.applyConfigs(configs);
        preview.setPosition(control.posX(), control.posY());
    }

    @Override
    public void init() {
        valid.clear();
        rectangle = new int[] {84, 80, 88, 88};
        var previous =
                screen.button(
                        Component.literal("<"),
                        98,
                        24,
                        15,
                        20,
                        () -> {
                            choose(variant - 1);
                            screen.rebuild();
                        });
        var next =
                screen.button(
                        Component.literal(">"),
                        143,
                        24,
                        15,
                        20,
                        () -> {
                            choose(variant + 1);
                            screen.rebuild();
                        });
        previous.active = !existing && variant > 0;
        next.active = !existing && variant + 1 < variants.size();
        screen.button(
                "gui.leafia.control.nodes.done",
                43,
                220,
                170,
                20,
                () -> {
                    if (!canClose()) return;
                    control.applyConfigs(configs);
                    screen.currentControl(control);
                    screen.push(new PanelLinkerPage(screen, control, !existing));
                });
        switch (control.registryName) {
            case "knob_control" -> {
                slide(InstrumentValues.POSITIONS, "positions", 43, 70, 80, 1, 11, 1, true);
                rect(149, 64, 88, 88);
            }
            case "dial_square", "dial_large" -> {
                text(InstrumentValues.LABEL, 118, 70, 120, 20);
                rect(18, 69, 88, 88);
            }
            case "display_text" -> {
                slide(InstrumentValues.SCALE, "scale", 43, 70, 80, 10, 100, 1, true);
                slide(InstrumentValues.WIDTH, "width", 43, 90, 80, .1, 10, 1, false);
                slide(InstrumentValues.HEIGHT, "height", 43, 110, 80, .1, 10, 1, false);
                rect(149, 64, 88, 88);
            }
            case "display_7seg" -> {
                colors(
                        InstrumentValues.COLOR_R,
                        InstrumentValues.COLOR_G,
                        InstrumentValues.COLOR_B,
                        100,
                        100);
                slide(InstrumentValues.DIGIT_COUNT, "digits", 138, 70, 75, 0, 8, 1, true);
                check(InstrumentValues.IS_DECIMAL, "decimal", 138, 92);
                rect(132, 112, 88, 88);
            }
            case "label" -> {
                colors(
                        InstrumentValues.COLOR_R,
                        InstrumentValues.COLOR_G,
                        InstrumentValues.COLOR_B,
                        100,
                        100);
                slide(InstrumentValues.SCALE, "scale", 43, 140, 80, 10, 100, 1, true);
                slide(InstrumentValues.WIDTH, "width", 43, 160, 80, .1, 10, 1, false);
                slide(InstrumentValues.HEIGHT, "height", 43, 180, 80, .1, 10, 1, false);
                text(InstrumentValues.TEXT, 138, 70, 100, 30);
                rect(137, 116, 88, 88);
            }
            case "leafia_textindicator" -> {
                colors(InstrumentValues.RED, InstrumentValues.GREEN, InstrumentValues.BLUE, 255, 1);
                text(InstrumentValues.TEXT, 138, 70, 100, 30);
                rect(137, 116, 88, 88);
            }
            case "leafia_nixie" -> {
                slide(InstrumentValues.LENGTH, "digits", 138, 70, 75, 0, 8, 1, true);
                rect(132, 112, 88, 88);
            }
            case "leafia_rbmk" -> {
                slide(InstrumentValues.WIDTH, "width", 43, 70, 80, 1, 27, 1, true);
                slide(InstrumentValues.HEIGHT, "height", 43, 90, 80, 1, 27, 1, true);
                check(InstrumentValues.OFFSET_U, "offset_x", 138, 72);
                check(InstrumentValues.OFFSET_V, "offset_y", 138, 92);
                rect(132, 112, 88, 88);
            }
            case "leafia_graph" -> {
                colors(InstrumentValues.RED, InstrumentValues.GREEN, InstrumentValues.BLUE, 255, 1);
                slide(InstrumentValues.WIDTH, "width", 43, 130, 80, 1, 10, 1, false);
                slide(InstrumentValues.HEIGHT, "height", 43, 150, 80, 1, 10, 1, false);
                slide(InstrumentValues.SEGMENTS, "segments", 138, 70, 80, 1, 200, 1, true);
                slide(InstrumentValues.VERTICAL_LINE_SPAN, "x_span", 138, 90, 80, 1, 20, 1, true);
                slide(
                        InstrumentValues.HORIZONTAL_LINE_DIVISION,
                        "y_div",
                        138,
                        110,
                        80,
                        0,
                        20,
                        1,
                        true);
                slide(InstrumentValues.DECIMAL_LENGTH, "decimals", 138, 130, 80, 0, 5, 1, true);
                slide(InstrumentValues.TEXT_OFFSET, "text_offset", 138, 150, 80, 0, 1, 1, false);
                screen.button(
                        Component.translatable(
                                "gui.leafia.panel.config.theme",
                                config(InstrumentValues.SKIN).value()),
                        138,
                        170,
                        80,
                        20,
                        () -> {
                            var skins = GraphSkin.values();
                            int at = 0;
                            while (!skins.get(at)
                                    .name
                                    .equals(config(InstrumentValues.SKIN).value())) at++;
                            setConfig(
                                    InstrumentValues.SKIN,
                                    new DataValueString(skins.get((at + 1) % skins.size()).name));
                            screen.rebuild();
                        });
                rect(60, 167, 44, 44);
            }
            case "leafia_meter_h" -> {
                colors(InstrumentValues.R, InstrumentValues.G, InstrumentValues.B, 255, 1);
                text(InstrumentValues.MAX_VALUE, 138, 70, 80, 15);
                text(InstrumentValues.MIN_VALUE, 138, 90, 80, 15);
                slide(InstrumentValues.LENGTH, "length", 138, 110, 80, 3, 10, 1, true);
                slide(InstrumentValues.DECIMALS, "decimals", 138, 130, 80, 0, 3, 1, true);
                slide(InstrumentValues.DIVISIONS, "divisions", 138, 150, 80, 2, 20, 1, true);
                slide(InstrumentValues.SUBDIVISIONS, "subdivisions", 138, 170, 80, 0, 10, 1, true);
                rect(50, 134, 66, 66);
            }
            case "leafia_meter_v" -> {
                text(InstrumentValues.MAX_VALUE, 43, 70, 80, 15);
                text(InstrumentValues.MIN_VALUE, 43, 90, 80, 15);
                slide(InstrumentValues.NEEDLE_OFFSET, "offset", 138, 70, 80, -3, 3, 1, true);
                slide(InstrumentValues.DECIMALS, "decimals", 138, 90, 80, 0, 3, 1, true);
                slide(InstrumentValues.DIVISIONS, "divisions", 138, 110, 80, 5, 30, 1, true);
                slide(InstrumentValues.SUBDIVISIONS, "subdivisions", 138, 130, 80, 0, 10, 1, true);
                check(InstrumentValues.CLAMP, "clamp", 138, 152);
                rect(40, 112, 88, 88);
            }
            case "leafia_drawing_box" -> {
                colors(InstrumentValues.RED, InstrumentValues.GREEN, InstrumentValues.BLUE, 100, 1);
                slide(InstrumentValues.WIDTH, "width", 138, 70, 80, .1, 10, 1, false);
                slide(InstrumentValues.HEIGHT, "height", 138, 90, 80, .1, 10, 1, false);
                slide(InstrumentValues.SCALE, "text_scale", 43, 140, 80, 10, 100, 1, true);
                text(InstrumentValues.TEXT, 23, 160, 100, 30);
                check(InstrumentValues.WHITE, "white_text", 43, 197);
                rect(132, 112, 88, 88);
            }
        }
    }

    private void rect(int x, int y, int width, int height) {
        rectangle = new int[] {x, y, width, height};
    }

    private <T extends DataValue> T config(ValueKey<T> key) {
        return key.type().check(configs.get(key.name()));
    }

    private <T extends DataValue> void setConfig(ValueKey<T> key, T value) {
        configs.put(key.name(), value);
        preview.applyConfigs(configs);
    }

    private void colors(
            ValueKey<DataValueFloat> red,
            ValueKey<DataValueFloat> green,
            ValueKey<DataValueFloat> blue,
            double maximum,
            double multiplier) {
        slide(red, "red", 43, 70, 80, 0, maximum, multiplier, multiplier == 1);
        slide(green, "green", 43, 90, 80, 0, maximum, multiplier, multiplier == 1);
        slide(blue, "blue", 43, 110, 80, 0, maximum, multiplier, multiplier == 1);
    }

    private void slide(
            ValueKey<DataValueFloat> key,
            String label,
            int x,
            int y,
            int width,
            double min,
            double max,
            double multiplier,
            boolean integer) {
        screen.widget(
                new PanelSlider(
                        screen,
                        "gui.leafia.panel.config." + label,
                        x,
                        y,
                        width,
                        min,
                        max,
                        config(key).value() * multiplier,
                        integer,
                        number -> {
                            if (!integer && multiplier == 1) number = Math.round(number * 10) / 10D;
                            setConfig(key, new DataValueFloat((float) (number / multiplier)));
                        }));
    }

    private void check(ValueKey<DataValueBoolean> key, String label, int x, int y) {
        screen.widget(
                Checkbox.builder(
                                Component.translatable("gui.leafia.panel.config." + label),
                                screen.fontRenderer())
                        .pos(screen.left() + x, screen.top() + y)
                        .selected(config(key).value())
                        .onValueChange(
                                (_, selected) ->
                                        setConfig(key, new DataValueBoolean(selected)))
                        .build());
    }

    private <T extends DataValue> void text(ValueKey<T> key, int x, int y, int width, int height) {
        EditBox box =
                screen.textBox(
                        "gui.leafia.panel.config." + key.name(),
                        x,
                        y,
                        width,
                        height,
                        DataValueConversions.text(config(key)));
        valid.put(box, true);
        box.setResponder(
                value -> {
                    var parsed = ValueLiterals.parse(key.type().kind(), value);
                    if (parsed == null) {
                        valid.put(box, false);
                        box.setTextColor(0xFF7777);
                        return;
                    }
                    valid.put(box, true);
                    box.setTextColor(0xFFFFFF);
                    setConfig(key, key.type().check(parsed));
                });
    }

    @Override
    public boolean canClose() {
        if (!valid.values().stream().allMatch(Boolean::booleanValue)) {
            layoutProblem = null;
            return false;
        }
        if (!existing) {
            layoutProblem = null;
            return true;
        }
        try {
            PanelLayout.validateReplacement(screen.panel(), control, preview);
            layoutProblem = null;
            return true;
        } catch (PanelFormatException invalid) {
            layoutProblem = invalid.outcome();
            return false;
        }
    }

    @Override
    public void background(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        screen.base(graphics, ControlPanelScreen.BASE);
    }

    @Override
    public void foreground(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        Component title =
                Component.translatable("gui.leafia.panel.instrument." + control.registryName);
        graphics.text(
                screen.fontRenderer(),
                title,
                screen.left() + 128 - screen.fontRenderer().width(title) / 2,
                screen.top() + 11,
                0xFF777777,
                false);
        graphics.text(
                screen.fontRenderer(),
                (variant + 1) + "/" + variants.size(),
                screen.left() + 118,
                screen.top() + 30,
                0xFF777777,
                false);
        int x = screen.left() + rectangle[0],
                y = screen.top() + rectangle[1],
                w = rectangle[2],
                h = rectangle[3];
        graphics.fill(x, y, x + w, y + h, 0xD9171C1A);
        graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xF2292E2B);
        float[] bounds = InstrumentPreviews.box(preview);
        float bw = Math.max(bounds[2] - bounds[0], .1F), bh = Math.max(bounds[3] - bounds[1], .1F);
        float factor = Math.min((w - 12F) / bw, (h - 12F) / bh);
        InstrumentPreviews.draw(
                preview,
                graphics,
                (int) (x + (w - bw * factor) / 2),
                (int) (y + (h - bh * factor) / 2),
                Math.max(1, (int) (bw * factor)),
                Math.max(1, (int) (bh * factor)),
                false);
        if (!canClose()) {
            var message =
                    layoutProblem == null
                            ? Component.translatable("gui.leafia.panel.invalid_number")
                            : Component.translatable(
                                    layoutProblem.error().translationKey(),
                                    layoutProblem.path().displayValue());
            graphics.text(
                    screen.fontRenderer(),
                    message,
                    screen.left() + 43,
                    screen.top() + 208,
                    0xFFAA0000,
                    false);
        }
    }
}
