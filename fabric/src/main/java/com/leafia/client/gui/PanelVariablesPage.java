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

import com.leafia.control.Control;
import com.leafia.control.ControlProblem;
import com.leafia.control.EditError;
import com.leafia.control.EditOutcome;
import com.leafia.control.EditPath;
import com.leafia.control.EndpointRefusalException;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelLimits;
import com.leafia.control.editor.ValueLiterals;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueFormatException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

final class PanelVariablesPage implements PanelPage {
    private static final Identifier BACKGROUND =
            Identifier.parse("leafia:textures/gui/control_panel/gui_variable_list_front.png");
    private final ControlPanelScreen screen;
    private final @Nullable Control control;
    private final Map<EditBox, Boolean> valid = new LinkedHashMap<>();
    private final List<String> visible = new ArrayList<>();
    private boolean global = true;
    private int page;
    private DataValue.DataType creating;
    private EditBox name;
    private EditBox value;

    PanelVariablesPage(ControlPanelScreen screen, @Nullable Control control) {
        this.screen = screen;
        this.control = control;
    }

    private Map<String, DataValue> values() {
        return global ? screen.panel().globalVars : control.vars;
    }

    private boolean removable(String key) {
        return global || control.customVarNames.contains(key);
    }

    private EditPath variablePath(String name) {
        return global
                ? EditPath.of(EditPath.Field.VARIABLES).entry(name)
                : EditPath.of(EditPath.Field.CONTROLS)
                        .entry(control.id().toString())
                        .member(EditPath.Field.VARIABLES)
                        .entry(name);
    }

    private boolean putValue(String name, DataValue value) {
        try {
            screen.setEditorVariable(global ? null : control, name, value);
            return true;
        } catch (PanelFormatException invalid) {
            screen.showEditFailure(invalid.outcome());
        } catch (DataValueFormatException invalid) {
            screen.showEditFailure(
                    new EditOutcome.Failure(EditError.INVALID_VALUE, variablePath(name)));
        } catch (EndpointRefusalException refusal) {
            if (refusal.code() != ControlProblem.VM_STATE_BUDGET) throw refusal;
            screen.showEditFailure(
                    new EditOutcome.Failure(EditError.LIMIT_EXCEEDED, variablePath(name)));
        }
        return false;
    }

    private void removeValue(String name) {
        screen.removeEditorVariable(global ? null : control, name);
    }

