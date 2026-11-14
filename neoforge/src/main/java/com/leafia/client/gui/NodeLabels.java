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

import com.leafia.control.NodeConnection;
import com.leafia.control.editor.NodeCatalog;
import com.leafia.control.nodes.Node;
import com.leafia.control.nodes.NodeBoolean;
import com.leafia.control.nodes.NodeInput;
import com.leafia.control.nodes.NodeMath;
import java.util.Locale;
import java.util.Set;
import net.minecraft.network.chat.Component;

final class NodeLabels {
    private static final Set<String> PORTS =
            Set.of(
                    "Output",
                    "Input",
                    "Delay",
                    "do cancel",
                    "Value",
                    "Signal",
                    "Key",
                    "Modified Signal",
                    "Enable",
                    "Base Signal",
                    "Default",
                    "Cancel",
                    "Min",
                    "Max",
                    "Strength",
                    "Pulse",
                    "Set",
                    "Reset",
                    "Highest",
                    "Lowest",
                    "Volume",
                    "Pitch",
                    "Error",
                    "Line",
                    "Frequency",
                    "Input 1",
                    "Input 2",
                    "Shortened",
                    "Show Full",
                    "Start",
                    "End",
                    "Clock Signal",
                    "Uptime",
                    "Downtime",
                    "Is Error",
                    "Random",
                    "Summary",
                    "New Value",
                    "Clear",
                    "Trim Count");

    private NodeLabels() {}

    static Component title(Node node) {
        if (node instanceof NodeMath math) return NodeFields.mathName(math.operation());
        if (node instanceof NodeBoolean bool) return Component.literal(bool.operation().name());
        if (node instanceof NodeInput input && !input.name().equals("Event Data"))
            return Component.literal(input.name());
        return switch (node.type()) {
            case "cancelEvent", "bulkQuery", "addString" ->
                    Component.translatable("gui.leafia.control.header." + node.type());
            default -> NodeCatalog.get(node.type()).title();
        };
    }

    static Component port(NodeConnection<?> connection) {
        if (connection.parent instanceof NodeInput) return Component.literal(connection.name);
        if (connection.name.matches("Input \\d+"))
            return Component.translatable(
                    "gui.leafia.control.port.input_index", connection.name.substring(6));
        if (PORTS.contains(connection.name)) {
            return Component.translatable(
                    "gui.leafia.control.port."
                            + connection
                                    .name
                                    .toLowerCase(Locale.ROOT)
                                    .replaceAll("[^a-z0-9]+", "_")
                                    .replaceAll("^_|_$", ""));
        }
        return Component.literal(connection.name);
    }
}
