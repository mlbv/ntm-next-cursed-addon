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

import com.hbm.packet.PacketWire;
import com.hbm.util.GameTime;
import com.leafia.control.EditOutcome;
import com.leafia.control.EditorSession;
import com.leafia.control.NodeSystem;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelLimits;
import com.leafia.control.ic10.IC10.IC10Instruction;
import com.leafia.control.ic10.IC10.IC10Type;
import com.leafia.control.ic10.IC10;
import com.leafia.control.ic10.IC10DebugSnapshot;
import com.leafia.control.ic10.IC10Program;
import com.leafia.control.ic10.IC10Source;
import com.leafia.control.ic10.IC10State;
import com.leafia.control.ic10.IC10Token;
import com.leafia.control.ic10.ScriptValue;
import com.leafia.control.ic10.ScriptValueConversions;
import com.leafia.control.nodes.NodeIC10;
import com.leafia.control.types.DataValueFormatException;
import com.leafia.packet.PanelDebuggerRequest;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

final class IC10Page implements PanelPage {
    private record Span(int column, String text, int color) {}

    private record Word(int index, int start, String text, String prefix, String operation) {}

    private final ControlPanelScreen screen;
    private final NodeIC10 node;
    private final IC10TextBuffer code;
    private final Set<String> labels = new HashSet<>();
    private final Set<String> aliases = new HashSet<>();
    private final List<List<Span>> painted = new ArrayList<>();
    private int syntaxRevision = -1;
    private int validationRevision = -1;
    private boolean validSource = true;
    private double scrollX;
    private double scrollY;
    private int horizontalUnits;
    private int verticalUnits;
    private int thumbX = 178;
    private int thumbY = 188;
    private int mouseX;
    private int mouseY;
    private boolean focused;
    private boolean selecting;
    private boolean horizontalDrag;
    private boolean verticalDrag;
    private boolean suggestions;
    private long blinkStart;
    private final boolean connected;
    private boolean debugger;
    private int debuggerTop;
    private IC10DebugSnapshot paintedDebugger;
    private List<Component> debuggerRows = List.of();
    private Button debuggerRefresh;

    IC10Page(ControlPanelScreen screen, NodeSystem system, NodeIC10 node) {
        this.screen = screen;
        this.node = node;
        code = new IC10TextBuffer(node.program.source());
        connected =
                system.nodes.stream()
                        .flatMap(candidate -> candidate.inputs.stream())
                        .anyMatch(input -> input.sourceNode() == node);
    }

    @Override
    public void init() {
        screen.button("gui.leafia.control.nodes.back", 7, 13, 30, 20, screen::pop);
        screen.button("gui.leafia.control.ic10.functions", 54, 13, 58, 20, this::functions);
        screen.button(
                debugger ? "gui.leafia.control.ic10.source" : "gui.leafia.control.ic10.debugger",
                117,
                13,
                62,
                20,
                () -> {
                    debugger = !debugger;
                    focused = false;
                    if (debugger) requestDebugger();
                    screen.rebuild();
                });
        if (debugger)
            debuggerRefresh =
                    screen.button(
                            "gui.leafia.control.ic10.refresh",
                            184,
                            13,
                            59,
                            20,
                            this::requestDebugger);
    }

    private void requestDebugger() {
        var menu = screen.getMenu();
        if (menu.debuggerPending(node.id())) return;
        menu.beginDebugger(node.id());
        PacketWire.sendToServer(new PanelDebuggerRequest(EditorSession.of(menu), node.id()));
    }