    @Override
    public void init() {
        valid.clear();
        visible.clear();
        screen.button("gui.leafia.control.nodes.back", 7, 13, 30, 20, screen::pop);
        screen.button(
                "gui.leafia.panel.string", 7, 45, 43, 20, () -> create(DataValue.DataType.STRING));
        screen.button(
                "gui.leafia.panel.number", 7, 68, 43, 20, () -> create(DataValue.DataType.NUMBER));
        screen.button(
                "gui.leafia.panel.pack", 7, 91, 43, 20, () -> create(DataValue.DataType.COMPOSITE));
        screen.button(
                "gui.leafia.panel.boolean",
                7,
                114,
                43,
                20,
                () -> create(DataValue.DataType.BOOLEAN));
        var scope =
                screen.button(
                        global
                                ? "gui.leafia.control.nodes.scope_global"
                                : "gui.leafia.control.nodes.scope_local",
                        59,
                        17,
                        65,
                        20,
                        () -> {
                            global = !global;
                            page = 0;
                            screen.rebuild();
                        });
        scope.active = control != null;
        screen.button(
                "gui.leafia.panel.clear",
                132,
                17,
                43,
                20,
                () -> {
                    for (var key : List.copyOf(values().keySet()))
                        if (removable(key)) removeValue(key);
                    screen.rebuild();
                });
        int pages = pages();
        page = Math.min(page, pages - 1);
        var previous =
                screen.button(
                        Component.literal("<"),
                        186,
                        17,
                        15,
                        20,
                        () -> {
                            page--;
                            screen.rebuild();
                        });
        var next =
                screen.button(
                        Component.literal(">"),
                        231,
                        17,
                        15,
                        20,
                        () -> {
                            page++;
                            screen.rebuild();
                        });
        previous.active = page > 0;
        next.active = page + 1 < pages;
        visible.addAll(values().keySet().stream().skip(page * 6L).limit(6).toList());
        for (int index = 0; index < visible.size(); index++) {
            String key = visible.get(index);
            int y = 76 + index * 28;
            var delete =
                    screen.button(
                            Component.literal("X"),
                            60,
                            y,
                            20,
                            20,
                            () -> {
                                removeValue(key);
                                screen.rebuild();
                            });
            delete.active = removable(key);
            DataValue data = values().get(key);
            if (data instanceof DataValueBoolean logical) {
                screen.widget(
                        Checkbox.builder(Component.empty(), screen.fontRenderer())
                                .pos(screen.left() + 167, screen.top() + y)
                                .selected(logical.value())
                                .onValueChange(
                                        (_, selected) ->
                                                putValue(key, new DataValueBoolean(selected)))
                                .build());
                continue;
            }
            EditBox box =
                    screen.textBox(
                            "gui.leafia.control.port.value", 167, y, 75, 20, data.toString());
            box.setTextColor(data.getType() == DataValue.DataType.NUMBER ? 0x99CCFF : 0xFFFF99);
            box.setEditable(
                    data.getType() == DataValue.DataType.NUMBER
                            || data.getType() == DataValue.DataType.STRING);
            valid.put(box, true);
            box.setResponder(
                    text -> {
                        DataValue parsed = ValueLiterals.parse(data.getType(), text);
                        boolean accepted = parsed != null && putValue(key, parsed);
                        valid.put(box, accepted);
                        box.setTextColor(
                                !accepted
                                        ? 0xFF7777
                                        : data.getType() == DataValue.DataType.NUMBER
                                                ? 0x99CCFF
                                                : 0xFFFF99);
                    });
        }
        if (creating != null) {
            name = screen.textBox("gui.leafia.panel.name", 77, 48, 60, 20, "");
            name.setMaxLength(PanelLimits.MAX_KEY_LENGTH);
            value =
                    screen.textBox(
                            "gui.leafia.control.port.value",
                            152,
                            48,
                            65,
                            20,
                            creating == DataValue.DataType.NUMBER
                                    ? "0"
                                    : creating == DataValue.DataType.BOOLEAN ? "false" : "");
            value.setVisible(creating != DataValue.DataType.COMPOSITE);
            screen.button(Component.literal("+"), 223, 48, 20, 20, this::add);
        }
    }

    private void create(DataValue.DataType type) {
        creating = type;
        screen.rebuild();
    }

    private void add() {
        String key = name.getValue();
        if (key.isBlank() || !global && values().containsKey(key) && !removable(key)) {
            name.setTextColor(0xFF7777);
            return;
        }
        DataValue parsed = ValueLiterals.parse(creating, value.getValue());
        if (parsed == null) {
            value.setTextColor(0xFF7777);
            return;
        }
        if (!putValue(key, parsed)) {
            value.setTextColor(0xFF7777);
            return;
        }
        creating = null;
        screen.rebuild();
    }

    private int pages() {
        return Math.max(1, (values().size() + 5) / 6);
    }

    @Override
    public boolean canClose() {
        return valid.values().stream().allMatch(Boolean::booleanValue);
    }

    @Override
    public void background(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        screen.base(graphics, BACKGROUND);
    }

    @Override
    public void foreground(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.text(
                screen.fontRenderer(),
                (page + 1) + "/" + pages(),
                screen.left() + 204,
                screen.top() + 25,
                0xFF777777,
                false);
        for (int index = 0; index < visible.size(); index++) {
            String key = visible.get(index);
            graphics.text(
                    screen.fontRenderer(),
                    screen.fontRenderer().plainSubstrByWidth(key, 64),
                    screen.left() + 87,
                    screen.top() + 82 + index * 28,
                    0xFFFFFFFF,
                    false);
            graphics.text(
                    screen.fontRenderer(),
                    "=",
                    screen.left() + 154,
                    screen.top() + 82 + index * 28,
                    0xFFFFFFFF,
                    false);
        }
        if (!canClose())
            graphics.text(
                    screen.fontRenderer(),
                    Component.translatable("gui.leafia.panel.invalid_value"),
                    screen.left() + 60,
                    screen.top() + 242,
                    0xFFAA0000,
                    false);
    }
}
