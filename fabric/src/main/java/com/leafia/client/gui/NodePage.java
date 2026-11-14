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

import com.hbm.util.GameTime;
import com.leafia.control.Control;
import com.leafia.control.ControlEvent;
import com.leafia.control.EditOutcome.Failure;
import com.leafia.control.InputPort;
import com.leafia.control.NodeConnection;
import com.leafia.control.NodeSystem;
import com.leafia.control.PortEdits;
import com.leafia.control.RuntimeProblem;
import com.leafia.control.editor.NodeCatalog;
import com.leafia.control.editor.ValueLiterals;
import com.leafia.control.nodes.Node;
import com.leafia.control.nodes.NodeEventBroadcast;
import com.leafia.control.nodes.NodeFunction;
import com.leafia.control.nodes.NodeQueryBlock;
import com.leafia.control.nodes.cursed.NodeBulkQuery;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueComposite;
import com.leafia.control.types.DataValueEnum;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

final class NodePage implements PanelPage {
    private record Editing(
            Node node, NodeConnection<?> port, NodeFields.Field field, IC10TextBuffer text) {}

    private final ControlPanelScreen screen;
    private final Control control;
    private final ControlEvent event;
    private final boolean sendGraph;
    private final List<ControlEvent> broadcastable;
    private final NodeSystem system;
    private String graphPath;
    private String graphPrefix;
    private final Map<Node, String> functionGraphPaths = new IdentityHashMap<>();
    private List<RuntimeProblem> runtimeProblems = List.of();
    private final Set<Node> selected = new LinkedHashSet<>();
    private final Map<Node, List<NodeFields.Field>> fields = new IdentityHashMap<>();
    private Node active;
    private NodeConnection<?> connection;
    private NodePopup popup;
    private boolean popupWorld;
    private Editing editing;
    private boolean invalidNumber;
    private boolean panning;
    private boolean dragging;
    private float gridX;
    private float gridY;
    private float scale = 1;
    private boolean viewInitialized;
    private float mouseX;
    private float mouseY;
    private long endpointRevision;
    private long messageUntil;
    private Component message;

    NodePage(
            ControlPanelScreen screen,
            Control control,
            ControlEvent event,
            boolean sendGraph,
            List<ControlEvent> broadcastable,
            NodeSystem system) {
        this.screen = screen;
        this.control = control;
        this.event = event;
        this.sendGraph = sendGraph;
        this.broadcastable = List.copyOf(broadcastable);
        this.system = system;
        graphPath = (sendGraph ? "send/" : "receive/") + event.name;
        graphPrefix = graphPath + "/";
    }

    @Override
    public void init() {
        screen.button("gui.leafia.control.nodes.back", 7, 13, 30, 20, screen::pop);
        screen.button(
                "gui.leafia.control.nodes.variables",
                54,
                13,
                58,
                20,
                () -> screen.openVariables(control));
        fields.clear();
        if (!viewInitialized) {
            frameGraph();
            viewInitialized = true;
        }
        endpointRevision = screen.endpointsRevision();
    }

    private void frameGraph() {
        double minX = Double.POSITIVE_INFINITY, minY = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;
        for (Node node : system.nodes) {
            float[] bounds = node.getBoundingBox();
            if (!Float.isFinite(bounds[0])
                    || !Float.isFinite(bounds[1])
                    || !Float.isFinite(bounds[2])
                    || !Float.isFinite(bounds[3])) continue;
            minX = Math.min(minX, bounds[0]);
            minY = Math.min(minY, bounds[1]);
            maxX = Math.max(maxX, bounds[2]);
            maxY = Math.max(maxY, bounds[3]);
        }
        if (!Double.isFinite(minX)) return;
        scale =
                (float)
                        Math.clamp(
                                Math.max(
                                        1,
                                        Math.max(
                                                (maxX - minX + 20) / 192,
                                                (maxY - minY + 20) / 192)),
                                .25,
                                2.5);
        float nextX = (float) ((minX + maxX) / 2 - 152 * scale);
        float nextY = (float) (146 * scale - (minY + maxY) / 2);
        if (Float.isFinite(nextX) && Float.isFinite(nextY)) {
            gridX = nextX;
            gridY = nextY;
        }
    }

    private NodeCatalog.Context context() {
        return new NodeCatalog.Context(system, event, sendGraph, broadcastable);
    }

