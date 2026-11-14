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

import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFormatException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;

public final class VariableEditsCodec {
    private VariableEditsCodec() {}

    private record Target(VariableScope scope, String name) {}

    public static List<VariableEdit> lastIntent(List<VariableEdit> edits) {
        if (edits.size() > PanelLimits.MAX_VARIABLES * (PanelLimits.MAX_CONTROLS + 1)) {
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    EditPath.of(EditPath.Field.VARIABLES),
                    "Too many variable edits");
        }
        var result = new LinkedHashMap<Target, VariableEdit>();
        for (var edit : edits) {
            validateName(edit.name());
            result.put(new Target(edit.scope(), edit.name()), edit);
        }
        return List.copyOf(result.values());
    }

    public static CompoundTag encode(List<VariableEdit> edits) {
        var result = new CompoundTag();
        var index = 0;
        for (var edit : lastIntent(edits)) {
            var tag = new CompoundTag();
            switch (edit.scope()) {
                case VariableScope.Global _ ->
                        tag.putString("scope", "global");
                case VariableScope.ControlScope local -> {
                    tag.putString("scope", "control");
                    tag.putString("control", local.id().toString());
                }
            }
            tag.putString("name", edit.name());
            switch (edit) {
                case VariableEdit.SetValue set -> {
                    tag.putString("kind", "set");
                    tag.put("value", set.value().writeToNBT());
                }
                case VariableEdit.Remove _ ->
                        tag.putString("kind", "remove");
            }
            result.put("e" + index++, tag);
        }
        return result;
    }

    public static List<VariableEdit> decode(CompoundTag edits) {
        if (edits.size() > PanelLimits.MAX_VARIABLES * (PanelLimits.MAX_CONTROLS + 1)) {
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    EditPath.of(EditPath.Field.VARIABLES),
                    "Too many variable edits");
        }
        var result = new ArrayList<VariableEdit>();
        for (var index = 0; index < edits.size(); index++) {
            var tag =
                    edits.getCompound("e" + index)
                            .orElseThrow(() -> invalid("Missing variable operation"));
            var scopeName = text(tag, "scope");
            VariableScope scope =
                    switch (scopeName) {
                        case "global" -> VariableScope.Global.INSTANCE;
                        case "control" -> {
                            var raw = text(tag, "control");
                            var id =
                                    PanelTagRead.uuid(
                                            raw,
                                            EditPath.of(EditPath.Field.VARIABLES).entry("control"));
                            yield new VariableScope.ControlScope(id);
                        }
                        default -> throw invalid("Unknown variable scope");
                    };
            var name = text(tag, "name");
            validateName(name);
            var kind = text(tag, "kind");
            var allowed = new HashSet<>(Set.of("scope", "name", "kind"));
            if (scope instanceof VariableScope.ControlScope) allowed.add("control");
            switch (kind) {
                case "set" -> {
                    allowed.add("value");
                    try {
                        result.add(
                                new VariableEdit.SetValue(
                                        scope, name, DataValue.newFromNBT(tag.get("value"))));
                    } catch (DataValueFormatException invalid) {
                        throw new PanelFormatException(
                                EditError.INVALID_VALUE,
                                EditPath.of(EditPath.Field.VARIABLES).element(index).entry(name),
                                "Invalid variable operation value",
                                invalid);
                    }
                }
                case "remove" -> result.add(new VariableEdit.Remove(scope, name));
                default -> throw invalid("Unknown variable operation");
            }
            if (!allowed.equals(tag.keySet()))
                throw invalid("Variable operation fields differ from its schema");
        }
        return lastIntent(result);
    }

    private static String text(CompoundTag tag, String field) {
        var value = PanelTagRead.text(tag, field);
        if (value.length() > PanelLimits.MAX_KEY_LENGTH)
            throw invalid("Variable operation text exceeds its limit");
        return value;
    }

    private static void validateName(String name) {
        if (name.isEmpty() || name.length() > PanelLimits.MAX_KEY_LENGTH)
            throw invalid("Invalid variable name");
    }

    private static PanelFormatException invalid(String message) {
        return new PanelFormatException(
                EditError.INVALID_VALUE, EditPath.of(EditPath.Field.VARIABLES), message);
    }
}
