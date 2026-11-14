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

package com.leafia.control.editor;

import com.leafia.control.ControlEvent;
import com.leafia.control.NodeSystem;
import com.leafia.control.graph.GraphControl;
import com.leafia.control.nodes.*;
import com.leafia.control.nodes.Node;
import com.leafia.control.nodes.NodeBoolean;
import com.leafia.control.nodes.NodeBuffer;
import com.leafia.control.nodes.NodeCancelEvent;
import com.leafia.control.nodes.NodeCompositeRead;
import com.leafia.control.nodes.NodeCompositeWrite;
import com.leafia.control.nodes.NodeConditional;
import com.leafia.control.nodes.NodeEventBroadcast;
import com.leafia.control.nodes.NodeFunction;
import com.leafia.control.nodes.NodeGetVar;
import com.leafia.control.nodes.NodeIC10;
import com.leafia.control.nodes.NodeInput;
import com.leafia.control.nodes.NodeMath;
import com.leafia.control.nodes.NodeQueryBlock;
import com.leafia.control.nodes.NodeRedstoneInput;
import com.leafia.control.nodes.NodeRedstoneOutput;
import com.leafia.control.nodes.NodeSetVar;
import com.leafia.control.nodes.cursed.*;
import com.leafia.control.nodes.cursed.NodeAddString;
import com.leafia.control.nodes.cursed.NodeBulkQuery;
import com.leafia.control.nodes.cursed.NodeCache;
import com.leafia.control.nodes.cursed.NodeClock;
import com.leafia.control.nodes.cursed.NodeFormat;
import com.leafia.control.nodes.cursed.NodeGraphAdd;
import com.leafia.control.nodes.cursed.NodeGraphBounds;
import com.leafia.control.nodes.cursed.NodeParseFloat;
import com.leafia.control.nodes.cursed.NodePulse;
import com.leafia.control.nodes.cursed.NodeRNG;
import com.leafia.control.nodes.cursed.NodeRNGDecimal;
import com.leafia.control.nodes.cursed.NodeRoRReceiver;
import com.leafia.control.nodes.cursed.NodeRoRSender;
import com.leafia.control.nodes.cursed.NodeSIPfx;
import com.leafia.control.nodes.cursed.NodeSRLatch;
import com.leafia.control.nodes.cursed.NodeSounder;
import com.leafia.control.nodes.cursed.NodeSubString;
import com.leafia.control.nodes.cursed.NodeSummarizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;

public final class NodeCatalog {
    private NodeCatalog() {}

    public record Context(
            NodeSystem system,
            ControlEvent event,
            boolean sendGraph,
            List<ControlEvent> broadcastableEvents) {}

    public enum Category {
        INPUT(0, 1, 0),
        OUTPUT(1, 0, 0),
        MATH(1, 1, 0),
        BOOLEAN(1, 0, 1),
        LOGIC(.4F, .4F, 1),
        PACK(1, .399F, .842F),
        TEXT(.2F, .8F, 1),
        UTILITY(1, .614F, .189F);

        public final float red;
        public final float green;
        public final float blue;

        Category(float red, float green, float blue) {
            this.red = red;
            this.green = green;
            this.blue = blue;
        }

        public String titleKey() {
            return "gui.leafia.control.category." + name().toLowerCase(Locale.ROOT);
        }

        public Component title() {
            return Component.translatable(titleKey());
        }
    }

    public enum Entry {
        EVENT_DATA("input", Category.INPUT),
        GET_VARIABLE("getVar", Category.INPUT),
        QUERY_BLOCK("queryBlock", Category.INPUT),
        REDSTONE_INPUT("redstoneInput", Category.INPUT),
        BULK_QUERY("bulkQuery", Category.INPUT),
        GRAPH_BOUNDS("leafia_graph_bounds", Category.INPUT),
        RECEIVE_ROR("leafia_ror_receiver", Category.INPUT),
        BROADCAST("eventBroadcast", Category.OUTPUT),
        CANCEL("cancelEvent", Category.OUTPUT),
        SET_VARIABLE("setVar", Category.OUTPUT),
        REDSTONE_OUTPUT("redstoneOutput", Category.OUTPUT),
        PLAY_SOUND("sounder", Category.OUTPUT),
        GRAPH_ADD("leafia_graph", Category.OUTPUT),
        TRANSMIT_ROR("leafia_ror_sender", Category.OUTPUT),
        MATH_NODE("math", Category.MATH),
        BOOLEAN_NODE("boolean", Category.BOOLEAN),
        PULSE("leafia_pulse", Category.BOOLEAN),
        SR_LATCH("leafia_sr_latch", Category.BOOLEAN),
        FUNCTION("function", Category.LOGIC),
        BUFFER("buffer", Category.LOGIC),
        CONDITIONAL("conditional", Category.LOGIC),
        PACK_READ("composite_read", Category.PACK),
        PACK_WRITE("composite_write", Category.PACK),
        IC10_SEQUENCE("leafia_ic10", Category.PACK),
        ADD_STRING("addString", Category.TEXT),
        SUBSTRING("subString", Category.TEXT),
        SI_PREFIX("sipfx", Category.TEXT),
        FORMAT("format", Category.TEXT),
        CACHE("leafia_cache", Category.UTILITY),
        CLOCK("leafia_clock", Category.UTILITY),
        RNG("leafia_rng", Category.UTILITY),
        DECIMAL_RNG("leafia_rng_d", Category.UTILITY),
        SUMMARIZER("leafia_summarizer", Category.UTILITY),
        TEXT_TO_NUMBER("leafia_parse_float", Category.UTILITY);