    private List<NodeFields.Field> fields(Node node) {
        return fields.computeIfAbsent(
                node,
                current ->
                        NodeFields.create(
                                screen,
                                system,
                                current,
                                () -> {
                                    NodePage child =
                                            new NodePage(
                                                    screen,
                                                    control,
                                                    event,
                                                    sendGraph,
                                                    broadcastable,
                                                    system.subSystems.get(current));
                                    child.graphPath = graphPrefix + current.id();
                                    child.graphPrefix = child.graphPath + "/";
                                    child.gridX = gridX;
                                    child.gridY = gridY;
                                    child.scale = scale;
                                    child.viewInitialized = true;
                                    screen.push(child);
                                },
                                () -> fields.remove(current)));
    }

    @Override
    public void tick() {
        if (endpointRevision != screen.endpointsRevision()) {
            endpointRevision = screen.endpointsRevision();
            fields.keySet()
                    .removeIf(
                            node ->
                                    node instanceof NodeQueryBlock
                                            || node instanceof NodeEventBroadcast
                                            || node instanceof NodeBulkQuery);
        }
    }

    @Override
    public void background(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        screen.base(graphics, NodeDraw.BACKGROUND);
        screen.base(graphics, NodeDraw.FRAME);
    }

    private float worldX(double x) {
        return (float) ((x - screen.left()) * scale + gridX);
    }

    private float worldY(double y) {
        return (float) ((y - screen.top()) * scale - gridY);
    }

    @Override
    public void foreground(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        runtimeProblems = screen.runtimeProblems(control);
        RuntimeProblem visibleProblem = null;
        for (RuntimeProblem problem : runtimeProblems) {
            if (!problem.graph().equals(graphPath) && !problem.graph().startsWith(graphPrefix))
                continue;
            graphics.enableScissor(
                    screen.left() + 56, screen.top() + 36, screen.left() + 248, screen.top() + 49);
            NodeDraw.text(
                    graphics,
                    screen.fontRenderer(),
                    Component.translatable(problem.code().translationKey(), problem.detail()),
                    screen.left() + 57,
                    screen.top() + 38,
                    .7F,
                    0xFFFF5555);
            graphics.disableScissor();
            visibleProblem = problem;
            break;
        }
        long omitted = screen.omittedRuntimeProblems(control);
        graphics.centeredText(
                screen.fontRenderer(),
                omitted == 0
                        ? Component.translatable("gui.leafia.control.nodes.add_hint")
                        : Component.translatable(
                                "gui.leafia.control.runtime.omitted", Long.toString(omitted)),
                screen.left() + 173,
                screen.top() + 20,
                omitted == 0 ? 0xFF777777 : 0xFFFF5555);
        graphics.enableScissor(
                screen.left() + 56, screen.top() + 50, screen.left() + 248, screen.top() + 242);
        drawGrid(graphics);
        if (drawableCanvas()) {
            graphics.pose().pushMatrix();
            graphics.pose()
                    .translate(screen.left(), screen.top())
                    .scale(1 / scale, 1 / scale)
                    .translate(-gridX, gridY);
            float wx = worldX(mouseX);
            float wy = worldY(mouseY);
            float lineWidth =
                    (float) (3 * scale / Minecraft.getInstance().getWindow().getGuiScale());
            for (Node node : system.nodes) {
                for (NodeConnection<?> input : node.inputs) {
                    NodeConnection<?> output = ((InputPort<?>) input).sourcePort();
                    if (output != null
                            && input.drawsLine()
                            && drawableLine(
                                    portX(input), portY(input), portX(output), portY(output)))
                        NodeDraw.line(
                                graphics,
                                portX(input),
                                portY(input),
                                portX(output),
                                portY(output),
                                lineWidth,
                                0xFFFFFFFF);
                }
            }
            if (connection != null) connection = PortEdits.currentPort(connection);
            if (connection != null) {
                NodeConnection<?> target = portAt(wx, wy, connection);
                float endX = target == null ? wx : portX(target),
                        endY = target == null ? wy : portY(target);
                if (drawableLine(portX(connection), portY(connection), endX, endY))
                    NodeDraw.line(
                            graphics,
                            portX(connection),
                            portY(connection),
                            endX,
                            endY,
                            lineWidth,
                            0xFFFFFFFF);
            }
            for (Node node : system.nodes) if (drawableNode(node)) drawNode(graphics, node, wx, wy);
            if (popup != null && popupWorld) popup.render(graphics, screen.fontRenderer(), wx, wy);
            graphics.pose().popMatrix();
        }
        graphics.disableScissor();
        if (popup != null && !popupWorld)
            popup.render(graphics, screen.fontRenderer(), mouseX, mouseY);
        if (invalidNumber && editing != null)
            NodeDraw.tooltip(
                    graphics,
                    screen.fontRenderer(),
                    List.of(
                            Component.translatable(
                                    "gui.leafia.control.nodes.invalid_number",
                                    editing.text.source())),
                    mouseX + 6,
                    mouseY + 6,
                    .5F);
        else if (visibleProblem != null
                && NodeDraw.inside(
                        mouseX,
                        mouseY,
                        screen.left() + 56,
                        screen.top() + 36,
                        screen.left() + 248,
                        screen.top() + 49)) {
            Component location =
                    visibleProblem.receiverIndex() < 0
                            ? Component.translatable(
                                    "gui.leafia.control.runtime.location",
                                    visibleProblem.graph(),
                                    visibleProblem.event(),
                                    visibleProblem.nodeId())
                            : Component.translatable(
                                    "gui.leafia.control.runtime.receiver_location",
                                    visibleProblem.graph(),
                                    visibleProblem.event(),
                                    visibleProblem.receiverIndex(),
                                    visibleProblem.nodeId());
            NodeDraw.tooltip(
                    graphics,
                    screen.fontRenderer(),
                    List.of(
                            Component.translatable(
                                    visibleProblem.code().translationKey(),
                                    visibleProblem.detail()),
                            location),
                    mouseX + 6,
                    mouseY + 6,
                    .5F);
        } else if (message != null && GameTime.now() < messageUntil)
            NodeDraw.tooltip(
                    graphics, screen.fontRenderer(), List.of(message), mouseX + 6, mouseY + 6, .5F);
    }

