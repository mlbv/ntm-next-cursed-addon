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

import com.hbm.items.tool.MultiDetonatorItem;
import com.hbm.packet.PacketWire;
import com.leafia.control.*;
import com.leafia.control.Control;
import com.leafia.control.ControlEvent;
import com.leafia.control.EditError;
import com.leafia.control.EditOutcome;
import com.leafia.control.EditPath;
import com.leafia.control.EditorSession;
import com.leafia.control.PanelLimits;
import com.leafia.packet.PanelEndpointRequest;
import java.util.*;
import java.util.LinkedHashMap;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

final class PanelLinkerPage implements PanelPage {
    private static final Identifier BACKGROUND =
            Identifier.parse("leafia:textures/gui/control_panel/gui_linker_add_element.png");
    private final ControlPanelScreen screen;
    private final Control control;
    private final Map<BlockPos, String> tags = new LinkedHashMap<>();
    private final Map<BlockPos, EditBox> fields = new LinkedHashMap<>();
    private boolean seed;
    private boolean importing;
    private int page;
    private Button accept, cont;

    PanelLinkerPage(ControlPanelScreen screen, Control control, boolean newControl) {
        this.screen = screen;
        this.control = control;
        seed = newControl;
        control.taggedLinks.forEach((tag, position) -> tags.put(position, tag));
        screen.getMenu().clearEndpointResult();
        screen.requestEndpoints(tags.keySet());
    }

    @Override
    public void init() {
        screen.getMenu().linkerOpen = true;
        fields.clear();
        screen.button("gui.leafia.control.nodes.back", 219, 13, 30, 20, screen::pop);
        screen.button(
                "gui.leafia.panel.clear",
                7,
                35,
                40,
                20,
                () -> {
                    tags.clear();
                    screen.rebuild();
                });
        accept =
                screen.button(
                        Component.literal(">"),
                        27,
                        12,
                        20,
                        20,
                        () -> {
                            if (importing) return;
                            screen.getMenu().clearEndpointResult();
                            importing = true;
                            accept.active = false;
                            validate();
                            PacketWire.sendToServer(
                                    new PanelEndpointRequest(
                                            EditorSession.of(screen.getMenu()),
                                            PanelEndpointRequest.Mode.IMPORT));
                        });
        var pages = Math.max(1, (tags.size() + 2) / 3);
        page = Math.min(page, pages - 1);
        var previous =
                screen.button(
                        Component.literal("<"),
                        68,
                        112,
                        20,
                        20,
                        () -> {
                            page--;
                            screen.rebuild();
                        });
        var next =
                screen.button(
                        Component.literal(">"),
                        218,
                        112,
                        20,
                        20,
                        () -> {
                            page++;
                            screen.rebuild();
                        });
        previous.active = page > 0;
        next.active = page + 1 < pages;
        cont =
                screen.button(
                        "gui.leafia.panel.continue",
                        68,
                        134,
                        170,
                        20,
                        () -> {
                            if (!canClose()) return;
                            commit();
                            if (seed) {
                                var events = new LinkedHashMap<String, ControlEvent>();
                                control.getOutEvents()
                                        .forEach(
                                                name ->
                                                        events.putIfAbsent(
                                                                name, ControlEvent.newEvent(name)));
                                control.getInEvents()
                                        .forEach(
                                                name ->
                                                        events.putIfAbsent(
                                                                name, ControlEvent.newEvent(name)));
                                for (var endpoint : screen.endpoints(control))
                                    endpoint.outEvents()
                                            .forEach(
                                                    name ->
                                                            events.putIfAbsent(
                                                                    name,
                                                                    ControlEvent.newEvent(name)));
                                control.populateDefaultNodes(List.copyOf(events.values()));
                                seed = false;
                            }
                            screen.push(PanelNodeEditors.events(screen, control));
                        });
        var index = 0;
        for (var entry : tags.entrySet().stream().skip(page * 3L).limit(3).toList()) {
            var position = entry.getKey();
            var y = 38 + index++ * 22;
            var field =
                    screen.textBox("gui.leafia.panel.link_tag", 55, y, 150, 20, entry.getValue());
            fields.put(position, field);
            field.setResponder(
                    value -> {
                        tags.put(position, value);
                        validate();
                    });
            screen.button(
                    Component.literal("X"),
                    207,
                    y,
                    18,
                    20,
                    () -> {
                        tags.remove(position);
                        screen.rebuild();
                    });
        }
        validate();
    }

    private void validate() {
        var counts = new HashMap<String, Integer>();
        tags.values().forEach(tag -> counts.merge(tag, 1, Integer::sum));
        fields.forEach(
                (position, field) ->
                        field.setTextColor(
                                counts.get(tags.get(position)) > 1 ? 0xFF0000 : 0xFFFFFF));
        cont.active = !importing && counts.values().stream().noneMatch(count -> count > 1);
    }

    private void commit() {
        var links = new LinkedHashMap<String, BlockPos>();
        tags.forEach((position, tag) -> links.put(tag, position));
        control.replaceLinks(links);
    }

    @Override
    public boolean canClose() {
        return !importing && new HashSet<>(tags.values()).size() == tags.size();
    }

    @Override
    public void close() {
        if (canClose()) commit();
        PacketWire.sendToServer(
                new PanelEndpointRequest(
                        EditorSession.of(screen.getMenu()),
                        PanelEndpointRequest.Mode.RETURN_SCRATCH));
    }

    @Override
    public void tick() {
        var menu = screen.getMenu();
        if (importing && menu.endpointResult() != null) importing = false;
        accept.active =
                !importing && menu.scratch.getItem(0).getItem() instanceof MultiDetonatorItem;
        var imported = menu.takeImportedLinks();
        if (!imported.isEmpty()) {
            var merged = new LinkedHashMap<>(tags);
            for (var position : imported)
                merged.putIfAbsent(
                        position,
                        position.getX() + ", " + position.getY() + ", " + position.getZ());
            if (merged.size() > PanelLimits.MAX_LINKS) {
                menu.endpointResult(
                        new EditOutcome.Failure(
                                EditError.LIMIT_EXCEEDED, EditPath.of(EditPath.Field.LINKS)));
            } else {
                tags.clear();
                tags.putAll(merged);
                screen.rebuild();
            }
        }
        validate();
    }

    @Override
    public void background(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        screen.base(graphics, BACKGROUND);
    }

    @Override
    public void foreground(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        var title = Component.translatable("gui.leafia.panel.create_links");
        graphics.text(
                screen.fontRenderer(),
                title,
                screen.left() + 138 - screen.fontRenderer().width(title) / 2,
                screen.top() + 18,
                0xFF777777,
                false);
        graphics.text(
                screen.fontRenderer(),
                (page + 1) + "/" + Math.max(1, (tags.size() + 2) / 3),
                screen.left() + 144,
                screen.top() + 118,
                0xFF777777,
                false);
        if (screen.getMenu().endpointResult() instanceof EditOutcome.Failure failure) {
            graphics.text(
                    screen.fontRenderer(),
                    Component.translatable(
                            failure.error().translationKey(), failure.path().displayValue()),
                    screen.left() + 8,
                    screen.top() + 164,
                    0xFFAA0000,
                    false);
        }
    }
}