    @Override
    public void tick() {
        if (!debugger) return;
        debuggerRefresh.active = !screen.getMenu().debuggerPending(node.id());
        var snapshot = screen.getMenu().debuggerSnapshot(node.id());
        if (snapshot == null || snapshot == paintedDebugger) return;
        paintedDebugger = snapshot;
        var rows = new ArrayList<Component>();
        rows.add(Component.translatable("gui.leafia.control.ic10.debug_saved_state"));
        var count =
                (snapshot.executionCountSaturated() ? ">=" : "") + snapshot.executedInstructions();
        rows.add(
                Component.translatable(
                        "gui.leafia.control.ic10.debug_state",
                        snapshot.line(),
                        snapshot.yieldTicks(),
                        count));
        rows.add(
                Component.translatable(
                        "gui.leafia.control.ic10.debug_compiled", snapshot.compiled()));
        rows.add(
                Component.translatable(
                        "gui.leafia.control.ic10.debug_error", snapshot.error().name()));
        rows.add(
                Component.translatable(
                        "gui.leafia.control.ic10.debug_limits",
                        snapshot.maxRegister(),
                        snapshot.stackSize()));
        rows.add(Component.translatable("gui.leafia.control.ic10.debug_registers"));
        snapshot.registers()
                .forEach(
                        (index, value) ->
                                rows.add(
                                        debugEntry(
                                                index == IC10State.register_sp
                                                        ? "sp"
                                                        : index == IC10State.register_ra
                                                                ? "ra"
                                                                : "r" + index,
                                                debugValue(value))));
        rows.add(Component.translatable("gui.leafia.control.ic10.debug_stack"));
        snapshot.stack()
                .forEach(
                        (index, value) ->
                                rows.add(debugEntry("[" + index + "]", debugValue(value))));
        rows.add(Component.translatable("gui.leafia.control.ic10.debug_labels"));
        snapshot.labels().forEach((name, value) -> rows.add(debugEntry(name, debugValue(value))));
        rows.add(Component.translatable("gui.leafia.control.ic10.debug_aliases"));
        snapshot.aliases()
                .forEach(
                        (name, index) ->
                                rows.add(
                                        debugEntry(
                                                name,
                                                Component.literal(
                                                        index == IC10State.register_sp
                                                                ? "sp"
                                                                : index == IC10State.register_ra
                                                                        ? "ra"
                                                                        : "r" + index))));
        debuggerRows = List.copyOf(rows);
        debuggerTop = Math.clamp(debuggerTop, 0, Math.max(0, debuggerRows.size() - 31));
    }

    private static Component debugEntry(String name, Component value) {
        return Component.translatable("gui.leafia.control.ic10.debug_entry", name, value);
    }

    private static Component debugValue(ScriptValue value) {
        return switch (value) {
            case ScriptValue.Integral integral ->
                    Component.translatable(
                            "gui.leafia.control.ic10.debug_integer",
                            Long.toString(integral.value()));
            case ScriptValue.Decimal decimal ->
                    Component.translatable(
                            "gui.leafia.control.ic10.debug_decimal",
                            Double.toString(decimal.value()));
            case ScriptValue.Text text ->
                    Component.translatable("gui.leafia.control.ic10.debug_text", text.value());
            case ScriptValue.Panel panel ->
                    Component.translatable(
                            "gui.leafia.control.ic10.debug_panel", panel.value().toString());
        };
    }

    private void drawDebugger(GuiGraphicsExtractor graphics) {
        var menu = screen.getMenu();
        if (menu.debuggerPending(node.id())) {
            NodeDraw.text(
                    graphics,
                    screen.fontRenderer(),
                    Component.translatable("gui.leafia.control.ic10.debug_waiting"),
                    screen.left() + 40,
                    screen.top() + 48,
                    .5F,
                    0xFFAAAAAA);
            return;
        }
        if (menu.debuggerResult(node.id()) instanceof EditOutcome.Failure failure) {
            NodeDraw.text(
                    graphics,
                    screen.fontRenderer(),
                    Component.translatable(
                            failure.error().translationKey(), failure.path().displayValue()),
                    screen.left() + 40,
                    screen.top() + 48,
                    .5F,
                    0xFFFF0000);
            return;
        }
        graphics.enableScissor(
                screen.left() + 40, screen.top() + 48, screen.left() + 243, screen.top() + 236);
        for (int row = debuggerTop; row < Math.min(debuggerRows.size(), debuggerTop + 31); row++) {
            var text =
                    screen.fontRenderer()
                            .plainSubstrByWidth(debuggerRows.get(row).getString(), 406);
            NodeDraw.text(
                    graphics,
                    screen.fontRenderer(),
                    Component.literal(text),
                    screen.left() + 40,
                    screen.top() + 48 + (row - debuggerTop) * 6,
                    .5F,
                    0xFFDDDDDD);
        }
        graphics.disableScissor();
    }