    private void drawGrid(GuiGraphicsExtractor graphics) {
        if (!validView()) return;
        double phaseX = ((double) gridX % 256 + 56 * (double) scale) % 256;
        double phaseY = (-(double) gridY % 256 + 50 * (double) scale) % 256;
        if (phaseX < 0) phaseX += 256;
        if (phaseY < 0) phaseY += 256;
        float left = screen.left() + 56 - (float) (phaseX / scale);
        float top = screen.top() + 50 - (float) (phaseY / scale);
        float tile = 256 / scale;
        int columns = (int) Math.ceil(192 * (double) scale / 256) + 1;
        int rows = (int) Math.ceil(192 * (double) scale / 256) + 1;
        for (int column = 0; column < columns; column++)
            for (int row = 0; row < rows; row++) {
                graphics.pose().pushMatrix();
                graphics.pose()
                        .translate(left + column * tile, top + row * tile)
                        .scale(1 / scale, 1 / scale);
                graphics.blit(
                        RenderPipelines.GUI_TEXTURED,
                        NodeDraw.GRID,
                        0,
                        0,
                        0,
                        0,
                        256,
                        256,
                        256,
                        256,
                        0xFF333333);
                graphics.pose().popMatrix();
            }
    }

    private boolean validView() {
        return Float.isFinite(gridX)
                && Float.isFinite(gridY)
                && Float.isFinite(scale)
                && scale >= .25F
                && scale <= 2.5F;
    }

    private boolean drawableCanvas() {
        return validView()
                && Float.isFinite((float) ((double) gridX / scale))
                && Float.isFinite((float) ((double) gridY / scale));
    }

    private boolean drawablePoint(float x, float y) {
        return Float.isFinite(x)
                && Float.isFinite(y)
                && Float.isFinite((float) ((double) x / scale))
                && Float.isFinite((float) ((double) y / scale))
                && Float.isFinite((float) (((double) x - gridX) / scale))
                && Float.isFinite((float) (((double) y + gridY) / scale));
    }

    private boolean visibleBounds(double minX, double minY, double maxX, double maxY) {
        double left = gridX + 56 * (double) scale, top = 50 * (double) scale - gridY;
        double right = gridX + 248 * (double) scale, bottom = 242 * (double) scale - gridY;
        return maxX >= left && minX <= right && maxY >= top && minY <= bottom;
    }

    private boolean drawableNode(Node node) {
        float[] bounds = node.getBoundingBox();
        return drawablePoint(bounds[0], bounds[1])
                && drawablePoint(bounds[2], bounds[3])
                && visibleBounds(bounds[0], bounds[1], bounds[2], bounds[3]);
    }

    private boolean drawableLine(float x0, float y0, float x1, float y1) {
        return drawablePoint(x0, y0)
                && drawablePoint(x1, y1)
                && Float.isFinite((float) (Math.hypot((double) x1 - x0, (double) y1 - y0) / scale))
                && visibleBounds(
                        Math.min(x0, x1), Math.min(y0, y1), Math.max(x0, x1), Math.max(y0, y1));
    }

