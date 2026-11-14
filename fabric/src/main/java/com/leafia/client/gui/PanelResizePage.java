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

import com.leafia.control.ControlPanel;
import com.leafia.control.EditOutcome;
import com.leafia.control.PanelFormatException;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

final class PanelResizePage implements PanelPage {
    private final ControlPanelScreen screen;
    private final float[] pending;
    private boolean valid = true;
    private EditOutcome.@Nullable Failure problem;

    PanelResizePage(ControlPanelScreen screen) {
        this.screen = screen;
        var panel = screen.panel();
        pending =
                new float[] {
                    panel.aOffset(),
                    panel.bOffset(),
                    panel.cOffset(),
                    panel.dOffset(),
                    panel.height(),
                    panel.angle()
                };
    }

    @Override
    public void init() {
        screen.button("gui.leafia.control.nodes.back", 7, 13, 30, 20, screen::pop);
        String[] keys = {"a", "b", "c", "d", "height", "angle"};
        for (int index = 0; index < 6; index++) {
            int field = index;
            double initial = index == 5 ? Math.toDegrees(pending[index]) : pending[index] * 100;
            screen.widget(
                    new PanelSlider(
                            screen,
                            "gui.leafia.panel.resize." + keys[index],
                            146,
                            index < 4 ? 47 + index * 20 : 194 + (index - 4) * 20,
                            80,
                            index == 5 ? -45 : 0,
                            index == 5 ? 45 : 100,
                            initial,
                            true,
                            number -> {
                                pending[field] =
                                        field == 5
                                                ? (float) Math.toRadians(number)
                                                : (float) (number / 100);
                                apply();
                            }));
        }
    }

    private void apply() {
        try {
            screen.panel()
                    .validateGeometry(
                            pending[4], pending[5], pending[0], pending[1], pending[2], pending[3]);
            valid = true;
        } catch (PanelFormatException invalid) {
            valid = false;
            problem = invalid.outcome();
            return;
        }
        problem = null;
        var panel = screen.panel();
        panel.setGeometry(pending[4], pending[5], pending[0], pending[1], pending[2], pending[3]);
    }

    @Override
    public boolean canClose() {
        return valid;
    }

    @Override
    public void background(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        screen.base(graphics, ControlPanelScreen.BASE);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                Identifier.parse("leafia:textures/gui/control_panel/gui_resize_grid.png"),
                screen.left(),
                screen.top(),
                0,
                0,
                120,
                256,
                256,
                256);
        screen.base(
                graphics, Identifier.parse("leafia:textures/gui/control_panel/resize_grids.png"));
    }

    @Override
    public void foreground(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (problem != null)
            graphics.text(
                    screen.fontRenderer(),
                    Component.translatable(
                            problem.error().translationKey(), problem.path().displayValue()),
                    screen.left() + 7,
                    screen.top() + 237,
                    0xFFAA0000,
                    false);
        var panel = screen.panel();
        float minX = 38, maxX = 111, minY = 56, maxY = 129, sideY = 145;
        float size = maxX - minX;
        float h0 =
                (int)
                        (size
                                        * ControlPanel.getSlopeHeightFromZ(
                                                panel.aOffset(), panel.height(), -panel.angle())
                                - 1);
        float h1 =
                (int)
                        (size
                                        * ControlPanel.getSlopeHeightFromZ(
                                                1 - panel.cOffset(), panel.height(), -panel.angle())
                                - 1);
        float left = minX + panel.dOffset() * size, right = maxX - panel.bOffset() * size;
        float top = minY + panel.aOffset() * size, bottom = maxY - panel.cOffset() * size;
        graphics.pose().pushMatrix();
        graphics.pose().translate(screen.left(), screen.top());
        rectangle(graphics, left, top, right - left, 1, 0xFFFF3333);
        rectangle(graphics, right - 1, top, 1, bottom - top, 0xFFFFFFFF);
        rectangle(graphics, left, bottom - 1, right - left, 1, 0xFF33FF33);
        rectangle(graphics, left, top, 1, bottom - top, 0xFFFFFFFF);
        left = minX + panel.aOffset() * size;
        right = maxX - panel.cOffset() * size;
        rectangle(graphics, right - 1, sideY + size - h1, 1, h1, 0xFF33FF33);
        rectangle(graphics, left, 218, right - left, 1, 0xFFFFFFFF);
        rectangle(graphics, left, sideY + size - h0, 1, h0, 0xFFFF3333);
        float dx = right - left, dy = h0 - h1;
        graphics.pose().pushMatrix();
        graphics.pose()
                .translate(left, sideY + size - h0)
                .rotate((float) Math.atan2(dy, dx))
                .scale((float) Math.hypot(dx, dy), 1);
        graphics.fill(0, -1, 1, 2, 0xFFFFFFFF);
        graphics.pose().popMatrix();
        graphics.pose().popMatrix();
        if (!valid)
            graphics.text(
                    screen.fontRenderer(),
                    Component.translatable("gui.leafia.panel.invalid_geometry"),
                    screen.left() + 8,
                    screen.top() + 240,
                    0xFFAA0000,
                    false);
    }

    private static void rectangle(
            GuiGraphicsExtractor graphics, float x, float y, float width, float height, int color) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y).scale(width, height);
        graphics.fill(0, 0, 1, 1, color);
        graphics.pose().popMatrix();
    }
}
