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
import com.leafia.control.ControlEvent;
import com.leafia.control.NodeSystem;
import com.leafia.control.PanelEndpoint;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

final class EventPage implements PanelPage {
    private final ControlPanelScreen screen;
    private final Control control;
    private final List<ControlEvent> receive = new ArrayList<>();
    private final List<ControlEvent> send = new ArrayList<>();
    private int receivePage;
    private int sendPage;
    private long endpointsRevision;

    EventPage(ControlPanelScreen screen, Control control) {
        this.screen = screen;
        this.control = control;
    }

    @Override
    public void init() {
        Set<String> receivable = new LinkedHashSet<>();
        Set<String> sendable = new LinkedHashSet<>();
        receivable.addAll(control.getOutEvents());
        receivable.addAll(control.getInEvents());
        for (PanelEndpoint endpoint : screen.endpoints(control)) {
            receivable.addAll(endpoint.outEvents());
            sendable.addAll(endpoint.inEvents());
        }
        receive.clear();
        send.clear();
        for (String name : receivable) receive.add(ControlEvent.getRegisteredEvent(name));
        for (String name : sendable) send.add(ControlEvent.getRegisteredEvent(name));
        receivePage = Math.clamp(receivePage, 0, pages(receive) - 1);
        sendPage = Math.clamp(sendPage, 0, pages(send) - 1);
        endpointsRevision = screen.endpointsRevision();
        screen.button("gui.leafia.control.nodes.back", 7, 13, 30, 20, screen::pop);
        screen.button("gui.leafia.control.nodes.done", 66, 220, 170, 20, screen::finishControlEdit);
        if (receivePage > 0)
            screen.button(
                    Component.literal("<"),
                    66,
                    99,
                    20,
                    20,
                    () -> {
                        receivePage--;
                        screen.rebuild();
                    });
        if (receivePage + 1 < pages(receive))
            screen.button(
                    Component.literal(">"),
                    216,
                    99,
                    20,
                    20,
                    () -> {
                        receivePage++;
                        screen.rebuild();
                    });
        if (sendPage > 0)
            screen.button(
                    Component.literal("<"),
                    66,
                    198,
                    20,
                    20,
                    () -> {
                        sendPage--;
                        screen.rebuild();
                    });
        if (sendPage + 1 < pages(send))
            screen.button(
                    Component.literal(">"),
                    216,
                    198,
                    20,
                    20,
                    () -> {
                        sendPage++;
                        screen.rebuild();
                    });
        buttons(receive, receivePage, 28, false);
        buttons(send, sendPage, 133, true);
    }

    private static int pages(List<?> values) {
        return Math.max(1, (values.size() + 2) / 3);
    }

    private void buttons(List<ControlEvent> events, int page, int top, boolean sending) {
        for (int i = page * 3; i < Math.min(events.size(), page * 3 + 3); i++) {
            ControlEvent event = events.get(i);
            screen.widget(
                    new EventButton(
                            screen.left() + 66,
                            screen.top() + top + (i % 3) * 25,
                            Component.literal(event.name),
                            () -> open(event, sending)));
        }
    }

    private void open(ControlEvent event, boolean sending) {
        var map = sending ? control.sendNodeMap : control.receiveNodeMap;
        NodeSystem graph = map.get(event.name);
        if (graph == null) {
            graph =
                    new NodeSystem(
                            control,
                            sending ? NodeSystem.GraphMode.SEND : NodeSystem.GraphMode.RECEIVE,
                            event.name);
            control.setGraph(
                    sending ? NodeSystem.GraphMode.SEND : NodeSystem.GraphMode.RECEIVE,
                    event.name,
                    graph);
        }
        screen.push(new NodePage(screen, control, event, sending, send, graph));
    }

    @Override
    public void tick() {
        if (endpointsRevision != screen.endpointsRevision()) screen.rebuild();
    }

    @Override
    public void background(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        screen.base(graphics, NodeDraw.BACKGROUND);
    }

    @Override
    public void foreground(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.centeredText(
                screen.fontRenderer(),
                Component.translatable("gui.leafia.control.nodes.receivable"),
                screen.left() + 150,
                screen.top() + 16,
                0xFF777777);
        graphics.centeredText(
                screen.fontRenderer(),
                Component.translatable("gui.leafia.control.nodes.sendable"),
                screen.left() + 150,
                screen.top() + 123,
                0xFF777777);
        graphics.text(
                screen.fontRenderer(),
                Component.literal((receivePage + 1) + "/" + pages(receive)),
                screen.left() + 140,
                screen.top() + 107,
                0xFF777777,
                false);
        graphics.text(
                screen.fontRenderer(),
                Component.literal((sendPage + 1) + "/" + pages(send)),
                screen.left() + 140,
                screen.top() + 204,
                0xFF777777,
                false);
    }

    private static final class EventButton extends Button.Plain {
        private final Component hover =
                Component.translatable("gui.leafia.control.nodes.edit_hint");

        EventButton(int x, int y, Component label, Runnable action) {
            super(x, y, 170, 20, label, button -> action.run(), DEFAULT_NARRATION);
        }

        @Override
        public Component getMessage() {
            return isHovered() ? hover : super.getMessage();
        }
    }
}