    private void drawNode(GuiGraphicsExtractor graphics, Node node, float mouseX, float mouseY) {
        boolean refused = false;
        String functionPath =
                node instanceof NodeFunction
                        ? functionGraphPaths.computeIfAbsent(
                                node, current -> graphPrefix + current.id())
                        : null;
        for (RuntimeProblem problem : runtimeProblems) {
            String path = problem.graph();
            if (path.equals(graphPath) && problem.nodeId().equals(node.id())
                    || functionPath != null
                            && path.startsWith(functionPath)
                            && (path.length() == functionPath.length()
                                    || path.charAt(functionPath.length()) == '/')) {
                refused = true;
                break;
            }
        }
        if (refused || selected.contains(node)) {
            int outline =
                    refused
                            ? 0xFFFF5555
                            : active == node
                                    ? NodeDraw.color(.7F, .7F, .7F, 1)
                                    : NodeDraw.color(1, .5F, .1F, 1);
            NodeDraw.atlas(
                    graphics, node.posX() - .5F, node.posY() - .5F, 41, 7, 0, 112, 80, 12, outline);
            NodeDraw.atlas(
                    graphics,
                    node.posX() - .5F,
                    node.posY() + 6,
                    41,
                    node.size() + .5F,
                    0,
                    124,
                    80,
                    2,
                    outline);
            NodeDraw.atlas(
                    graphics,
                    node.posX() - .5F,
                    node.posY() + 6 + node.size(),
                    41,
                    1.5F,
                    0,
                    126,
                    80,
                    2,
                    outline);
        }
        NodeDraw.atlas(graphics, node.posX(), node.posY(), 40, 6, 0, 0, 80, 12, -1);
        NodeDraw.atlas(graphics, node.posX(), node.posY() + 6, 40, node.size(), 0, 12, 80, 2, -1);
        NodeDraw.atlas(
                graphics, node.posX(), node.posY() + 6 + node.size(), 40, 1, 0, 14, 80, 2, -1);
        NodeCatalog.Category category = NodeCatalog.get(node.type()).category;
        NodeDraw.atlas(
                graphics,
                node.posX(),
                node.posY() + 1,
                40,
                5,
                0,
                16,
                80,
                10,
                NodeDraw.color(category.red, category.green, category.blue, 1));
        NodeDraw.text(
                graphics,
                screen.fontRenderer(),
                NodeLabels.title(node),
                node.posX() + 2,
                node.posY() + 1.5F,
                .5F,
                0xFF2F2F2F);
        List<NodeFields.Field> controls = fields(node);
        for (int i = 0; i < controls.size(); i++)
            drawField(graphics, node, controls.get(i), i, mouseX, mouseY);
        for (NodeConnection<?> output : node.outputs) drawPort(graphics, output, mouseX, mouseY);
        for (NodeConnection<?> input : node.inputs) drawPort(graphics, input, mouseX, mouseY);
    }

    private void drawField(
            GuiGraphicsExtractor graphics,
            Node node,
            NodeFields.Field field,
            int row,
            float mouseX,
            float mouseY) {
        float y = node.posY() + row * 8 + 8;
        if (field.kind() == NodeFields.Kind.TEXT) {
            NodeDraw.atlas(graphics, node.posX() - 2, y - 1, 40, 6, 0, 26, 80, 12, 0xFF999999);
            if (editing != null && editing.field == field) drawEditing(graphics, node.posX(), y);
            else {
                NodeDraw.text(
                        graphics,
                        screen.fontRenderer(),
                        field.label(),
                        node.posX() + 4.4F,
                        y + .4F,
                        .4F,
                        0xFFAFAFAF);
                Component value = Component.literal(shortValue(field.value()));
                NodeDraw.text(
                        graphics,
                        screen.fontRenderer(),
                        value,
                        node.posX() + 35.6F - screen.fontRenderer().width(value) * .4F,
                        y + .4F,
                        .4F,
                        0xFFAFAFAF);
            }
            return;
        }
        NodeDraw.atlas(graphics, node.posX() + 4, y, 32, 6, 0, 114, 78, 12, -1);
        NodeDraw.text(
                graphics,
                screen.fontRenderer(),
                field.label(),
                node.posX() + 19.05F - screen.fontRenderer().width(field.label()) * .175F,
                y + 1.75F,
                .35F,
                0xFF5F5F5F);
        if (field.kind() == NodeFields.Kind.DROPDOWN)
            arrow(graphics, node.posX() + 31.5F, y + 2.5F);
    }

