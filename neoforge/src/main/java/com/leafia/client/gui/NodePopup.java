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
import net.minecraft.network.chat.Component;

final class NodePopup {
    record Option(Component text, Runnable action, List<Option> children) {
        Option(Component text, Runnable action) {
            this(text, action, List.of());
        }

        Option(Component text, List<Option> children) {
            this(text, null, children);
        }
    }

    private final List<Option> options;
    private final float x;
    private final float y;
    private final float width;
    private final float maxX;
    private final float maxY;
    private final float minX;
    private final float minY;
    private final int rows;
    private int offset;
    private NodePopup child;

    NodePopup(float x, float y, float width, float maxX, float maxY, List<Option> options) {
        this(x, y, width, 0, 0, maxX, maxY, options);
    }

    NodePopup(
            float x,
            float y,
            float width,
            float minX,
            float minY,
            float maxX,
            float maxY,
            List<Option> options) {
        this.options = List.copyOf(options);
        this.width = Math.min(width, maxX - minX);
        this.maxX = maxX;
        this.maxY = maxY;
        this.minX = minX;
        this.minY = minY;
        rows = Math.min(options.size(), Math.max(1, (int) ((maxY - minY - 4) / 6)));
        this.x = Math.max(minX, Math.min(x, maxX - this.width));
        this.y = Math.max(minY, Math.min(y, maxY - rows * 6 - 4));
    }

    void render(GuiGraphicsExtractor graphics, Font font, float mouseX, float mouseY) {
        graphics.fill((int) x, (int) y, (int) (x + width), (int) (y + rows * 6 + 4), 0xF24C4C4C);
        int hovered = row(mouseX, mouseY);
        for (int i = 0; i < rows; i++) {
            int index = i + offset;
            if (index >= options.size()) break;
            if (hovered == i)
                graphics.fill(
                        (int) x,
                        (int) (y + i * 6 + 2),
                        (int) (x + width),
                        (int) (y + i * 6 + 7),
                        0xF2666666);
            Option option = options.get(index);
            NodeDraw.text(graphics, font, option.text, x + .8F, y + 2.8F + i * 6, .4F, 0xFFDFDFDF);
            if (!option.children.isEmpty())
                NodeDraw.text(
                        graphics,
                        font,
                        Component.literal(">"),
                        x + width - 3,
                        y + 2.8F + i * 6,
                        .4F,
                        0xFFDFDFDF);
        }
        if (child != null) child.render(graphics, font, mouseX, mouseY);
    }

    boolean contains(float mouseX, float mouseY) {
        return NodeDraw.inside(mouseX, mouseY, x, y, x + width, y + rows * 6 + 4)
                || child != null && child.contains(mouseX, mouseY);
    }

    boolean click(float mouseX, float mouseY) {
        if (child != null && child.contains(mouseX, mouseY)) return child.click(mouseX, mouseY);
        int row = row(mouseX, mouseY);
        if (row < 0 || row + offset >= options.size()) return false;
        Option option = options.get(row + offset);
        if (!option.children.isEmpty()) {
            float childX = x + width * 2 > maxX ? x - width : x + width;
            child =
                    new NodePopup(
                            childX,
                            y + row * 6 + 2,
                            width,
                            minX,
                            minY,
                            maxX,
                            maxY,
                            option.children);
            return false;
        }
        option.action.run();
        return true;
    }

    boolean scroll(float mouseX, float mouseY, double dy) {
        if (child != null && child.contains(mouseX, mouseY))
            return child.scroll(mouseX, mouseY, dy);
        if (!contains(mouseX, mouseY)) return false;
        offset = Math.clamp(offset - (int) Math.signum(dy), 0, Math.max(0, options.size() - rows));
        return true;
    }

    private int row(float mouseX, float mouseY) {
        if (!NodeDraw.inside(mouseX, mouseY, x, y + 2, x + width, y + rows * 6 + 2)) return -1;
        return (int) ((mouseY - y - 2) / 6);
    }
}
