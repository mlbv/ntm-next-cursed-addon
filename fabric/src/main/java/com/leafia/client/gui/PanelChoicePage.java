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

import com.leafia.control.controls.ControlInstruments;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

final class PanelChoicePage implements PanelPage {
    private final ControlPanelScreen screen;
    private final PanelPlacementPage placement;
    private int page;

    PanelChoicePage(ControlPanelScreen screen, PanelPlacementPage placement) {
        this.screen = screen;
        this.placement = placement;
    }

    @Override
    public void init() {
        var categories = ControlInstruments.CATEGORIES;
        int pages = (categories.size() + 6) / 7;
        for (int index = page * 7; index < Math.min(categories.size(), page * 7 + 7); index++) {
            String category = categories.get(index);
            screen.button(
                    "gui.leafia.panel.category."
                            + category.toLowerCase(Locale.ROOT).replace(' ', '_'),
                    48,
                    38 + index % 7 * 25,
                    160,
                    20,
                    () -> screen.push(new PanelInstrumentPage(screen, placement, category, null)));
        }
        var previous =
                screen.button(
                        Component.literal("<"),
                        48,
                        220,
                        15,
                        20,
                        () -> {
                            page--;
                            screen.rebuild();
                        });
        var next =
                screen.button(
                        Component.literal(">"),
                        193,
                        220,
                        15,
                        20,
                        () -> {
                            page++;
                            screen.rebuild();
                        });
        previous.active = page > 0;
        next.active = page + 1 < pages;
    }

    @Override
    public void background(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        screen.base(graphics, ControlPanelScreen.BASE);
    }

    @Override
    public void foreground(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        Component title = Component.translatable("gui.leafia.panel.choose_type");
        graphics.text(
                screen.fontRenderer(),
                title,
                screen.left() + 128 - screen.fontRenderer().width(title) / 2,
                screen.top() + 18,
                0xFF777777,
                false);
        graphics.text(
                screen.fontRenderer(),
                (page + 1) + "/" + ((ControlInstruments.CATEGORIES.size() + 6) / 7),
                screen.left() + 118,
                screen.top() + 226,
                0xFF777777,
                false);
    }
}