    private void arrow(GuiGraphicsExtractor graphics, float x, float y) {
        float px = x + screen.fontRenderer().width("^") * .4F;
        float py = y + screen.fontRenderer().lineHeight * .2F;
        graphics.pose().pushMatrix();
        graphics.pose()
                .translate(px, py)
                .scale(.5F, .5F)
                .rotate((float) Math.PI)
                .translate(-px, -py);
        NodeDraw.text(graphics, screen.fontRenderer(), Component.literal("^"), x, y, 1, 0xFF5F5F5F);
        graphics.pose().popMatrix();
    }

    private void drawPort(
            GuiGraphicsExtractor graphics, NodeConnection<?> port, float mouseX, float mouseY) {
        float x = portX(port) - 2;
        float y = portY(port) - 2;
        NodeDraw.atlas(
                graphics,
                x,
                y,
                4,
                4,
                80,
                0,
                8,
                8,
                NodeDraw.color(port.type.red(), port.type.green(), port.type.blue(), 1));
        boolean field =
                port.isInput
                        && port.type != DataValue.DataType.COMPOSITE
                        && port.sourceNode() == null;
        if (field) {
            if (port.type == DataValue.DataType.ENUM) {
                NodeDraw.atlas(graphics, port.parent.posX() + 4, y, 32, 6, 0, 114, 78, 12, -1);
                Component value = Component.literal(port.defaultValue().toString());
                NodeDraw.text(
                        graphics,
                        screen.fontRenderer(),
                        value,
                        port.parent.posX() + 19.05F - screen.fontRenderer().width(value) * .175F,
                        y + 1.75F,
                        .35F,
                        0xFF5F5F5F);
                arrow(graphics, port.parent.posX() + 31.5F, y + 2.5F);
                return;
            }
            int tint =
                    NodeDraw.inside(
                                    mouseX,
                                    mouseY,
                                    port.parent.posX() + 3,
                                    y - 1,
                                    port.parent.posX() + 37,
                                    y + 5)
                            ? -1
                            : 0xFF999999;
            NodeDraw.atlas(graphics, x, y - 1, 40, 6, 0, 26, 80, 12, tint);
        }
        if (editing != null && editing.port == port) {
            drawEditing(graphics, port.parent.posX(), y);
            return;
        }
        Component name = NodeLabels.port(port);
        NodeDraw.text(
                graphics,
                screen.fontRenderer(),
                name,
                port.isInput ? x + 6.4F : x - (screen.fontRenderer().width(name) + 1) * .4F,
                y + .4F,
                .4F,
                port.isInput ? 0xFFAFAFAF : 0xFF2F2F2F);
        if (field) {
            Component value = Component.literal(shortValue(port.defaultValue().toString()));
            float valueRight = port.type == DataValue.DataType.GENERIC ? 31 : 37.6F;
            NodeDraw.text(
                    graphics,
                    screen.fontRenderer(),
                    value,
                    x + valueRight - screen.fontRenderer().width(value) * .4F,
                    y + .4F,
                    .4F,
                    0xFFAFAFAF);
            if (port.type == DataValue.DataType.GENERIC)
                arrow(graphics, port.parent.posX() + 34, y + 2.5F);
        }
    }

    private static String shortValue(String value) {
        return value.codePointCount(0, value.length()) > 5
                ? value.substring(0, value.offsetByCodePoints(0, 5))
                : value;
    }

    private void drawEditing(GuiGraphicsExtractor graphics, float x, float y) {
        String value = editing.text.source();
        int caret = editing.text.caret();
        float advance = screen.fontRenderer().width(value.substring(0, caret)) * .4F;
        float scroll = Math.max(0, advance - 29);
        graphics.enableScissor((int) (x + 3), (int) (y - 1), (int) (x + 37), (int) (y + 6));
        if (editing.text.hasSelection()) {
            float start =
                    screen.fontRenderer().width(value.substring(0, editing.text.selectionStart()))
                            * .4F;
            float end =
                    screen.fontRenderer().width(value.substring(0, editing.text.selectionEnd()))
                            * .4F;
            NodeDraw.fill(graphics, x + 4.4F + start - scroll, y, end - start, 4, 0x66389EDE);
        }
        NodeDraw.text(
                graphics,
                screen.fontRenderer(),
                Component.literal(value),
                x + 4.4F - scroll,
                y + .4F,
                .4F,
                invalidNumber ? 0xFFFF5555 : 0xFFAFAFAF);
        if (GameTime.ticks() % 20 > 10)
            NodeDraw.fill(graphics, x + 4.4F + advance - scroll, y + 3.2F, 2.4F, .4F, 0xFFAFAFAF);
        graphics.disableScissor();
    }