        public final String type;
        public final Category category;

        Entry(String type, Category category) {
            this.type = type;
            this.category = category;
        }

        public String titleKey() {
            return "gui.leafia.control.node." + type;
        }

        public Component title() {
            return Component.translatable(titleKey());
        }

        public boolean available(Context context) {
            return switch (this) {
                case GRAPH_BOUNDS, GRAPH_ADD -> context.system.parent instanceof GraphControl;
                case BROADCAST -> !context.sendGraph && !context.broadcastableEvents.isEmpty();
                case CANCEL -> context.sendGraph;
                default -> true;
            };
        }

        public Node create(Context context, float x, float y) {
            if (!available(context))
                throw new IllegalArgumentException(
                        "Node " + type + " is unavailable in this graph");
            var control = context.system.parent;
            return switch (this) {
                case EVENT_DATA -> {
                    yield new NodeInput(x, y, "Event Data").setSchema(context.system.eventFields());
                }
                case GET_VARIABLE -> new NodeGetVar(x, y, control);
                case QUERY_BLOCK -> new NodeQueryBlock(x, y, control);
                case REDSTONE_INPUT -> new NodeRedstoneInput(x, y, control);
                case BULK_QUERY -> new NodeBulkQuery(x, y, control);
                case GRAPH_BOUNDS -> new NodeGraphBounds(x, y, control);
                case RECEIVE_ROR ->
                        new NodeRoRReceiver(x, y, control.panel.parent.getControlWorld());
                case BROADCAST -> new NodeEventBroadcast(x, y, context.broadcastableEvents);
                case CANCEL -> new NodeCancelEvent(x, y);
                case SET_VARIABLE -> new NodeSetVar(x, y, control);
                case REDSTONE_OUTPUT -> new NodeRedstoneOutput(x, y);
                case PLAY_SOUND -> new NodeSounder(x, y);
                case GRAPH_ADD -> new NodeGraphAdd(x, y, control);
                case TRANSMIT_ROR ->
                        new NodeRoRSender(x, y, control.panel.parent.getControlWorld());
                case MATH_NODE -> new NodeMath(x, y);
                case BOOLEAN_NODE -> new NodeBoolean(x, y);
                case PULSE -> new NodePulse(x, y);
                case SR_LATCH -> new NodeSRLatch(x, y);
                case FUNCTION -> new NodeFunction(x, y);
                case BUFFER -> new NodeBuffer(x, y);
                case CONDITIONAL -> new NodeConditional(x, y);
                case PACK_READ -> new NodeCompositeRead(x, y);
                case PACK_WRITE -> new NodeCompositeWrite(x, y);
                case IC10_SEQUENCE -> new NodeIC10(x, y, control);
                case ADD_STRING -> new NodeAddString(x, y);
                case SUBSTRING -> new NodeSubString(x, y);
                case SI_PREFIX -> new NodeSIPfx(x, y);
                case FORMAT -> new NodeFormat(x, y);
                case CACHE -> new NodeCache(x, y);
                case CLOCK -> new NodeClock(x, y, control.panel.parent.getControlWorld());
                case RNG -> new NodeRNG(x, y, control.panel.parent.getControlWorld());
                case DECIMAL_RNG ->
                        new NodeRNGDecimal(x, y, control.panel.parent.getControlWorld());
                case SUMMARIZER -> new NodeSummarizer(x, y);
                case TEXT_TO_NUMBER -> new NodeParseFloat(x, y);
            };
        }
    }

    public static List<Entry> available(Context context, Category category) {
        List<Entry> entries = new ArrayList<>();
        for (Entry entry : Entry.values()) {
            if (entry.category == category && entry.available(context)) entries.add(entry);
        }
        return List.copyOf(entries);
    }

    public static Entry get(String type) {
        for (Entry entry : Entry.values()) {
            if (entry.type.equals(type)) return entry;
        }
        throw new IllegalArgumentException("Unknown editor node: " + type);
    }
}
