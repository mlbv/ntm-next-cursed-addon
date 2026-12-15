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

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.joml.Vector2i;

final class NodeDraw {
    static final Identifier NODES = Identifier.parse("leafia:textures/gui/control_panel/node.png");
    static final Identifier GRID = Identifier.parse("leafia:textures/gui/control_panel/grid.png");
    static final Identifier FRAME =
            Identifier.parse("leafia:textures/gui/control_panel/gui_placement_front.png");
    static final Identifier BACKGROUND =
            Identifier.parse("leafia:textures/gui/control_panel/gui_placement_back.png");
    static final Identifier IC10 =
            Identifier.parse("leafia:textures/gui/control_panel/gui_ic10_editor.png");

    private NodeDraw() {}

    static void atlas(
            GuiGraphicsExtractor graphics,
            float x,
            float y,
            float width,
            float height,
            int u,
            int v,
            int sourceWidth,
            int sourceHeight,
            int tint) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y).scale(width, height);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                NODES,
                0,
                0,
                u,
                v,
                1,
                1,
                sourceWidth,
                sourceHeight,
                128,
                128,
                tint);
        graphics.pose().popMatrix();
    }

    static void text(
            GuiGraphicsExtractor graphics,
            Font font,
            Component text,
            float x,
            float y,
            float scale,
            int color) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y).scale(scale, scale);
        graphics.text(font, text, 0, 0, color, false);
        graphics.pose().popMatrix();
    }

    static void line(
            GuiGraphicsExtractor graphics, float x0, float y0, float x1, float y1, int color) {
        line(graphics, x0, y0, x1, y1, 3, color);
    }

    static void line(
            GuiGraphicsExtractor graphics,
            float x0,
            float y0,
            float x1,
            float y1,
            float width,
            int color) {
        float dx = x1 - x0;
        float dy = y1 - y0;
        float length = (float) Math.hypot(dx, dy);
        if (length == 0) return;
        graphics.pose().pushMatrix();
        graphics.pose()
                .translate(x0, y0)
                .rotate((float) Math.atan2(dy, dx))
                .translate(0, -width / 2)
                .scale(length, width);
        graphics.fill(0, 0, 1, 1, color);
        graphics.pose().popMatrix();
    }

    static void fill(
            GuiGraphicsExtractor graphics, float x, float y, float width, float height, int color) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y).scale(width, height);
        graphics.fill(0, 0, 1, 1, color);
        graphics.pose().popMatrix();
    }

    static void tooltip(
            GuiGraphicsExtractor graphics,
            Font font,
            List<Component> lines,
            float x,
            float y,
            float scale) {
        if (lines.isEmpty()) return;
        int width = 0;
        for (Component line : lines) width = Math.max(width, font.width(line));
        x = Math.max(4, Math.min(x, graphics.guiWidth() - width * scale - 8));
        y = Math.max(4, Math.min(y, graphics.guiHeight() - lines.size() * 12 * scale - 8));
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y).scale(scale, scale);
        graphics.tooltip(
                font,
                lines.stream()
                        .map(line -> ClientTooltipComponent.create(line.getVisualOrderText()))
                        .toList(),
                0,
                0,
                (sw, sh, mx, my, tw, th) -> new Vector2i(),
                null,
                true);
        graphics.pose().popMatrix();
    }

    static int color(float red, float green, float blue, float alpha) {
        return Math.round(alpha * 255) << 24
                | Math.round(red * 255) << 16
                | Math.round(green * 255) << 8
                | Math.round(blue * 255);
    }

    static boolean inside(double x, double y, float minX, float minY, float maxX, float maxY) {
        return x >= minX && x <= maxX && y >= minY && y <= maxY;
    }
}