    private float portX(NodeConnection<?> port) {
        return port.parent.posX() + (port.isInput ? 0 : 40);
    }

    private float portY(NodeConnection<?> port) {
        return port.parent.posY()
                + fields(port.parent).size() * 8
                + (port.isInput ? port.parent.outputs.size() * 8 : 0)
                + port.index * 8
                + 10;
    }

    private NodeConnection<?> portAt(float x, float y, NodeConnection<?> origin) {
        for (int i = system.nodes.size() - 1; i >= 0; i--) {
            Node node = system.nodes.get(i);
            for (NodeConnection<?> port : node.inputs)
                if (eligible(port, origin)
                        && NodeDraw.inside(
                                x,
                                y,
                                portX(port) - 2,
                                portY(port) - 2,
                                portX(port) + 2,
                                portY(port) + 2)) return port;
            for (NodeConnection<?> port : node.outputs)
                if (eligible(port, origin)
                        && NodeDraw.inside(
                                x,
                                y,
                                portX(port) - 2,
                                portY(port) - 2,
                                portX(port) + 2,
                                portY(port) + 2)) return port;
        }
        return null;
    }

    private static boolean eligible(NodeConnection<?> port, NodeConnection<?> origin) {
        if (origin == null) return true;
        origin = PortEdits.currentPort(origin);
        if (origin == null) return false;
        if (port.parent == origin.parent || port.isInput == origin.isInput) return false;
        if (port instanceof InputPort<?> input) return input.accepts(origin.valueType);
        return origin instanceof InputPort<?> input && input.accepts(port.valueType);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (!insideCanvas(event.x(), event.y())) return editing != null && !commit();
        float x = worldX(event.x());
        float y = worldY(event.y());
        if (popup != null) {
            float px = popupWorld ? x : (float) event.x();
            float py = popupWorld ? y : (float) event.y();
            if (popup.contains(px, py)) {
                if (popup.click(px, py)) popup = null;
                return true;
            }
            popup = null;
        }
        if (!commit()) return true;
        if (event.button() == InputConstants.MOUSE_BUTTON_MIDDLE) {
            panning = true;
            return true;
        }
        if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            palette((float) event.x(), (float) event.y());
            return true;
        }
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        for (int i = system.nodes.size() - 1; i >= 0; i--) {
            Node node = system.nodes.get(i);
            List<NodeFields.Field> controls = fields(node);
            for (int row = 0; row < controls.size(); row++) {
                float fy = node.posY() + row * 8 + 7;
                if (!NodeDraw.inside(x, y, node.posX() + 3, fy, node.posX() + 37, fy + 6)) continue;
                NodeFields.Field field = controls.get(row);
                switch (field.kind()) {
                    case BUTTON -> field.action().run();
                    case DROPDOWN -> open(field.options(), node.posX() + 4, fy + 7);
                    case TEXT -> startEdit(node, null, field, field.value());
                }
                return true;
            }
        }
        NodeConnection<?> port = portAt(x, y, null);
        if (port != null) {
            connection =
                    port.isInput && port.sourceNode() != null ? PortEdits.disconnect(port) : port;
            return true;
        }
        for (int i = system.nodes.size() - 1; i >= 0; i--) {
            Node node = system.nodes.get(i);
            for (NodeConnection<?> input : node.inputs) {
                float py = portY(input);
                if (input.sourceNode() == null
                        && input.type != DataValue.DataType.COMPOSITE
                        && NodeDraw.inside(
                                x, y, node.posX() + 3, py - 3, node.posX() + 37, py + 3)) {
                    if (input.type == DataValue.DataType.GENERIC && x >= node.posX() + 31) {
                        open(NodeFields.defaultTypeOptions(input), node.posX() + 4, py + 4);
                        return true;
                    }
                    if (input.defaultValue() instanceof DataValueEnum<?> value) {
                        List<NodePopup.Option> options = new ArrayList<>();
                        for (Enum<?> choice : value.enumClass().getEnumConstants())
                            options.add(
                                    new NodePopup.Option(
                                            Component.literal(choice.name()),
                                            () -> PortEdits.setDefault(input, enumValue(choice))));
                        open(options, node.posX() + 4, py + 4);
                    } else if (input.defaultValue() instanceof DataValueBoolean logical) {
                        PortEdits.setDefault(input, new DataValueBoolean(!logical.value()));
                    } else if (!(input.defaultValue() instanceof DataValueComposite))
                        startEdit(node, input, null, input.defaultValue().toString());
                    return true;
                }
            }
            float[] bounds = node.getBoundingBox();
            if (NodeDraw.inside(x, y, bounds[0], bounds[1], bounds[2], bounds[3])) {
                if (event.hasShiftDown()) {
                    if (!selected.remove(node)) selected.add(node);
                } else if (!selected.contains(node)) {
                    selected.clear();
                    selected.add(node);
                }
                active = selected.contains(node) ? node : null;
                dragging = !event.hasShiftDown();
                return true;
            }
        }
        selected.clear();
        active = null;
        return true;
    }

    private static DataValue enumValue(Enum<?> value) {
        return DataValueEnum.of(value);
    }

    private void open(List<NodePopup.Option> options, float x, float y) {
        popupWorld = true;
        popup =
                new NodePopup(
                        x,
                        y,
                        32,
                        worldX(screen.left() + 56),
                        worldY(screen.top() + 50),
                        worldX(screen.left() + 248),
                        worldY(screen.top() + 242),
                        options);
    }

    private void startEdit(
            Node node, NodeConnection<?> port, NodeFields.Field field, String value) {
        IC10TextBuffer text = new IC10TextBuffer(value);
        text.end(false, true);
        editing = new Editing(node, port, field, text);
        invalidNumber = false;
    }

    private boolean commit() {
        if (editing == null) return true;
        String value = editing.text.source();
        if (editing.port != null) {
            NodeConnection<?> port = editing.port;
            DataValue.DataType declared = port.type;
            DataValue.DataType literalType =
                    declared == DataValue.DataType.GENERIC
                            ? port.defaultValue().getType()
                            : declared;
            DataValue replacement = ValueLiterals.parse(literalType, value);
            if (replacement == null) {
                invalidNumber = true;
                return false;
            }
            PortEdits.setDefault(port, replacement);
        } else {
            NodeFields.Field field = editing.field;
            editing = null;
            field.changed().accept(value);
        }
        editing = null;
        invalidNumber = false;
        return true;
    }

    private void palette(float x, float y) {
        if (!commit()) return;
        float nx = worldX(x);
        float ny = worldY(y);
        List<NodePopup.Option> options = new ArrayList<>();
        if (NodeClipboard.available(context()))
            options.add(
                    new NodePopup.Option(
                            Component.translatable("gui.leafia.control.nodes.paste"),
                            () -> paste(nx, ny)));
        for (NodeCatalog.Category category : NodeCatalog.Category.values()) {
            List<NodePopup.Option> children = new ArrayList<>();
            for (NodeCatalog.Entry entry : NodeCatalog.available(context(), category))
                children.add(
                        new NodePopup.Option(
                                entry.title(),
                                () -> {
                                    Node node = entry.create(context(), nx, ny);
                                    system.addNode(node);
                                    selected.clear();
                                    selected.add(node);
                                    active = node;
                                }));
            if (!children.isEmpty()) options.add(new NodePopup.Option(category.title(), children));
        }
        popupWorld = false;
        popup =
                new NodePopup(
                        x,
                        y,
                        32,
                        screen.left() + 56,
                        screen.top() + 50,
                        screen.left() + 248,
                        screen.top() + 242,
                        options);
    }

    private void paste(float x, float y) {
        var result = NodeClipboard.pasteScoped(context(), graphPath, screen::ownsPendingMove, x, y);
        if (result.outcome() instanceof Failure failure) {
            screen.showEditFailure(failure);
            return;
        }
        List<Node> pasted = result.nodes();
        if (pasted.isEmpty()) {
            message = Component.translatable("gui.leafia.control.nodes.paste_incompatible");
            messageUntil = GameTime.millis() + 2000;
            return;
        }
        selected.clear();
        selected.addAll(pasted);
        active = pasted.getLast();
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (panning) {
            gridX -= dx * scale;
            gridY += dy * scale;
            return true;
        }
        if (dragging) {
            for (Node node : selected)
                node.setPosition(
                        (float) (node.posX() + dx * scale), (float) (node.posY() + dy * scale));
            return true;
        }
        return connection != null;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (connection != null && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            connection = PortEdits.currentPort(connection);
            if (connection == null) return true;
            NodeConnection<?> target = portAt(worldX(event.x()), worldY(event.y()), connection);
            if (target != null) {
                NodeConnection<?> input = connection.isInput ? connection : target;
                NodeConnection<?> output = connection.isInput ? target : connection;
                PortEdits.disconnect(input);
                PortEdits.connect(input, output.parent, output.index, true);
            }
            connection = null;
            return true;
        }
        boolean handled =
                event.button() == InputConstants.MOUSE_BUTTON_MIDDLE && panning
                        || event.button() == InputConstants.MOUSE_BUTTON_LEFT && dragging;
        if (event.button() == InputConstants.MOUSE_BUTTON_MIDDLE) panning = false;
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) dragging = false;
        return handled;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        if (popup != null
                && popup.scroll(
                        popupWorld ? worldX(x) : (float) x, popupWorld ? worldY(y) : (float) y, dy))
            return true;
        if (!insideCanvas(x, y)) return false;
        float previous = scale;
        scale = Math.clamp((float) (scale - dy * scale * .09), .25F, 2.5F);
        gridX += (x - screen.left()) * (previous - scale);
        gridY -= (y - screen.top()) * (previous - scale);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (editing != null) {
            if (event.isEscape()) {
                editing = null;
                invalidNumber = false;
                return true;
            }
            if (event.isConfirmation()) {
                commit();
                return true;
            }
            IC10TextBuffer text = editing.text;
            if (event.isSelectAll()) text.selectAll();
            else if (event.isCopy())
                Minecraft.getInstance().keyboardHandler.setClipboard(text.selection());
            else if (event.isCut()) {
                Minecraft.getInstance().keyboardHandler.setClipboard(text.selection());
                if (text.hasSelection()) text.insert("", false);
            } else if (event.isPaste())
                text.insert(
                        Minecraft.getInstance()
                                .keyboardHandler
                                .getClipboard()
                                .replace('\n', ' ')
                                .replace('\r', ' '),
                        false);
            else if (event.isLeft())
                text.horizontal(-1, event.hasShiftDown(), event.hasControlDownWithQuirk());
            else if (event.isRight())
                text.horizontal(1, event.hasShiftDown(), event.hasControlDownWithQuirk());
            else if (event.key() == InputConstants.KEY_HOME) text.home(event.hasShiftDown(), true);
            else if (event.key() == InputConstants.KEY_END) text.end(event.hasShiftDown(), true);
            else if (event.key() == InputConstants.KEY_BACKSPACE)
                text.backspace(event.hasControlDownWithQuirk());
            else if (event.key() == InputConstants.KEY_DELETE)
                text.delete(event.hasControlDownWithQuirk());
            else if (event.hasControlDownWithQuirk() && event.key() == InputConstants.KEY_Z)
                text.undo(event.hasShiftDown());
            else if (event.hasControlDownWithQuirk() && event.key() == InputConstants.KEY_Y)
                text.undo(true);
            invalidNumber = false;
            return true;
        }
        if (event.isEscape()) {
            if (popup != null) popup = null;
            else screen.pop();
            return true;
        }
        if (event.key() == InputConstants.KEY_A
                && event.hasShiftDown()
                && !event.hasControlDownWithQuirk()) {
            float x = insideCanvas(mouseX, mouseY) ? mouseX : screen.left() + 152;
            float y = insideCanvas(mouseX, mouseY) ? mouseY : screen.top() + 146;
            palette(x, y);
            return true;
        }
        if (event.isSelectAll()) {
            selected.clear();
            selected.addAll(system.nodes);
            active = system.nodes.isEmpty() ? null : system.nodes.getLast();
            return true;
        }
        if (event.isCopy() || event.isCut()) {
            var outcome =
                    event.isCut()
                            ? NodeClipboard.cut(
                                    context(), selected, screen.editorSession().id(), graphPath)
                            : NodeClipboard.copy(context(), selected);
            if (outcome instanceof Failure failure) {
                screen.showEditFailure(failure);
                return true;
            }
            if (event.isCut()) removeSelected();
            return true;
        }
        if (event.isPaste()) {
            paste(worldX(mouseX), worldY(mouseY));
            return true;
        }
        if (event.key() == InputConstants.KEY_DELETE || event.key() == InputConstants.KEY_X) {
            removeSelected();
            return true;
        }
        return false;
    }

    private void removeSelected() {
        for (Node node : List.copyOf(selected)) {
            system.removeNode(node);
            fields.remove(node);
            functionGraphPaths.remove(node);
        }
        selected.clear();
        active = null;
        connection = null;
        popup = null;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (editing == null || !event.isAllowedChatCharacter()) return false;
        editing.text.insert(event.codepointAsString(), true);
        invalidNumber = false;
        return true;
    }

    private boolean insideCanvas(double x, double y) {
        return NodeDraw.inside(
                x,
                y,
                screen.left() + 56,
                screen.top() + 50,
                screen.left() + 248,
                screen.top() + 242);
    }

    @Override
    public boolean canClose() {
        return commit();
    }

    @Override
    public void close() {
        if (!commit()) return;
        connection = null;
        popup = null;
        panning = dragging = false;
    }
}
