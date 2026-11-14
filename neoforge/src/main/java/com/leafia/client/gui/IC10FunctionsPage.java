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

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

final class IC10FunctionsPage implements PanelPage {
    record Entry(String name, List<Component> help, Runnable select) {}

    private static final Identifier BACKGROUND =
            Identifier.parse("leafia:textures/gui/control_panel/gui_ic10_funcs.png");
    private static final Identifier EXTRA =
            Identifier.parse("leafia:textures/gui/control_panel/gui_ic10_funcs_extra.png");
    private final ControlPanelScreen screen;
    private final List<Entry> entries;
    private int scroll;
    private boolean dragging;

    IC10FunctionsPage(ControlPanelScreen screen, List<Entry> entries) {
        this.screen = screen;
        this.entries = List.copyOf(entries);
    }

    @Override
    public void init() {
        screen.button("gui.leafia.control.nodes.back", 7, 13, 30, 20, screen::pop);
    }

    @Override
    public void background(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        screen.base(graphics, NodeDraw.BACKGROUND);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                BACKGROUND,
                screen.left(),
                screen.top(),
                0,
                0,
                251,
                251,
                256,
                256);
    }

    private int maxScroll() {
        return Math.max(0, entries.size() * 11 - 229);
    }

    @Override
    public void foreground(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int max = maxScroll();
        scroll = Math.clamp(scroll, 0, max);
        int position = max == 0 ? 0 : (int) (scroll / (double) max * 214);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                EXTRA,
                screen.left() + 236,
                screen.top() + 13 + position,
                max > 0 ? 0 : 12,
                0,
                12,
                15,
                256,
                256);
        int left = screen.left() + 55;
        int top = screen.top() + 13;
        graphics.enableScissor(left, top, left + 175, top + 229);
        for (int i = Math.max(0, scroll / 11); i < entries.size(); i++) {
            int y = top + i * 11 - scroll;
            if (y >= top + 229) break;
            panel(graphics, left, y);
            graphics.text(
                    screen.fontRenderer(),
                    Component.literal(entries.get(i).name()),
                    left + 2,
                    y + 2,
                    0xFFFFFFFF,
                    false);
        }
        graphics.disableScissor();
        if (NodeDraw.inside(mouseX, mouseY, left, top, left + 175, top + 229)) {
            int row = (mouseY - top + scroll) / 11;
            if (row < entries.size())
                NodeDraw.tooltip(
                        graphics,
                        screen.fontRenderer(),
                        entries.get(row).help(),
                        mouseX + 1,
                        mouseY + 6,
                        .5F);
        }
    }

    private void panel(GuiGraphicsExtractor graphics, int x, int y) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                int width = column == 1 ? 173 : 1;
                int height = row == 1 ? 9 : 1;
                int dx = column == 0 ? 0 : column == 1 ? 1 : 174;
                int dy = row == 0 ? 0 : row == 1 ? 1 : 10;
                graphics.blit(
                        RenderPipelines.GUI_TEXTURED,
                        EXTRA,
                        x + dx,
                        y + dy,
                        24 + column,
                        row,
                        width,
                        height,
                        1,
                        1,
                        256,
                        256);
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        if (NodeDraw.inside(
                event.x(),
                event.y(),
                screen.left() + 236,
                screen.top() + 13,
                screen.left() + 248,
                screen.top() + 242)) {
            dragging = true;
            drag(event.y());
            return true;
        }
        if (!NodeDraw.inside(
                event.x(),
                event.y(),
                screen.left() + 55,
                screen.top() + 13,
                screen.left() + 230,
                screen.top() + 242)) return false;
        int row = (int) (event.y() - screen.top() - 13 + scroll) / 11;
        if (row < entries.size()) {
            screen.pop();
            entries.get(row).select().run();
        }
        return true;
    }

    private void drag(double y) {
        scroll = (int) (Math.clamp((y - screen.top() - 13 - 7.5) / 214, 0, 1) * maxScroll() + .5);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (!dragging) return false;
        drag(event.y());
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        boolean handled = dragging;
        dragging = false;
        return handled;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        if (!NodeDraw.inside(
                x,
                y,
                screen.left() + 55,
                screen.top() + 13,
                screen.left() + 248,
                screen.top() + 242)) return false;
        scroll = Math.clamp(scroll - (int) Math.signum(dy) * 10, 0, maxScroll());
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!event.isEscape()) return false;
        screen.pop();
        return true;
    }
}