    private void functions() {
        List<String> names = new ArrayList<>(IC10.instructions.keySet());
        names.add("define");
        names.sort(String::compareTo);
        List<IC10FunctionsPage.Entry> entries = new ArrayList<>();
        for (String name : names)
            entries.add(
                    new IC10FunctionsPage.Entry(
                            name, help(name, instruction(name)), () -> insertInstruction(name)));
        screen.push(new IC10FunctionsPage(screen, entries));
    }

    private void insertInstruction(String name) {
        Word word = currentWord(code.row(), code.column());
        if (word != null && word.index == 0) {
            code.point(code.row(), word.start, false);
            code.point(code.row(), word.start + word.text.length(), true);
        }
        code.insert(name, false);
        focused = true;
        ensureCaretVisible();
    }

    @Override
    public void background(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        screen.base(graphics, NodeDraw.BACKGROUND);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                NodeDraw.IC10,
                screen.left(),
                screen.top(),
                0,
                0,
                251,
                251,
                256,
                256);
    }

    @Override
    public void foreground(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        if (debugger) {
            drawDebugger(graphics);
            return;
        }
        if (!connected) {
            Component hint = Component.translatable("gui.leafia.control.ic10.disconnected");
            NodeDraw.text(
                    graphics,
                    screen.fontRenderer(),
                    hint,
                    screen.left() + 154 - screen.fontRenderer().width(hint) / 4F,
                    screen.top() + 37,
                    .5F,
                    0xFFFF0000);
        }
        if (!canClose())
            NodeDraw.text(
                    graphics,
                    screen.fontRenderer(),
                    Component.translatable(
                            "gui.leafia.control.ic10.source_limit", PanelLimits.MAX_PROGRAM_LENGTH),
                    screen.left() + 40,
                    screen.top() + 42,
                    .5F,
                    0xFFFF0000);
        refreshSyntax();
        measureScroll();
        drawScrollbars(graphics);
        int left = screen.left() + 65;
        int top = screen.top() + 48;
        float dx = (float) (horizontalUnits * 6 * scrollX);
        float dy = (float) (verticalUnits * 6 * scrollY);
        graphics.enableScissor(screen.left() + 40, top, left + 178, top + 188);
        List<String> lines = code.lines();
        for (int row = 0; row < lines.size(); row++) {
            float y = top + row * 6 - dy;
            String line = lines.get(row);
            if (y + 6 >= top && y <= top + 188) {
                Component number = Component.literal(Integer.toString(row));
                NodeDraw.text(
                        graphics,
                        screen.fontRenderer(),
                        number,
                        left - 1 - screen.fontRenderer().width(number) * .5F,
                        y + 1.5F,
                        .5F,
                        0xFFAAAAAA);
            }
        }
        graphics.disableScissor();
        graphics.enableScissor(left, top, left + 178, top + 188);
        for (int row = 0; row < lines.size(); row++) {
            int offset = code.offset(row, 0);
            String line = lines.get(row);
            float y = top + row * 6 - dy;
            if (y + 6 >= top && y <= top + 188) {
                for (Span span : painted.get(row)) drawCharacters(graphics, span, left - dx, y);
                if (code.hasSelection()) {
                    int start = Math.max(0, code.selectionStart() - offset);
                    int end = Math.min(line.length(), code.selectionEnd() - offset);
                    if (end > start)
                        NodeDraw.fill(
                                graphics,
                                left + start * 3 - dx + (start == 0 ? 0 : 1),
                                y,
                                (end - start) * 3,
                                6,
                                0x40389EDE);
                }
            }
        }
        if (focused) {
            int factor = Math.floorMod(GameTime.now() - blinkStart, 750) >= 375 ? 2 : 1;
            NodeDraw.fill(
                    graphics,
                    left + code.column() * 3 + .75F - dx,
                    top + code.row() * 6 - dy,
                    .5F,
                    6,
                    0xFF000000 | 28 * factor << 16 | 79 * factor << 8 | 111 * factor);
        }
        graphics.disableScissor();
        if (focused && suggestions) drawSuggestions(graphics, left, top, dx, dy);
        else if (NodeDraw.inside(mouseX, mouseY, left, top, left + 178, top + 188)) {
            int row = mouseRow(mouseY);
            Word word = currentWord(row, mouseColumn(mouseX));
            if (word != null && word.index == 0) {
                IC10Instruction instruction = instruction(word.text);
                if (instruction != null)
                    NodeDraw.tooltip(
                            graphics,
                            screen.fontRenderer(),
                            help(word.text, instruction),
                            mouseX + 1,
                            mouseY + 6,
                            .5F);
            }
        }
    }

    private void drawCharacters(GuiGraphicsExtractor graphics, Span span, float left, float y) {
        for (int i = 0; i < span.text.length(); ) {
            int point = span.text.codePointAt(i);
            String character = Character.toString(point);
            float center = (float) Math.floor(3 - screen.fontRenderer().width(character) / 2F);
            NodeDraw.text(
                    graphics,
                    screen.fontRenderer(),
                    Component.literal(character),
                    left + (span.column + i) * 3 + (center + 2) * .5F,
                    y + 1.5F,
                    .5F,
                    span.color);
            i += Character.charCount(point);
        }
    }

    private void measureScroll() {
        int count = 1;
        for (String line : code.lines()) count = Math.max(count, line.length() / 2 + 1);
        horizontalUnits = Math.max(0, count - 30);
        verticalUnits = Math.max(0, code.lines().size() - 31);
        thumbX = (int) Math.clamp(178 / (count / 30D), 20, 178);
        thumbY = (int) Math.clamp(188 / (Math.max(1, code.lines().size()) / 31D), 20, 188);
        if (horizontalUnits == 0) scrollX = 0;
        if (verticalUnits == 0) scrollY = 0;
    }

    private void drawScrollbars(GuiGraphicsExtractor graphics) {
        int x = screen.left() + 65 + (int) (scrollX * (178 - thumbX));
        int y = screen.top() + 237;
        graphics.blit(RenderPipelines.GUI_TEXTURED, NodeDraw.IC10, x, y, 73, 251, 2, 5, 256, 256);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                NodeDraw.IC10,
                x + 2,
                y,
                75,
                251,
                thumbX - 4,
                5,
                256,
                256);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                NodeDraw.IC10,
                x + thumbX - 2,
                y,
                249,
                251,
                2,
                5,
                256,
                256);
        x = screen.left() + 244;
        y = screen.top() + 48 + (int) (scrollY * (188 - thumbY));
        graphics.blit(RenderPipelines.GUI_TEXTURED, NodeDraw.IC10, x, y, 251, 63, 5, 2, 256, 256);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                NodeDraw.IC10,
                x,
                y + 2,
                251,
                65,
                5,
                thumbY - 4,
                256,
                256);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                NodeDraw.IC10,
                x,
                y + thumbY - 2,
                251,
                249,
                5,
                2,
                256,
                256);
    }

    private void refreshSyntax() {
        if (syntaxRevision == code.revision()) return;
        syntaxRevision = code.revision();
        labels.clear();
        aliases.clear();
        List<List<IC10Token>> tokens = new ArrayList<>();
        for (String line : code.lines()) {
            List<IC10Token> parsed = IC10Program.parseLine(line);
            tokens.add(parsed);
            var words = new ArrayList<String>();
            for (var token : parsed) {
                if (!(token instanceof IC10Token.Word word)) continue;
                if (word.text().equals("#")) break;
                words.add(word.text());
            }
            if (words.isEmpty()) continue;
            if (words.getFirst().endsWith(":"))
                labels.add(words.getFirst().substring(0, words.getFirst().length() - 1));
            else if (words.size() >= 3 && words.getFirst().equals("define"))
                labels.add(words.get(1));
            else if (words.size() >= 3 && words.getFirst().equals("alias"))
                aliases.add(words.get(1));
        }
        painted.clear();
        for (List<IC10Token> line : tokens) {
            List<Span> spans = new ArrayList<>();
            int column = 0;
            int argument = -1;
            boolean comment = false;
            IC10Instruction type = null;
            for (IC10Token token : line) {
                if (token instanceof IC10Token.Whitespace spaces) {
                    column += spaces.count();
                    continue;
                }
                String word = token.source();
                int color = 0xFFFFFFFF;
                if (word.equals("#")) comment = true;
                if (comment) color = 0x7FAAAAAA;
                else if (argument < 0) {
                    type = instruction(word);
                    color =
                            word.endsWith(":") || word.equals("define")
                                    ? 0xFFFF88FF
                                    : type == null ? 0xFFFF0000 : 0xFFFFAA30;
                } else if (type != null)
                    color =
                            argument < type.args.size()
                                    ? argumentColor(word, type.args.get(argument).type())
                                    : 0xFFFF0000;
                else color = 0xFFFF0000;
                spans.add(new Span(column, word, color));
                column += word.length();
                argument++;
            }
            if (!comment && type != null && argument < type.args.size()) {
                column++;
                for (int i = Math.max(argument, 0); i < type.args.size(); i++) {
                    var arg = type.args.get(i);
                    String ghost =
                            arg.name() + "<" + arg.type().name().toLowerCase(Locale.ROOT) + ">";
                    spans.add(new Span(column, ghost, 0x7FFF8888));
                    column += ghost.length() + 1;
                }
            }
            painted.add(spans);
        }
    }

    private int argumentColor(String word, IC10Type expected) {
        if (expected == IC10Type.NAME) return 0xFFFFFFFF;
        if (aliases.contains(word)) return 0xFFFFFFFF;
        if (expected != IC10Type.REGISTER && labels.contains(word)) return 0xFFFF88FF;
        boolean register = word.equals("ra") || word.equals("sp");
        if (word.startsWith("r")) {
            try {
                int index = Integer.parseInt(word.substring(1));
                register = index >= 0 && index <= node.program.maxRegister;
            } catch (NumberFormatException ignored) {
            }
        }
        if (register) return 0xFF8888FF;
        if (expected == IC10Type.REGISTER) return 0xFFFF0000;
        ScriptValue constant = IC10State.parseConstant(word);
        if (constant instanceof ScriptValue.Integral integer) {
            if (expected == IC10Type.INTEGER
                    && (integer.value() < Integer.MIN_VALUE || integer.value() > Integer.MAX_VALUE))
                return 0xFFFF0000;
            return 0xFF00AAAA;
        }
        if (constant instanceof ScriptValue.Decimal decimal) {
            double number = decimal.value();
            if (expected == IC10Type.INTEGER && ((int) number != number)) return 0xFFFF0000;
            return 0xFF00AAAA;
        }
        if (constant instanceof ScriptValue.Text text) {
            if (expected == IC10Type.NUMBER || expected == IC10Type.INTEGER) {
                try {
                    double number = ScriptValueConversions.numberOperand(text);
                    if (expected == IC10Type.INTEGER && (int) number != number) return 0xFFFF0000;
                } catch (DataValueFormatException invalid) {
                    return 0xFFFF0000;
                }
            }
            return 0xFF6FC822;
        }
        return 0xFFFF0000;
    }

    private static IC10Instruction instruction(String name) {
        return name.equals("define") ? IC10.define : IC10.instructions.get(name);
    }

    private List<Component> help(String name, IC10Instruction instruction) {
        List<Component> lines = new ArrayList<>();
        lines.add(
                Component.literal(signature(name, instruction))
                        .withStyle(ChatFormatting.DARK_GRAY));
        for (int i = 0; i < instruction.desc.size(); i++)
            lines.add(
                    Component.translatable(
                            "gui.leafia.control.ic10.description." + name + "." + i));
        return lines;
    }

    private static String signature(String name, IC10Instruction instruction) {
        StringBuilder result = new StringBuilder(name);
        for (var argument : instruction.args)
            result.append(' ')
                    .append(argument.name())
                    .append('<')
                    .append(argument.type().name().toLowerCase(Locale.ROOT))
                    .append('>');
        return result.toString();
    }

    private void drawSuggestions(
            GuiGraphicsExtractor graphics, int left, int top, float dx, float dy) {
        Word word = currentWord(code.row(), code.column());
        if (word == null) return;
        List<Component> values = new ArrayList<>();
        if (word.index == 0 && !word.prefix.isEmpty()) {
            List<String> names = new ArrayList<>(IC10.instructions.keySet());
            names.add("define");
            names.stream()
                    .filter(name -> name.startsWith(word.prefix))
                    .sorted()
                    .forEach(
                            name ->
                                    values.add(
                                            Component.literal(signature(name, instruction(name)))));
        } else if (word.index > 0) {
            IC10Instruction type = instruction(word.operation);
            int argument = word.index - 1;
            if (type != null
                    && argument < type.args.size()
                    && type.args.get(argument).type() != IC10Type.NAME) {
                Set<String> symbols = new TreeSet<>(aliases);
                if (type.args.get(argument).type() != IC10Type.REGISTER) symbols.addAll(labels);
                symbols.stream()
                        .filter(name -> name.startsWith(word.prefix))
                        .forEach(name -> values.add(Component.literal(name)));
            }
        }
        NodeDraw.tooltip(
                graphics,
                screen.fontRenderer(),
                values,
                left + code.column() * 3 - dx + 1,
                top + (code.row() + 1) * 6 - dy,
                .5F);
    }

    private Word currentWord(int row, int column) {
        if (row < 0 || row >= code.lines().size()) return null;
        int offset = 0;
        int index = 0;
        String operation = "";
        for (IC10Token token : IC10Program.parseLine(code.lines().get(row))) {
            if (token instanceof IC10Token.Whitespace spaces) {
                offset += spaces.count();
                continue;
            }
            String word = token.source();
            if (word.equals("#")) return null;
            if (index == 0) operation = word;
            if (column >= offset && column <= offset + word.length()) {
                return new Word(
                        index,
                        offset,
                        word,
                        word.substring(0, Math.clamp(column - offset, 0, word.length())),
                        operation);
            }
            offset += word.length();
            index++;
        }
        return new Word(index, column, "", "", operation);
    }

    private int mouseRow(double y) {
        return Math.clamp(
                (int) ((y - screen.top() - 48 + verticalUnits * 6 * scrollY) / 6),
                0,
                code.lines().size() - 1);
    }

    private int mouseColumn(double x) {
        return Math.max(
                0,
                (int)
                        Math.floor(
                                (x - screen.left() - 65 + horizontalUnits * 6 * scrollX) / 3
                                        + .25));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (debugger) return false;
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        horizontalDrag =
                NodeDraw.inside(
                        event.x(),
                        event.y(),
                        screen.left() + 65,
                        screen.top() + 237,
                        screen.left() + 243,
                        screen.top() + 242);
        verticalDrag =
                NodeDraw.inside(
                        event.x(),
                        event.y(),
                        screen.left() + 244,
                        screen.top() + 48,
                        screen.left() + 249,
                        screen.top() + 236);
        if (horizontalDrag || verticalDrag) {
            dragScroll(event.x(), event.y());
            return true;
        }
        focused =
                NodeDraw.inside(
                        event.x(),
                        event.y(),
                        screen.left() + 65,
                        screen.top() + 48,
                        screen.left() + 243,
                        screen.top() + 236);
        if (!focused) return false;
        code.point(mouseRow(event.y()), mouseColumn(event.x()), event.hasShiftDown());
        selecting = true;
        suggestions = false;
        blinkStart = GameTime.millis();
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (debugger) return false;
        if (horizontalDrag || verticalDrag) {
            dragScroll(event.x(), event.y());
            return true;
        }
        if (!selecting) return false;
        code.point(mouseRow(event.y()), mouseColumn(event.x()), true);
        ensureCaretVisible();
        return true;
    }

    private void dragScroll(double x, double y) {
        if (horizontalDrag && thumbX < 178)
            scrollX = Math.clamp((x - screen.left() - 65 - thumbX / 2D) / (178 - thumbX), 0, 1);
        if (verticalDrag && thumbY < 188)
            scrollY = Math.clamp((y - screen.top() - 48 - thumbY / 2D) / (188 - thumbY), 0, 1);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        boolean handled = selecting || horizontalDrag || verticalDrag;
        selecting = horizontalDrag = verticalDrag = false;
        return handled;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        if (debugger) {
            if (!NodeDraw.inside(
                    x,
                    y,
                    screen.left() + 40,
                    screen.top() + 48,
                    screen.left() + 243,
                    screen.top() + 236)) return false;
            debuggerTop =
                    Math.clamp(
                            debuggerTop - (int) Math.signum(dy) * 3,
                            0,
                            Math.max(0, debuggerRows.size() - 31));
            return true;
        }
        if (!NodeDraw.inside(
                x,
                y,
                screen.left() + 40,
                screen.top() + 48,
                screen.left() + 249,
                screen.top() + 242)) return false;
        if (Minecraft.getInstance().hasShiftDown())
            scrollX = Math.clamp(scrollX - dy / Math.max(horizontalUnits, 1), 0, 1);
        else scrollY = Math.clamp(scrollY - dy / Math.max(verticalUnits, 1), 0, 1);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isEscape()) {
            screen.pop();
            return true;
        }
        if (debugger) {
            if (event.isUp()) debuggerTop--;
            else if (event.isDown()) debuggerTop++;
            else if (event.key() == InputConstants.KEY_PAGEUP) debuggerTop -= 31;
            else if (event.key() == InputConstants.KEY_PAGEDOWN) debuggerTop += 31;
            else return false;
            debuggerTop = Math.clamp(debuggerTop, 0, Math.max(0, debuggerRows.size() - 31));
            return true;
        }
        if (!focused) return false;
        suggestions = false;
        if (event.isCopy()) Minecraft.getInstance().keyboardHandler.setClipboard(code.selection());
        else if (event.isCut()) {
            if (code.hasSelection()) {
                Minecraft.getInstance().keyboardHandler.setClipboard(code.selection());
                code.insert("", false);
            }
        } else if (event.isPaste())
            code.insert(Minecraft.getInstance().keyboardHandler.getClipboard(), false);
        else if (event.isSelectAll()) code.selectAll();
        else if (event.hasControlDownWithQuirk() && event.key() == InputConstants.KEY_Z)
            code.undo(event.hasShiftDown());
        else if (event.hasControlDownWithQuirk() && event.key() == InputConstants.KEY_Y)
            code.undo(true);
        else if (event.isLeft())
            code.horizontal(-1, event.hasShiftDown(), event.hasControlDownWithQuirk());
        else if (event.isRight())
            code.horizontal(1, event.hasShiftDown(), event.hasControlDownWithQuirk());
        else if (event.isUp()) code.vertical(-1, event.hasShiftDown());
        else if (event.isDown()) code.vertical(1, event.hasShiftDown());
        else if (event.key() == InputConstants.KEY_HOME)
            code.home(event.hasShiftDown(), event.hasControlDownWithQuirk());
        else if (event.key() == InputConstants.KEY_END)
            code.end(event.hasShiftDown(), event.hasControlDownWithQuirk());
        else if (event.key() == InputConstants.KEY_PAGEUP) code.vertical(-31, event.hasShiftDown());
        else if (event.key() == InputConstants.KEY_PAGEDOWN)
            code.vertical(31, event.hasShiftDown());
        else if (event.key() == InputConstants.KEY_BACKSPACE)
            code.backspace(event.hasControlDownWithQuirk());
        else if (event.key() == InputConstants.KEY_DELETE)
            code.delete(event.hasControlDownWithQuirk());
        else if (event.isConfirmation()) code.newline();
        else if (event.key() == InputConstants.KEY_TAB) code.tab(event.hasShiftDown());
        blinkStart = GameTime.millis();
        ensureCaretVisible();
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (debugger) return false;
        if (!focused || !event.isAllowedChatCharacter()) return false;
        code.insert(event.codepointAsString(), true);
        suggestions = true;
        blinkStart = GameTime.millis();
        ensureCaretVisible();
        return true;
    }

    private void ensureCaretVisible() {
        measureScroll();
        double firstRow = verticalUnits * scrollY;
        if (code.row() < firstRow)
            scrollY = verticalUnits == 0 ? 0 : code.row() / (double) verticalUnits;
        else if (code.row() >= firstRow + 31)
            scrollY = verticalUnits == 0 ? 0 : (code.row() - 30D) / verticalUnits;
        double firstColumn = horizontalUnits * 2 * scrollX;
        if (code.column() < firstColumn)
            scrollX = horizontalUnits == 0 ? 0 : code.column() / (2D * horizontalUnits);
        else if (code.column() >= firstColumn + 58)
            scrollX = horizontalUnits == 0 ? 0 : (code.column() - 57D) / (2D * horizontalUnits);
        scrollX = Math.clamp(scrollX, 0, 1);
        scrollY = Math.clamp(scrollY, 0, 1);
    }

    @Override
    public boolean canClose() {
        if (validationRevision != code.revision()) {
            validationRevision = code.revision();
            try {
                IC10Source.byteLength(code.source());
                validSource = true;
            } catch (PanelFormatException exception) {
                validSource = false;
            }
        }
        return validSource;
    }

    @Override
    public void close() {
        if (!canClose()) return;
        String source = code.source();
        if (!source.equals(node.program.source())) {
            node.program.setSource(source);
            node.resetEvaluation();
        }
        selecting = horizontalDrag = verticalDrag = false;
    }
}
